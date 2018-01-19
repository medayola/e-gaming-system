package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.AgentRegStatus;
import com.cwg.egaming.domain.util.EncDec;
import com.cwg.egaming.service.gen.AgentRegStatusService;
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
 *	AgentRegStatusController by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
@Component
@Scope("view")
public class AgentRegStatusMB extends BaseBackingBean implements Serializable {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(AgentRegStatusMB.class);
    private  static final String ENTITY_URL = "/app/agentRegStatus";

    @Autowired
    AgentRegStatusService agentRegStatusService;

    @Getter@Setter private AgentRegStatus agentRegStatus;
    @Getter@Setter private AgentRegStatus selectedAgentRegStatus;
    @Getter@Setter private List<AgentRegStatus> agentRegStatusList;
    @Getter@Setter private String  agentRegStatusId;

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
                String entityId = (selectedAgentRegStatus != null)
                ?selectedAgentRegStatus.getIde()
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
        if(agentRegStatusService != null) {
            this.agentRegStatusList = agentRegStatusService.findAll();
        }
    }

    public void initNew(){
        if (agentRegStatusService != null){
            LOGGER.info("Created New State  Object");
            this.agentRegStatus = agentRegStatusService.getNewWithDefaults();
        }
    }

    public void initEdit(){
        if (agentRegStatusService != null){
            this.agentRegStatus = agentRegStatusService.findByID(
            EncDec.INSTANCE.decodeAndDecrypt(agentRegStatusId));
        }
    }

    /********************************************
    *  Page Action Implementations
    ********************************************/
    public void saveNewEntity(){
        if(agentRegStatusService != null && this.agentRegStatus != null){
            try {
                // Save New AgentRegStatus Record
                LOGGER.info("[{}]: Saving AgentRegStatus ");
                AgentRegStatus entity = agentRegStatusService.saveNew(agentRegStatus, getCurrentAppUserDto());
                if(entity != null){
                    addInfoMessage("The New AgentRegStatus Details was Successfully Created!");
                    redirectToPage("NEW");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void saveUpdatedEntity(){
        if(agentRegStatusService != null && this.agentRegStatus != null){
            try {

                LOGGER.info("[{}]: Updating AgentRegStatus ");
                AgentRegStatus entity = agentRegStatusService.saveUpdate(agentRegStatus, getCurrentAppUserDto());
                if(entity != null){
                    addInfoMessage("The AgentRegStatus Details was Successfully Updated!");
                    redirectToPage("LIST");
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
        AgentRegStatus object = (AgentRegStatus) event.getObject();
        selectedAgentRegStatus = object;
        redirectToPage("EDIT");
    }

    public void onRowUnselect(UnselectEvent event) {
        selectedAgentRegStatus = null;



    }

    public static void main(String[] args) {
        System.out.println(EncDec.INSTANCE.encryptAndEncode("88413EA86B0F4B53A7492899019FACA5"));
    }
}