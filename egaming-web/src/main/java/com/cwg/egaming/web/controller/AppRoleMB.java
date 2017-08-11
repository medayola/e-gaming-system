package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.AppRole;
import com.cwg.egaming.domain.util.EncDec;
import com.cwg.egaming.service.gen.AppRoleService;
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
import java.util.List;


/**
 *	AppRoleController by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
@Component
@Scope("view")
public class AppRoleMB extends BaseBackingBean implements Serializable {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(AppRoleMB.class);
    private  static final String ENTITY_URL = "/app/account/authority";

    @Autowired
    AppRoleService appRoleService;

    @Getter@Setter private AppRole appRole;
    @Getter@Setter private AppRole selectedAppRole;
    @Getter@Setter private List<AppRole> appRoleList;
    @Getter@Setter private String  appRoleId;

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
                String entityId = (selectedAppRole != null)
                ?selectedAppRole.getIde()
                :"";
                redirect(ENTITY_URL + "/edit/" + entityId);
            }
            break;
        }
    }


    /****************************************************
    * Page Initialization Activity
    ***************************************************/
    public void initList(){
        if(appRoleService != null) {
            this.appRoleList = appRoleService.findAll();
        }
    }

    public void initNew(){
        if (appRoleService != null){
            LOGGER.info("**** Created New Role Instance ******");
            this.appRole = appRoleService.getNewWithDefaults();
        }
    }

    public void initEdit(){
        if (appRoleService != null){
            this.appRole = appRoleService.findByID(
                    EncDec.INSTANCE.decodeAndDecrypt(appRoleId));
        }
    }

    /********************************************
    *  Page Action Implementations
    ********************************************/
    public void saveNewEntity(){
        if(appRoleService != null && this.appRole != null){
            try {
                // Save New AppRole Record
                LOGGER.info("[{}]: Saving AppRole ");
                AppRole entity = appRoleService.saveNew(appRole, getCurrentAppUserDto());
                if(entity != null){
                    addInfoMessage("The New Permission was Successfully Created!");
                    // Re-Initialize the AppRole Object
                    initNew();
                    // Add the new Object to the list
                    this.appRoleList.add(entity);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void saveUpdatedEntity(){
        if(appRoleService != null && this.appRole != null){
            try {
                LOGGER.info("*** Updating Permission ***");
                AppRole entity = appRoleService.saveUpdate(appRole, getCurrentAppUserDto());
                if(entity != null){
                    addInfoMessage("The Permission Details was Successfully Updated!");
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
        AppRole object = (AppRole) event.getObject();
        selectedAppRole = object;
        redirectToPage("EDIT");
    }

    public void onRowUnselect(UnselectEvent event) {
        selectedAppRole = null;
    }

    public void onEditAppRoleSelected(AppRole aRole) {
        LOGGER.info("Editing Role with name {}", aRole.getName());
        this.appRole = aRole;
        newAndEditBtn = false;
    }

    public void onDeleteAppRoleSelected(AppRole aRole) {
        LOGGER.info("About Deleting the Role with name {}", aRole.getName());
        try {
            AppRole ar = appRoleService.delete(aRole);
            if(ar == null)  {
                // Remove the selected Object from the list
                this.appRoleList.remove(aRole);
                addInfoMessage("The Role was successfully removed!" + aRole.getName());
            }
            else addErrorMessage("Selected Role COULD NOT be deleted");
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

        this.appRoleList = appRoleService.getRepository().searchForEntityList(searchEntry);
    }


}