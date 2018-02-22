package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.dto.AgentTypeDto;
import com.cwg.egaming.domain.util.EncDec;
import com.cwg.egaming.service.custom.AgentOperationService;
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
 *	CompanyTypeController by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
@Component
@Scope("view")
public class AgentTypeMB extends BaseBackingBean implements Serializable {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(AgentTypeMB.class);
    private  static final String ENTITY_URL = "/app/setting/agent";


    @Autowired
    AgentOperationService agentOperationService;

    @Getter@Setter private AgentTypeDto agentType;
    @Getter@Setter private AgentTypeDto selectedAgentType;
    @Getter@Setter private List<AgentTypeDto> agentTypeList;
    @Getter@Setter private String  agentTypeId;
    @Getter@Setter private boolean newAndEditBtn = true;
    @Getter@Setter private String searchEntry;

    /************************************************
    * Programmatic Page Flow Implementation
    * @param pageType
    ************************************************/
    public void redirectToPage( final String pageType ){
        switch (pageType){
            case "LIST": redirect(ENTITY_URL + "/type");
            break;
            /*case "NEW": redirect(ENTITY_URL + "/new");
            break;
            case "EDIT": {
                String entityId = (selectedAgentType != null)
                ?selectedAgentType.getId()
                :"";
                redirect(ENTITY_URL + "/edit/" + entityId);
            }
            break;*/
        }
    }


    /****************************************************
    * Page Initialization Activity
    ***************************************************/
    public void initList(){
        if(agentOperationService != null) {
            Optional<List<AgentTypeDto>> agentTypeDtosOptional = agentOperationService.retrieveAllAgentType();

            this.agentTypeList = (agentTypeDtosOptional.isPresent())?agentTypeDtosOptional.get():new ArrayList<>();
        }
    }

    public void initNew(){
        if (agentOperationService != null){
            LOGGER.info("Initializing New Agent Type Object");
            this.agentType = AgentTypeDto.builder().build();
        }
    }

    public void initEdit(){
        if (agentOperationService != null){
            Optional<AgentTypeDto> agentTypeDto2 = agentOperationService.retrieveOneAgentType(
                    EncDec.INSTANCE.decodeAndDecrypt(agentTypeId));

            this.agentType = (agentTypeDto2.isPresent())?
                    agentTypeDto2.get()
                    :AgentTypeDto.builder().build();
        }
    }

    /********************************************
    *  Page Action Implementations
    ********************************************/
    public void saveNewEntity(){
        if(agentOperationService != null && this.agentType != null){
            try {
                // Save New AgentType Record
                LOGGER.info("***About Saving Agent Type ");
                Optional<AgentTypeDto> entity = agentOperationService
                        .createAgentType(Optional.of(agentType), getCurrentAppUserDto());
                if(entity.isPresent()){
                    addInfoMessage("The New Agent Type Details was Successfully Created!");
                    redirectToPage("LIST");
                }else addErrorMessage("Agent Type Details could not be Saved!");
            } catch (Exception e) {
                e.printStackTrace();
                addErrorMessage("The Server could not process the details at this time. Please contact " +
                        "the Platform Administrator!");
            }
        }
    }

    public void saveUpdatedEntity(){
        if(agentOperationService != null && this.agentType != null){
            try {

                LOGGER.info("*** Updating AgentType ***");
                Optional<AgentTypeDto> entity = agentOperationService.modifyAgentype(
                        Optional.of(agentType),  getCurrentAppUserDto());
                if(entity.isPresent()){
                    addInfoMessage("The Agent Type Details was Successfully Updated!");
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

    public void onEditAgentTypeSelected(AgentTypeDto agentTypeDto) {
        LOGGER.info("Editing Agent Type with name {}", agentType.getName());
        this.agentType = agentTypeDto;
        newAndEditBtn = false;
    }

    public void onDeleteAgentTypeSelected(AgentTypeDto agentTypeDto) {

        LOGGER.info("About Deleting Agent Type with name {}", agentType.getName());
        try {
            Optional<AgentTypeDto> agentTypeDto1 = agentOperationService.deleteAgentType(Optional.of(agentTypeDto));

            if(agentTypeDto1.isPresent())  {
                // Remove the selected Object from the list
                this.agentTypeList.remove(agentTypeDto);
                addInfoMessage("The " + agentTypeDto.getName() +" was successfully removed!");
            }
            else addErrorMessage("Selected Agent Type COULD NOT be deleted");
        }catch(Exception ex) {
            ex.printStackTrace();
            addErrorMessage("The server cannot process your request at this time!");
        }
    }

    public void onRowSelect(SelectEvent event) {}

    public void onRowUnselect(UnselectEvent event) { }

    public void filterList() {

        if(searchEntry == null || searchEntry.isEmpty()) {
            initList();
            return;
        }

        Optional<List<AgentTypeDto>> companies = agentOperationService.searchAgentType(searchEntry);

        this.agentTypeList = companies.get();
    }

    public static void main(String[] args) {
        String a = "\u20A6";
        System.out.println(a);
    }
}