package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.Workflow;
import com.cwg.egaming.domain.dto.*;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.domain.util.EncDec;
import com.cwg.egaming.service.custom.DocumentOperationService;
import com.cwg.egaming.service.custom.FileUploadManagerService;
import com.cwg.egaming.service.custom.PolicyOperationService;
import com.cwg.egaming.service.custom.WorkflowOperationService;
import com.cwg.egaming.service.dto.CustomAttachmentDto;
import com.cwg.egaming.web.util.BaseBackingBean;
import lombok.Getter;
import lombok.Setter;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.event.ReorderEvent;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.UnselectEvent;
import org.primefaces.model.UploadedFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.*;


/**
 *	PolicyTypeController by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
@Component
@Scope("view")
public class PolicyTypeMB extends BaseBackingBean implements Serializable {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(PolicyTypeMB.class);
    private  static final String ENTITY_URL = "/app/setting/policy/type";
    private  static final String DEFAULT_ENTITY_URL = "/app/setting/policy";
    private  static final String CUSTOM_ENTITY_URL = "/app/setting/policy/type?id=";
    private static final String POLICY_URL = "/policy/buyPolicy";

    @Autowired PolicyOperationService policyTypeService;
    @Autowired DocumentOperationService documentOperationService;
    @Autowired WorkflowOperationService workflowOperationService;
    @Autowired private FileUploadManagerService fileUploadManagerService;

    @Getter@Setter private PolicyTypeDto policyType;
    @Getter@Setter private PolicyTypeDto selectedPolicyType;
    @Getter@Setter private List<PolicyTypeDto> policyTypeList;
    @Getter@Setter private List<PolicyTypeDto> tenderDocumentTypeList;
    @Getter@Setter private String  policyTypeId;
    @Getter@Setter private WorkflowTypeDto workflowTypeDto;
    @Getter@Setter private List<WorkflowTypeDto> workflowTypeDtoList;
    @Getter@Setter private List<WorkflowTypeDto> selectedWorkflowTypeDtoList;
    @Getter@Setter private WorkflowDto workflowDto;
    @Getter@Setter private boolean newAndEditBtn = true;
    @Getter@Setter private String searchEntry;
    @Getter@Setter private Map<String, Object> documentCycleTypeMap;
    @Getter@Setter private Map<String, Object> documentCategoryTypeMap;
    @Getter@Setter private boolean  readOnlyFlag = true;
    @Getter private String companyLogo;

    // Document/Attachment Specification
    @Getter@Setter private AttachmentDto attachmentDto;
    @Getter@Setter private List<AttachmentDto> attachmentDtoList;
    @Getter@Setter private int documentSize;

    @Value("${default.document.type.logo}")
    private String defaultDocumentTypeLogo;

    @Value("${document.type.image.path}")
    private String companyLogoPath;

    /************************************************
    * Programmatic Page Flow Implementation
    * @param pageType
    ************************************************/
    public void redirectToPage( final String pageType ){
        switch (pageType){
            case "DEFAULT": redirect(DEFAULT_ENTITY_URL + "/list");
            break;
            case "LIST": redirect(ENTITY_URL + "/list");
            break;
            case "NEW": redirect(ENTITY_URL + "/new");
            break;
            case "EDIT": {
                String entityId = "policyType"; /*(selectedPolicyType != null)
                ?selectedPolicyType.getIde()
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
        if(policyTypeService != null) {
            Optional<List<PolicyTypeDto>> listOptional = policyTypeService.retrieveAllPolicyType();

            this.policyTypeList = (listOptional.isPresent())?
                    listOptional.get()
                    :new ArrayList<>();
        }
    }

    public void initPublicList(){
        if(policyTypeService != null) {
            Optional<List<PolicyTypeDto>> listOptional
                    = policyTypeService.retrieveAllPolicyTypeByVisibility(
                            AppConstant.DocumentTypeAccess.PUBLIC_ACCESS_VIEW);

            this.policyTypeList = (listOptional.isPresent())?
                    listOptional.get()
                    :new ArrayList<>();
        }
    }

    public void initTenderList(){
        if(policyTypeService != null) {
            Optional<List<PolicyTypeDto>> listOptional
                    = policyTypeService.retrieveAllPolicyTypeByVisibility(
                            AppConstant.DocumentTypeAccess.PRIVATE_ACCESS_VIEW);

            this.tenderDocumentTypeList = (listOptional.isPresent())? listOptional.get() : new ArrayList<>();
        }
    }



    public void initNew(){
        if (policyTypeService != null){
            LOGGER.info("*** Policy Type Object Created ***");
            this.policyType = PolicyTypeDto.builder().build();
            this.policyType.setBgPic(defaultDocumentTypeLogo);
            buildDropdown();
        }
    }

    public void initEdit(){
        if (policyTypeService != null){

             Optional<PolicyTypeDto> policyTypeDto = policyTypeService.retrievePolicyTypeById(
                    EncDec.INSTANCE.decodeAndDecrypt(policyTypeId));

             Optional<List<WorkflowTypeDto>> workflowTypeDto1 = workflowOperationService.getAllWorkFlowType();

             Optional<WorkflowDto> workflowOptional
                     = workflowOperationService.getWorkFlowByDocumentTypeId(
                             EncDec.INSTANCE.decodeAndDecrypt(policyTypeId));

             Optional<List<WorkflowTypeDto>> prevWorkflowTypeDto
                     = workflowOperationService.getWorkFlowTypeByDocumentTypeId(
                             EncDec.INSTANCE.decodeAndDecrypt(policyTypeId));

            this.policyType  = (policyTypeDto.isPresent())?
                    policyTypeDto.get()
                    :PolicyTypeDto.builder().build();

            this.workflowTypeDtoList = (workflowTypeDto1.isPresent() && !workflowTypeDto1.get().isEmpty())?
                    workflowTypeDto1.get():new ArrayList<>();

            workflowDto = (workflowOptional.isPresent())?workflowOptional.get():WorkflowDto.builder().build();

            this.selectedWorkflowTypeDtoList = (prevWorkflowTypeDto.isPresent() && !prevWorkflowTypeDto.get().isEmpty())?
                           prevWorkflowTypeDto.get(): new ArrayList<>();

            initNewAndListAttachment();
        }
    }

    /********************************************
    *  Page Action Implementations
    ********************************************/
    public void saveNewEntity(){
        if(policyTypeService != null && this.policyType != null){
            try {
                // Save New PolicyType Record
                LOGGER.info("Saving Policy Type {} ", policyType.getName());
                Optional<PolicyTypeDto> entity = policyTypeService.createPolicyType(policyType,
                        getCurrentAppUserDto());

                if(entity.isPresent()){
                    addInfoMessage("The New Policy Type Details was Successfully Created!");
                    // Re-Initialize the PolicyType Object
                    initNew();
                    // Add the new Object to the list
                    this.policyTypeList.add(entity.get());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }


    }

    public void saveUpdatedEntity(){
        if(policyTypeService != null && this.policyType != null){
            try {

                LOGGER.info("*** About Updating Policy Type {} *** ", policyType.getName());
                Optional<PolicyTypeDto> entity = policyTypeService.modifyPolicyType(policyType,
                        getCurrentAppUserDto());
                if(entity.isPresent()){
                    addInfoMessage("The Policy Type Details was Successfully Updated!");
                    redirectToPage("DEFAULT");
                    // Re-Initialize the AppRole Object
//                    initNew();
//                    newAndEditBtn = true;
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }

    public void saveWorkflow() {
        workflowDto.setPolicyTypeId(policyType.getId());
        try {
            Optional<WorkflowDto> entity = workflowOperationService.createWorkFlow(Optional.of(workflowDto),
                    Optional.ofNullable(selectedWorkflowTypeDtoList),getCurrentAppUserDto());
            if(entity.isPresent()) addInfoMessage("Workflow " + workflowDto.getName()
                    + " was successfully saved");
            else addErrorMessage("Your Workflow Definition could not be saved!. " +
                    "Please contact your ADMINISTRATOR");
        } catch (Exception e) {
            addErrorMessage("The Workflow engine service is temporary down!");
            e.printStackTrace();
        }
    }

    public void saveUpdatedWorkflow() {
        try {
            Optional<WorkflowDto> entity = workflowOperationService.modifyWorkFlow(Optional.of(workflowDto),
                    Optional.ofNullable(selectedWorkflowTypeDtoList),getCurrentAppUserDto());
            if(entity.isPresent()) addInfoMessage("Workflow " + workflowDto.getName()
                    + " was successfully updated!");
            else addErrorMessage("Your Workflow Definition could not be updated!. " +
                    "Please contact your ADMINISTRATOR");
        } catch (Exception e) {
            addErrorMessage("The Workflow engine service is temporary down!");
            e.printStackTrace();
        }
    }

    public void saveAttachment(){
        LOGGER.info("*** (Policy Type)");
        if(documentOperationService != null && this.attachmentDto != null){
            try {
                // Save New Attachment Record
                LOGGER.info("*** (Policy Type) Saving Attachment for {} ***", policyType.getName());
                attachmentDto.setFileSize(attachmentDto.getFileSize() * documentSize);

                //Build the CustomAttachmentDto
                CustomAttachmentDto cad = CustomAttachmentDto.builder()
                        .attachmentDto(this.attachmentDto)
                        .systemAttachmentDto(null)
                        .policyTypeDto(policyType)
                        .build();

                Optional<CustomAttachmentDto> entity = documentOperationService
                        .createDocumentAttachment(cad, getCurrentAppUserDto());

                if(entity.isPresent()){
                    addInfoMessage("The Attachment Details was Successfully Added!");
                    // Re-Initialize the AttachmentDto Object
                    initNewAndListAttachment();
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
                attachmentDto.setFileSize(attachmentDto.getFileSize() * documentSize);

                //Build the CustomAttachmentDto
                CustomAttachmentDto cad = CustomAttachmentDto.builder()
                        .attachmentDto(this.attachmentDto)
                        .systemAttachmentDto(null)
                        .policyTypeDto(policyType)
                        .build();

                Optional<CustomAttachmentDto> entity = documentOperationService.modifyAttachmentDocument(
                        cad, getCurrentAppUserDto());

                if(entity.isPresent()){
                    addInfoMessage("The Attachment Details for "+ policyType.getName()
                            +" was Successfully Updated!");
                    // Re-Initialize the Attachment Object
                    initNewAndListAttachment();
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
        PolicyTypeDto object = (PolicyTypeDto) event.getObject();
        selectedPolicyType = object;
        redirectToPage("LIST");
    }

    public void onRowUnselect(UnselectEvent event) {
        selectedPolicyType = null;
    }

    public void onEditPolicyTypeDtoSelected(PolicyTypeDto aPolicyType) {
        LOGGER.info("Editing Policy Type with name {}", aPolicyType.getName());
        this.policyType = aPolicyType;
        newAndEditBtn = false;
    }

    public void onDeletePolicyTypeDtoSelected(PolicyTypeDto aPolicyType) {

        LOGGER.info("About Deleting the Policy Type with name {}", aPolicyType.getName());
        try {
            Optional<PolicyTypeDto> ar = policyTypeService.deletePolicyType(aPolicyType);
            if(ar.isPresent())  {
                // Remove the selected Object from the list
                this.policyTypeList.remove(aPolicyType);
                addInfoMessage("The Policy Type (" + aPolicyType.getName() +") was successfully removed!");
            }
            else addErrorMessage("Selected Policy Type COULD NOT be deleted");
        }catch(Exception ex) {
            ex.printStackTrace();
            addErrorMessage("The server cannot process your request at this time!");
        }
    }

    public void onPolicyTypeSelected(PolicyTypeDto entity, final String pageUrl) {
        if(entity != null)  redirect(pageUrl + EncDec.INSTANCE.encryptAndEncode(entity.getId()));
    }

    public void onPolicyTypeDtoSelected (PolicyTypeDto entity){
        if(entity == null)
            return;
        LOGGER.info(" I got here {}",entity);
        this.selectedPolicyType = entity;
        this.selectedPolicyType.setName(entity.getName() != null?entity.getName():"");
        LOGGER.info(" I Got It Here {}",selectedPolicyType);
    }


    public void onSelectWorkflowType(WorkflowTypeDto workflowTypeDto) {
        LOGGER.info("WorkflowType Selected {}", workflowTypeDto.getName());
        if(!Optional.ofNullable(this.selectedWorkflowTypeDtoList).isPresent())
            this.selectedWorkflowTypeDtoList = new ArrayList<>();

        this.selectedWorkflowTypeDtoList.add(workflowTypeDto);
    }

    public void onDeleteSelectedWorkflowType(WorkflowTypeDto workflowTypeDto) {
        LOGGER.info("Removing WorkflowType Selected {}", workflowTypeDto.getName());

        this.selectedWorkflowTypeDtoList.remove(workflowTypeDto);
    }

    public void onEditAttachmentDtoSelected(AttachmentDto attachmentDto) {
        LOGGER.info("*** Editing Attachment with name {} ***", attachmentDto.getName());
        this.attachmentDto = attachmentDto;
        // Get the selected File Size
        this.documentSize = (this.attachmentDto.getFileSize() >= 1048576)?1048576:1024;
        this.attachmentDto.setFileSize(this.attachmentDto.getFileSize() / documentSize);
        newAndEditBtn = false;
    }

    public void onDeleteAttachmentDtoSelected(AttachmentDto attachmentDto) {

        LOGGER.info("*** (Policy Type) About Deleting Attachment with name {} ***", attachmentDto.getName());
        try {
            Optional<CustomAttachmentDto> cad = documentOperationService
                    .deleteAttachmentDocument(CustomAttachmentDto.builder()
                            .attachmentDto(attachmentDto)
                            .policyTypeDto(this.policyType)
                            .systemAttachmentDto(null)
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

    public void onRowReorder(ReorderEvent event) {
        LOGGER.info("Row ReOrdered {}", this.selectedWorkflowTypeDtoList);
    }

    public void filterList() {

        if(searchEntry == null || searchEntry.isEmpty()) {
            initList();
            return;
        }

        Optional<List<PolicyTypeDto>> aPolicyTypeDto = policyTypeService.searchForPolicyType(searchEntry);
        this.policyTypeList = aPolicyTypeDto.get();
    }

    private void buildDropdown() {
        LOGGER.info("*** Build Dropdown for Policy Type Method ***");
        documentCycleTypeMap = new HashMap<>();
        documentCategoryTypeMap = new HashMap<>();

        // Retrieve a list of the document Cycle
        Optional<List<DocumentCycleDto>> documentCycleDtoList = documentOperationService.retrieveAllDocumentCycle();

        for (DocumentCycleDto bt : documentCycleDtoList.get())
            documentCycleTypeMap.put(bt.getName(), bt.getId());

        // Retrieve a list of Document Category
        Optional<List<DocumentCategoryDto>> documentCategoryDtoList = documentOperationService.retrieveAllDocumentCategory();
        for (DocumentCategoryDto dto :documentCategoryDtoList.get())
            documentCategoryTypeMap.put(dto.getName(), dto.getId());
    }


    private void initNewAndListAttachment(){
        if (Optional.ofNullable(documentOperationService).isPresent()){
            LOGGER.info("*** Start initializing Attachment Object ***");
            this.attachmentDto = AttachmentDto.builder().build();
            LOGGER.info("*** Finished attachment Initialized ***\n***Initializing Attachment List ***");
            this.attachmentDtoList = new ArrayList<>();

            Optional<List<CustomAttachmentDto>> listOptional = documentOperationService
                    .retrieveAttachmentByTypeId(policyType.getId());

            LOGGER.info("** Fetched Attachment {}", listOptional.isPresent());
            if(listOptional.isPresent()) {
                for(CustomAttachmentDto caDto :  listOptional.get())
                    this.attachmentDtoList.add(caDto.getAttachmentDto());

            }
            // Set the default document size
            documentSize = 1024;
        }
    }

    public String encodeId(String id) {
        return encryptAndEncodeItem(id);
    }

    public void uploadImage(FileUploadEvent event) {
        LOGGER.info("*****************************************************************************************");
        UploadedFile file = event.getFile();

        if (file != null) {
            LOGGER.info("Start Policy Logo Uploading...");
            int index = file.getFileName().lastIndexOf('.');
            String path = getWebAppFilePath(companyLogoPath);

            if(policyType.getName() == null) {
                addErrorMessage("Please Enter the Document Type Name!");
                return;
            }
            String logoFileName = policyType.getName().replace(" ", "");

            try {
                Optional<String> imageFileName = fileUploadManagerService.saveSelectedImageFile(file.getInputstream(),
                        path, logoFileName, file.getFileName().substring(index));

                if (imageFileName.isPresent()) {
                    addInfoMessage("The Selected Logo " + file.getFileName() + " was successfully uploaded.");
                    this.policyType.setBgPic(imageFileName.get());
                    companyLogo = imageFileName.get();

                } else
                    addInfoMessage("The File " + file.getFileName() + "could not be uploaded.");

            } catch (Exception ioe) {
                ioe.printStackTrace();
            }
            LOGGER.info("Finished Uploading...");
        }

    }

}