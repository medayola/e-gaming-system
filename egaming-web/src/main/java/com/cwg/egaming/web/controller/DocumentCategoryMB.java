package com.cwg.egaming.web.controller;

import com.cwg.egaming.domain.dto.DocumentCategoryDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.domain.util.EncDec;
import com.cwg.egaming.service.custom.DocumentOperationService;
import com.cwg.egaming.service.dto.CustomDocumentCategory;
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
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 11/9/17
 */
@Component
@Scope("view")
public class DocumentCategoryMB  extends BaseBackingBean implements Serializable{

    private  static  final Logger LOGGER = LoggerFactory.getLogger(DocumentCategoryMB.class);
    private  static final String ENTITY_URL = "/app/setting/document";

    @Autowired DocumentOperationService documentOperationService;

    @Getter@Setter private DocumentCategoryDto documentCategoryDto;
    @Getter@Setter private DocumentCategoryDto selectedDocumentCategoryDto;
    @Getter@Setter private List<DocumentCategoryDto> categoryDtoList;
    @Getter@Setter private List<DocumentCategoryDto> selectedDocumentCategoryDtoList;
    @Getter@Setter private String  categoryId;
    @Getter@Setter private List<CustomDocumentCategory> customDocumentCategoryList;
    @Getter@Setter private List<CustomDocumentCategory> customTenderDocumentCategoryList;
    @Getter@Setter private boolean newAndEditBtn = true;
    @Getter@Setter private String searchEntry;

    /************************************************
     * Programmatic Page Flow Implementation
     * @param pageType
     ************************************************/
    public void redirectToPage( final String pageType ){
        switch (pageType){
            case "LIST": redirect(ENTITY_URL + "/category");
                break;
        }
    }


    /****************************************************
     * Page Initialization Activity
     ***************************************************/
    public void initList(){
        if(documentOperationService != null) {
            Optional<List<DocumentCategoryDto>> DocumentCategoryDtoOptional
                    = documentOperationService.retrieveAllDocumentCategory();

            this.categoryDtoList = (DocumentCategoryDtoOptional.isPresent())?
                    DocumentCategoryDtoOptional.get()
                    :new ArrayList<>();
        }
    }

    public void initCustomCategoryList(){
        if(documentOperationService != null) {
            Optional<List<CustomDocumentCategory>> DocumentCategoryDtoOptional
                    = documentOperationService.retrieveCustomDocumentCategory();

            this.customDocumentCategoryList = (DocumentCategoryDtoOptional.isPresent())?
                    DocumentCategoryDtoOptional.get()
                    :new ArrayList<>();
        }
    }

    public void initTenderCategoryList() {
        if(documentOperationService != null) {
            Optional<List<CustomDocumentCategory>> DocumentCategoryDtoOptional
                    = documentOperationService.retrieveCustomDocumentCategory(AppConstant.DocumentType.TENDER_RFP);

            this.customTenderDocumentCategoryList = (DocumentCategoryDtoOptional.isPresent())?
                    DocumentCategoryDtoOptional.get()
                    :new ArrayList<>();
        }
    }

    public void initNew(){
        if (documentOperationService != null){
            LOGGER.info("*** Initializing Document Category Object ***");
            this.documentCategoryDto = DocumentCategoryDto.builder().build();
            LOGGER.info("*** Document Category Initialized ***");

        }
    }

    public void initEdit(){
        if (documentOperationService != null){
            Optional<DocumentCategoryDto> DocumentCategoryDto2 = documentOperationService.retrieveDocumentCategoryById(
                    EncDec.INSTANCE.decodeAndDecrypt(categoryId));

            this.documentCategoryDto = (DocumentCategoryDto2.isPresent())?
                    DocumentCategoryDto2.get()
                    :DocumentCategoryDto.builder().build();
        }
    }


    /********************************************
     *  Page Action Implementations
     ********************************************/
    public void saveNewEntity(){
        if(documentOperationService != null && this.documentCategoryDto != null){
            try {
                // Save New Category Record
                LOGGER.info("[{}]: Saving Category ");
                Optional<DocumentCategoryDto> entity = documentOperationService
                        .createNewDocumentCategory(documentCategoryDto, getCurrentAppUserDto());
                if(entity != null){
                    addInfoMessage("The New  Documents Category Details was Successfully Created!");
                    redirectToPage("LIST");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void saveUpdatedEntity(){
        if(documentOperationService != null && this.documentCategoryDto != null){
            try {

                LOGGER.info("[{}]: Updating Category ");
                Optional<DocumentCategoryDto> entity = documentOperationService.modifyDocumentCategoryDto(
                        documentCategoryDto,
                        getCurrentAppUserDto());
                if(entity != null){
                    addInfoMessage("The  Documents Category Details was Successfully Updated!");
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

    public void onEditCategorySelected(DocumentCategoryDto documentCategoryDto) {
        LOGGER.info("Editing Bank with name {}", documentCategoryDto.getName());
        this.documentCategoryDto = documentCategoryDto;
        newAndEditBtn = false;
    }

    public void onDeleteCategorySelected(DocumentCategoryDto documentCategoryDto) {

        LOGGER.info("About Deleting the Category with name {}", documentCategoryDto.getName());
        try {
            Optional<DocumentCategoryDto> categoryDto = documentOperationService.deleteDocumentategory(
                    documentCategoryDto);
            if(categoryDto.isPresent())  {
                // Remove the selected Object from the list
                this.categoryDtoList.remove(documentCategoryDto);
                addInfoMessage("The Document Category " + documentCategoryDto.getName() +" was successfully removed!");
            }
            else addErrorMessage("Selected Document Category COULD NOT be deleted");
        }catch(Exception ex) {
            ex.printStackTrace();
            addErrorMessage("The server cannot process your request at this time!");
        }
    }

    public void onRowSelect(SelectEvent event) {
        DocumentCategoryDto object = (DocumentCategoryDto) event.getObject();
        selectedDocumentCategoryDto = object;
        redirectToPage("EDIT");
    }

    public String encodeId(String id) {
        return encryptAndEncodeItem(id);
    }

    public void onRowUnselect(UnselectEvent event) {
        selectedDocumentCategoryDto = null;
    }

    public void filterList() {

        if(searchEntry == null || searchEntry.isEmpty()) {
            initList();
            return;
        }

        Optional<List<DocumentCategoryDto>> categoryDtos = documentOperationService.searchForDocumentCategory(searchEntry);

        this.categoryDtoList = categoryDtos.get();
    }


}
