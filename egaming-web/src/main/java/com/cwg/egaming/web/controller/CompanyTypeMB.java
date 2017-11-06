package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.dto.AgentTypeDto;
import com.cwg.egaming.domain.dto.CompanyTypeDto;
import com.cwg.egaming.domain.util.EncDec;
import com.cwg.egaming.service.custom.AgentOperationService;
import com.cwg.egaming.service.custom.CompanyTypeOperationService;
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
import java.util.*;


/**
 *	CompanyTypeController by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
@Component
@Scope("view")
public class CompanyTypeMB extends BaseBackingBean implements Serializable {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(CompanyTypeMB.class);
    private  static final String ENTITY_URL = "/app/setting/company";


    @Autowired
    CompanyTypeOperationService companyTypeOperationService;
    @Autowired
    AgentOperationService agentOperationService;

    @Getter@Setter private CompanyTypeDto companyType;
    @Getter@Setter private CompanyTypeDto selectedCompanyType;
    @Getter@Setter private List<CompanyTypeDto> companyTypeList;
    @Getter@Setter private String  companyTypeId;
    @Getter@Setter private boolean newAndEditBtn = true;
    @Getter@Setter private String searchEntry;

    @Getter@Setter private Map<String, Object> agentTypeMap;

    /************************************************
    * Programmatic Page Flow Implementation
    * @param pageType
    ************************************************/
    public void redirectToPage( final String pageType ){
        switch (pageType){
            case "LIST": redirect(ENTITY_URL + "/type");
            break;
            case "NEW": redirect(ENTITY_URL + "/new");
            break;
            case "EDIT": {
                String entityId = (selectedCompanyType != null)
                ?selectedCompanyType.getId()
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
        if(companyTypeOperationService != null) {
            try {
                Optional<List<CompanyTypeDto>> companyTypeDtosOptional = companyTypeOperationService.retrieveAllCompanyType();

                this.companyTypeList = (companyTypeDtosOptional.isPresent()) ?
                        companyTypeDtosOptional.get()
                        : new ArrayList<>();
            }catch (Exception ex) {
                redirect("/welcome");
            }
        }
    }

    public void initNew(){
        if (companyTypeOperationService != null){
            LOGGER.info("Created New State  Object");
            this.companyType = CompanyTypeDto.builder().build();
            buildDropdown();
        }
    }

    public void initEdit(){
        if (companyTypeOperationService != null){
            Optional<CompanyTypeDto> companyTypeDto2 = companyTypeOperationService.retrieveCompanyTypeById(
                    EncDec.INSTANCE.decodeAndDecrypt(companyTypeId));

            this.companyType = (companyTypeDto2.isPresent())?
                    companyTypeDto2.get()
                    :CompanyTypeDto.builder().build();
        }
    }

    /********************************************
    *  Page Action Implementations
    ********************************************/
    public void saveNewEntity(){
        if(companyTypeOperationService != null && this.companyType != null){
            try {
                // Save New CompanyType Record
                LOGGER.info("[{}]: Saving CompanyType ");
                Optional<CompanyTypeDto> entity = companyTypeOperationService
                        .createNewCompanyType(companyType, getCurrentAppUserDto());
                if(entity != null){
                    addInfoMessage("The New CompanyType Details was Successfully Created!");
                    redirectToPage("LIST");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void saveUpdatedEntity(){
        if(companyTypeOperationService != null && this.companyType != null){
            try {

                LOGGER.info("[{}]: Updating CompanyType ");
                Optional<CompanyTypeDto> entity = companyTypeOperationService.modifyCompanyType(
                        companyType,
                        getCurrentAppUserDto());
                if(entity != null){
                    addInfoMessage("The CompanyType Details was Successfully Updated!");
                    redirectToPage("LIST");
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /*************************************************
    * Event Handlers
    * @param
    **************************************************/

    public void onEditCompanyTypeSelected(CompanyTypeDto companyTypeDto) {
        LOGGER.info("Editing Company Type with name {}", companyType.getName());
        this.companyType = companyTypeDto;
        newAndEditBtn = false;
    }

    public void onDeleteCompanyTypeSelected(CompanyTypeDto companyTypeDto) {

        LOGGER.info("About Deleting company type with name {}", companyType.getName());
        try {
            Optional<CompanyTypeDto> ctdto = companyTypeOperationService.deleteCompanyType(
                    companyTypeDto);
            if(ctdto.isPresent())  {
                // Remove the selected Object from the list
                this.companyTypeList.remove(companyTypeDto);
                addInfoMessage("The " + companyTypeDto.getName() +" was successfully removed!");
            }
            else addErrorMessage("Selected Company Type COULD NOT be deleted");
        }catch(Exception ex) {
            ex.printStackTrace();
            addErrorMessage("The server cannot process your request at this time!");
        }
    }

    public void onRowSelect(SelectEvent event) {
        CompanyTypeDto object = (CompanyTypeDto) event.getObject();
        selectedCompanyType = object;
        redirectToPage("EDIT");
    }

    public void onRowUnselect(UnselectEvent event) {
        selectedCompanyType = null;
    }

    public void filterList() {

        if(searchEntry == null || searchEntry.isEmpty()) {
            initList();
            return;
        }

        Optional<List<CompanyTypeDto>> companies = companyTypeOperationService.searchCompanyType(searchEntry);

        this.companyTypeList = companies.get();
    }

    private void buildDropdown() {
        LOGGER.info("*** Build Dropdown for Agent Type ***");
        agentTypeMap = new HashMap<>();

        // Retrieve a list of the agentType
        Optional<List<AgentTypeDto>> agentTypeDtoList = agentOperationService.retrieveAllAgentType();

        for (AgentTypeDto bt : agentTypeDtoList.get())
            agentTypeMap.put(bt.getName(), bt.getId());

    }
}