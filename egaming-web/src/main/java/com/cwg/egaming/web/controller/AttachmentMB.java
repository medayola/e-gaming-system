package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.Attachment;
import com.cwg.egaming.service.custom.DocumentOperationService;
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
 *	AttachmentController by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
@Component
@Scope("view")
public class AttachmentMB extends BaseBackingBean implements Serializable {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(AttachmentMB.class);
    private  static final String ENTITY_URL = "/app/attachment";


    @Autowired
    DocumentOperationService documentOperationService;


    @Getter@Setter private Attachment attachment;
    @Getter@Setter private Attachment selectedAttachment;
    @Getter@Setter private List<Attachment> attachmentList;
    @Getter@Setter private String  attachmentId;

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
                String entityId = (selectedAttachment != null)
                ?selectedAttachment.getIde()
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
        if(documentOperationService != null) {
            //this.attachmentList = documentOperationService.retrieveAllAttachmentDocument();
        }
    }

    public void initNew(){
        if (documentOperationService != null){
            LOGGER.info("Created New State  Object");
            //this.attachment = attachmentService.getNewWithDefaults();
        }
    }

    public void initEdit(){
        if (documentOperationService != null){
//            this.attachment = attachmentService.findByID(
//            EncDec.INSTANCE.decodeAndDecrypt(attachmentId));
        }
    }

    /********************************************
    *  Page Action Implementations
    ********************************************/
    public void saveNewEntity(){
        if(documentOperationService != null && this.attachment != null){
            try {
                // Save New Attachment Record
                LOGGER.info("[{}]: Saving Attachment ");
//                Attachment entity = attachmentService.saveNew(attachment, getCurrentAppUserDto());
//                if(entity != null){
//                    addInfoMessage("The New Attachment Details was Successfully Created!");
//                    redirectToPage("NEW");
//                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void saveUpdatedEntity(){
        if(documentOperationService != null && this.attachment != null){
            try {

                LOGGER.info("[{}]: Updating Attachment ");
                /*Attachment entity = attachmentService.saveUpdate(attachment, getCurrentAppUserDto());
                if(entity != null){
                    addInfoMessage("The Attachment Details was Successfully Updated!");
                    redirectToPage("LIST");
                }*/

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
        Attachment object = (Attachment) event.getObject();
        selectedAttachment = object;
        redirectToPage("EDIT");
    }

    public void onRowUnselect(UnselectEvent event) {
        selectedAttachment = null;
    }
}