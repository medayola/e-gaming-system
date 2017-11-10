package com.cwg.egaming.web.controller;

import com.cwg.egaming.web.util.BaseBackingBean;
import com.cwg.egaming.domain.dto.DocumentCycleDto;
import com.cwg.egaming.domain.util.EncDec;
import com.cwg.egaming.service.custom.DocumentOperationService;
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
 *
 * @Author: Fatimah Alayaki
 * @Email: medayola@yaho.com, fatimah.alayaki@cwg-plc.com
 *
 */

@Component
@Scope("view")
public class DocumentCycleMB extends BaseBackingBean implements Serializable {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(DocumentCycleMB.class);
    private  static final String ENTITY_URL = "/app/setting/documentCycle";

    @Autowired
    DocumentOperationService documentOperationService;

    @Getter@Setter
    private DocumentCycleDto documentCycleDto;
    @Getter@Setter private DocumentCycleDto selectedDocumentDto;
    @Getter@Setter private List<DocumentCycleDto> cycleDtoList;
    @Getter@Setter private List<DocumentCycleDto> selectedDocumentCycleDtoList;
    @Getter@Setter private String  cycleId;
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
                String entityId = (selectedDocumentDto != null)
                        ?selectedDocumentDto.getId()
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
            Optional<List<DocumentCycleDto>> DocumentCycleDtoOptional = documentOperationService.retrieveAllDocumentCycle();

            this.cycleDtoList = (DocumentCycleDtoOptional.isPresent())?
                    DocumentCycleDtoOptional.get()
                    :new ArrayList<>();
        }
    }

    public void initNew(){
        if (documentOperationService != null){
            LOGGER.info("Created New State  Object");
            this.documentCycleDto = DocumentCycleDto.builder().build();
        }
    }

    public void initEdit(){
        if (documentOperationService != null){
            Optional<DocumentCycleDto> DocumentCycleDto2 = documentOperationService.retrieveDocumentCycleById(
                    EncDec.INSTANCE.decodeAndDecrypt(cycleId));

            this.documentCycleDto = (DocumentCycleDto2.isPresent())?
                    DocumentCycleDto2.get()
                    :DocumentCycleDto.builder().build();
        }
    }

    /********************************************
     *  Page Action Implementations
     ********************************************/
    public void saveNewEntity(){
        if(documentOperationService != null && this.documentCycleDto != null){
            try {
                // Save New Cycle Record
                LOGGER.info("[{}]: Saving Cycle ");
                Optional<DocumentCycleDto> entity = documentOperationService
                        .createNewDocumentCycle(documentCycleDto, getCurrentAppUserDto());
                if(entity != null){
                    addInfoMessage("The New  Documents Cycle Details was Successfully Created!");
                    redirectToPage("LIST");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void saveUpdatedEntity(){
        if(documentOperationService != null && this.documentCycleDto != null){
            try {

                LOGGER.info("[{}]: Updating Cycle ");
                Optional<DocumentCycleDto> entity = documentOperationService.modifyDocumentCycleDto(
                        documentCycleDto,
                        getCurrentAppUserDto());
                if(entity != null){
                    addInfoMessage("The  Documents Cycle Details was Successfully Updated!");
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

    public void onEditCycleSelected(DocumentCycleDto documentCycleDto) {
        LOGGER.info("Editing Bank with name {}", documentCycleDto.getName());
        this.documentCycleDto = documentCycleDto;
        newAndEditBtn = false;
    }

    public void onDeleteCycleSelected(DocumentCycleDto documentCycleDto) {

        LOGGER.info("About Deleting the Cycle with name {}", documentCycleDto.getName());
        try {
            Optional<DocumentCycleDto> cycleDto = documentOperationService.deleteDocumentCycle(
                    documentCycleDto);
            if(cycleDto.isPresent())  {
                // Remove the selected Object from the list
                this.cycleDtoList.remove(documentCycleDto);
                addInfoMessage("The Document Cycle " + documentCycleDto.getName() +" was successfully removed!");
            }
            else addErrorMessage("Selected Document Cycle COULD NOT be deleted");
        }catch(Exception ex) {
            ex.printStackTrace();
            addErrorMessage("The server cannot process your request at this time!");
        }
    }

    public void onRowSelect(SelectEvent event) {
        DocumentCycleDto object = (DocumentCycleDto) event.getObject();
        selectedDocumentDto = object;
        redirectToPage("EDIT");
    }

    public void onRowUnselect(UnselectEvent event) {
        selectedDocumentDto = null;
    }

    public void filterList() {

        if(searchEntry == null || searchEntry.isEmpty()) {
            initList();
            return;
        }

        Optional<List<DocumentCycleDto>> cycleDtos = documentOperationService.searchForDocumentCycle(searchEntry);

        this.cycleDtoList = cycleDtos.get();
    }


}
