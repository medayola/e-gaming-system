package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.AppUserType;
import com.cwg.egaming.domain.dto.AppUserTypeDto;
import com.cwg.egaming.domain.util.EncDec;
import com.cwg.egaming.service.custom.UserOperationService;
import com.cwg.egaming.web.util.BaseBackingBean;
import lombok.Getter;
import lombok.Setter;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.UnselectEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


/**
 *	AppUserTypeController by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
@Component
@Scope("view")
public class AppUserTypeMB extends BaseBackingBean implements Serializable {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(AppUserTypeMB.class);
    private  static final String ENTITY_URL = "/app/account/type";

    @Autowired
    UserOperationService userOperationService;

    @Getter@Setter private AppUserTypeDto appUserType;
    @Getter@Setter private AppUserTypeDto selectedAppUserType;
    @Getter@Setter private List<AppUserTypeDto> appUserTypeList;

    @Getter@Setter private String  appUserTypeId;
    @Getter@Setter private boolean newAndEditBtn = true;
    @Getter@Setter private String searchEntry;

    /************************************************
    * Programmatic Page Flow Implementation
    * @param pageType
    ************************************************/
    public void redirectToPage( final String pageType ){
        switch (pageType){
            case "LIST": redirect(ENTITY_URL + "/list");
            break;
            case "NEW": redirect(ENTITY_URL + "/new");
            break;
            case "EDIT": {
                String entityId = "";/*(selectedAppUserType != null)
                ?selectedAppUserType.getIde()
                :"";*/
                redirect(ENTITY_URL + "/edit/" + entityId);
            }
            break;
        }
    }


    /****************************************************
    * Page Initialization Activity
    ***************************************************/
    public void initList(){
        if(userOperationService != null) {
//            this.appUserTypeList = appUserTypeService.findAll();

            Optional<List<AppUserTypeDto>> appUserTypeDtoOptional = userOperationService.retrieveAllAppUserType();

            this.appUserTypeList = (appUserTypeDtoOptional.isPresent())?
                    appUserTypeDtoOptional.get()
                    :new ArrayList<>();
        }
    }

    public void initNew(){
        if (userOperationService != null){
//            this.appUserType = appUserTypeService.getNewWithDefaults();
            this.appUserType = AppUserTypeDto.builder().build();
            LOGGER.info("*** App User Type Created ***");
        }
    }

    public void initEdit(){
        if (userOperationService != null){
//            this.appUserType = appUserTypeService.findByID(
//            EncDec.INSTANCE.decodeAndDecrypt(appUserTypeId));

            Optional<AppUserTypeDto> userTypeDto = userOperationService.retrieveAppUserTypeById(
            EncDec.INSTANCE.decodeAndDecrypt(appUserTypeId));

            this.appUserType = (userTypeDto.isPresent())?
                    userTypeDto.get()
                    :AppUserTypeDto.builder().build();

        }
    }

    /********************************************
    *  Page Action Implementations
    ********************************************/
    public void saveNewEntity(){
        if(userOperationService != null && this.appUserType != null){
            try {
                // Save New AppUserType Record
                LOGGER.info("[{}]: Saving AppUserType ");
                Optional<AppUserTypeDto> entity = userOperationService
                        .createUserType(appUserType, getCurrentAppUserDto());

                if(entity.isPresent()){
                    addInfoMessage("The New AppUserType Details was Successfully Created!");
                    // Re-Initialize the AppRole Object
                    initNew();
                    // Add the new Object to the list
                    this.appUserTypeList.add(entity.get());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void saveUpdatedEntity(){
        if(userOperationService != null && this.appUserType != null){
            try {

                LOGGER.info("Updating User Type {}", appUserType.getName());
                Optional<AppUserTypeDto> entity = userOperationService.modifyUserType(
                        appUserType,
                        getCurrentAppUserDto());

                if(entity.isPresent()){
                    addInfoMessage("The User Account Type Details was Successfully Updated!");

                    // Re-Initialize the AppRole Object
                    initNew();
                    newAndEditBtn = true;
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /*************************************************
    * Event Handlers
    * @param event
    **************************************************/
    public void onRowSelect(SelectEvent event) {
        AppUserType object = (AppUserType) event.getObject();
        //selectedAppUserType = object;
        redirectToPage("EDIT");
    }

    public void onRowUnselect(UnselectEvent event) {
        selectedAppUserType = null;
    }

    public void onEditAppUserTypeDtoSelected(AppUserTypeDto aUserType) {
        LOGGER.info("Editing User Type with name {}", aUserType.getName());
        this.appUserType = aUserType;
        newAndEditBtn = false;
    }

    public void onDeleteAppUserTypeDtoSelected(AppUserTypeDto aUserType) {

        LOGGER.info("About Deleting the Role with name {}", aUserType.getName());
        try {
            Optional<AppUserTypeDto> ar = userOperationService.deleteUserType(aUserType);
            if(ar.isPresent())  {
                // Remove the selected Object from the list
                this.appUserTypeList.remove(aUserType);
                addInfoMessage("The Account Type " + aUserType.getName() +" was successfully removed!");
            }
            else addErrorMessage("Selected Account Type COULD NOT be deleted");
        }catch(Exception ex) {
            ex.printStackTrace();
            addErrorMessage("The server cannot process your request at this time!");
        }
    }

    public void filterList() {

        if(searchEntry == null || searchEntry.isEmpty()) {
            initList();
            return;
        }

       Optional<List<AppUserTypeDto>> userTypeDto = userOperationService.searchForAppUserType(searchEntry);

        this.appUserTypeList = userTypeDto.get();
    }
}