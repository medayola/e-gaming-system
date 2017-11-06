package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.SystemAttachment;
import com.cwg.egaming.domain.dto.AgentTypeDto;
import com.cwg.egaming.domain.dto.AttachmentDto;
import com.cwg.egaming.domain.dto.SystemAttachmentDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.domain.util.EncDec;
import com.cwg.egaming.service.custom.AgentOperationService;
import com.cwg.egaming.service.custom.DocumentOperationService;
import com.cwg.egaming.service.dto.CustomAttachmentDto;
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
 *	SystemAttachmentController by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
@Component
@Scope("view")
public class SystemAttachmentMB extends BaseBackingBean implements Serializable {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(SystemAttachmentMB.class);
    private  static final String ENTITY_URL = "/app/setting/attachment";

    @Autowired
    DocumentOperationService documentOperationService;
    @Autowired
    AgentOperationService agentOperationService;

    @Getter@Setter private SystemAttachmentDto systemAttachment;
    @Getter@Setter private SystemAttachmentDto selectedSystemAttachment;
    @Getter@Setter private List<SystemAttachmentDto> systemAttachmentList;
    @Getter@Setter private String  systemAttachmentId;
    // Document/Attachment Specification
    @Getter@Setter private AttachmentDto attachmentDto;
    @Getter@Setter private List<AttachmentDto> attachmentDtoList;

    @Getter@Setter private String searchEntry;
    @Getter@Setter private boolean newAndEditBtn = true;
    @Getter@Setter private boolean toggle = true;

    @Getter@Setter private Map<String, Object> agentTypeMap;

    /************************************************
    * Programmatic Page Flow Implementation
    * @param pageType
    ************************************************/
    public void redirectToPage( final String pageType ){
        switch (pageType){
            case "LIST": redirect(ENTITY_URL + "/list");
            break;
            /*case "NEW": redirect(ENTITY_URL + "/new");
            break;
            case "EDIT": {
                String entityId = "";*//*(selectedsystemAttachment != null)
                ?selectedsystemAttachment.getIde()
                :"";*//*
                redirect(ENTITY_URL + "/edit/" + entityId);
            }

            break;*/
        }
    }


    /****************************************************
    * Page Initialization Activity
    ***************************************************/
    public void initList(){
        if(documentOperationService != null) {
            Optional<List<SystemAttachmentDto>> systemAttachmentOptional =
                    documentOperationService.retrieveAllDocument();

            this.systemAttachmentList = (systemAttachmentOptional.isPresent())?
                    systemAttachmentOptional.get()
                    :new ArrayList<>();
        }
    }

    public void initNew(){
        if (documentOperationService != null){
            LOGGER.info("*** Initializing System Requirement Object ***");
            this.systemAttachment = SystemAttachmentDto.builder().build();
            LOGGER.info("*** System Requirement Initialized ***");
            buildDropdown();
        }
    }

    public void initEdit() {
        if (documentOperationService != null) {

            Optional<SystemAttachmentDto> systemAttachmentDto =
                    documentOperationService.retrieveDocumentById(
                    EncDec.INSTANCE.decodeAndDecrypt(systemAttachmentId));

            this.systemAttachment = (systemAttachmentDto.isPresent()) ?
                    systemAttachmentDto.get()
                    : SystemAttachmentDto.builder().build();
        }
    }

    public void initNewAndListAttachment(){
        if (documentOperationService != null){
            LOGGER.info("*** Initializing Attachment Object ***");
            this.attachmentDto = AttachmentDto.builder().build();
            LOGGER.info("*** Attachment Initialized ***\n***Initializing Attachment List ***");
            this.attachmentDtoList = new ArrayList<>();

            Optional<List<CustomAttachmentDto>> listOptional = documentOperationService
                    .retrieveAttachmentByTypeId(selectedSystemAttachment.getId());

            if(listOptional.isPresent()) {
                for(CustomAttachmentDto caDto :  listOptional.get())
                    this.attachmentDtoList.add(caDto.getAttachmentDto());
            }
        }
    }

    /********************************************
    *  Page Action Implementations
    ********************************************/
    public void saveNewEntity(){
        if(documentOperationService != null && this.systemAttachment != null){
            try {
                // Save New SystemAttachment Record
                LOGGER.info("*** Saving System Requirement Type ***");
                Optional<SystemAttachmentDto> entity = documentOperationService
                        .createSystemDocument(systemAttachment, getCurrentAppUserDto());

                if(entity.isPresent()){
                    addInfoMessage("The System Requirement Type Details was Successfully Created!");
                    // Re-Initialize the AppRole Object
                    initNew();
                    // Add the new Object to the list
                    this.systemAttachmentList.add(entity.get());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void saveUpdatedEntity(){
        if(documentOperationService != null && this.systemAttachment != null){
            try {

                LOGGER.info("*** Updating System Requirement Type ***");
                Optional<SystemAttachmentDto> entity = documentOperationService.modifyDocument(
                        systemAttachment,
                        getCurrentAppUserDto());

                if(entity.isPresent()){
                    addInfoMessage("The System Requirement Type Details was Successfully Updated!");

                    // Re-Initialize the AppRole Object
                    initNew();
                    newAndEditBtn = true;
                }


            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void saveAttachment(){
        if(documentOperationService != null && this.attachmentDto != null){
            try {
                // Save New Attachment Record
                LOGGER.info("*** Saving Attachment for {} ***", selectedSystemAttachment.getName());

                //Build the CustomAttachmentDto
                CustomAttachmentDto cad = CustomAttachmentDto.builder()
                        .attachmentDto(this.attachmentDto)
                        .systemAttachmentDto(selectedSystemAttachment)
                        .policyTypeDto(null)
                        .build();

                Optional<CustomAttachmentDto> entity = documentOperationService
                        .createDocumentAttachment(cad, getCurrentAppUserDto());

                if(entity.isPresent()){
                    addInfoMessage("The Attachment Details was Successfully Added!");
                    // Re-Initialize the AttachmentDto Object
                    initNewAndListAttachment();
                    // Add the new Object to the list
                    //this.systemAttachmentList.add(entity.get());
                    toggle = false;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void saveUpdatedAttachment(){
        if(documentOperationService != null && this.attachmentDto != null){
            try {

                LOGGER.info("*** Updating Attachment for ***");

                //Build the CustomAttachmentDto
                CustomAttachmentDto cad = CustomAttachmentDto.builder()
                        .attachmentDto(this.attachmentDto)
                        .systemAttachmentDto(selectedSystemAttachment)
                        .policyTypeDto(null)
                        .build();

                Optional<CustomAttachmentDto> entity = documentOperationService.modifyAttachmentDocument(
                        cad, getCurrentAppUserDto());

                if(entity.isPresent()){
                    addInfoMessage("The Attachment Details was Successfully Updated!");

                    // Re-Initialize the Attachment Object
                    initNewAndListAttachment();
                    newAndEditBtn = true;
                    toggle = true;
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
        SystemAttachment object = (SystemAttachment) event.getObject();
        //selectedAppUserType = object;
        redirectToPage("EDIT");
    }


    public void onRowUnselect(UnselectEvent event) {
        selectedSystemAttachment = null;
    }

    public void onEditsystemAttachmentDtoSelected(SystemAttachmentDto systemAttachment) {
        LOGGER.info("*** Editing System Requirement Type with name {} ***", systemAttachment.getName());
        this.systemAttachment = systemAttachment;
        newAndEditBtn = false;
    }

    public void onDeleteSystemAttachmentDtoSelected(SystemAttachmentDto systemAttachment) {

        LOGGER.info("*** About Deleting System Requirement Type with name {} ***", systemAttachment.getName());

        if(systemAttachment.getId().equals(AppConstant.AttachmentType.SYSTEM)) {
            addErrorMessage("The Attachment Type CANNOT be deleted");
            return;
        }

        try {
            Optional<SystemAttachmentDto> sa = documentOperationService.deleteDocument(systemAttachment);
            if(sa.isPresent())  {
                // Remove the selected Object from the list
                this.systemAttachmentList.remove(systemAttachment);
                addInfoMessage("The Attachment Type " + systemAttachment.getName() +" was successfully removed!");
            }
            else addErrorMessage("Selected Attachment Type COULD NOT be deleted");
        }catch(Exception ex) {
            ex.printStackTrace();
            addErrorMessage("The server cannot process your request at this time!");
        }
    }

    public void onEditAttachmentDtoSelected(AttachmentDto attachmentDto) {
        LOGGER.info("*** Editing Attachment with name {} ***", attachmentDto.getName());
        this.attachmentDto = attachmentDto;
        newAndEditBtn = false;
    }

    public void onDeleteAttachmentDtoSelected(AttachmentDto attachmentDto) {

        LOGGER.info("*** About Deleting Attachment with name {} ***", attachmentDto.getName());
        try {
            Optional<CustomAttachmentDto> cad = documentOperationService
                    .deleteAttachmentDocument(CustomAttachmentDto.builder()
                            .attachmentDto(attachmentDto)
                            .policyTypeDto(null)
                            .systemAttachmentDto(this.selectedSystemAttachment)
                            .build());

            if(cad.isPresent())  {
                // Remove the selected Object from the list
                this.attachmentDtoList.remove(attachmentDto);
                addInfoMessage("The Attachment Type " + attachmentDto.getName() +" was successfully removed!");
            }
            else addErrorMessage("Selected Attachment COULD NOT be deleted");
        }catch(Exception ex) {
            ex.printStackTrace();
            addErrorMessage("The server cannot process your request at this time!");
        }
    }

    public void onSelectAttachmentType(SystemAttachmentDto systemAttachmentDto) {
        this.selectedSystemAttachment = systemAttachmentDto;

        toggle = !toggle;
        if(toggle) return;

        initNewAndListAttachment();
    }

    private void buildDropdown() {
        LOGGER.info("*** Build Dropdown for Agent Type ***");
        agentTypeMap = new HashMap<>();

        // Retrieve a list of the agentType
        Optional<List<AgentTypeDto>> agentTypeDtoList = agentOperationService.retrieveAllAgentType();

        for (AgentTypeDto bt : agentTypeDtoList.get())
            agentTypeMap.put(bt.getName(), bt.getId());

    }

    public void filterList() {

        if(searchEntry == null || searchEntry.isEmpty()) {
            initList();
            return;
        }

        Optional<List<SystemAttachmentDto>> systemAttachmentDtos = documentOperationService.searchForDocument(searchEntry);
        this.systemAttachmentList = systemAttachmentDtos.get();
    }
}