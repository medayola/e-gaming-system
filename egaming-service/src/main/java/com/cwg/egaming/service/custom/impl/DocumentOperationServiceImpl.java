package com.cwg.egaming.service.custom.impl;


import com.cwg.egaming.domain.*;
import com.cwg.egaming.domain.dto.*;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.custom.*;
import com.cwg.egaming.service.dto.*;
import com.cwg.egaming.service.dto.service.GenericMailDto;
import com.cwg.egaming.service.exception.InvalidCartContentException;
import com.cwg.egaming.service.exception.InvalidDocumentDetailsException;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;
import com.cwg.egaming.service.exception.UserNotFoundException;
import com.cwg.egaming.service.gen.*;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.ZonedDateTime;
import java.util.*;


/**
 *  @author: Fatimah Alayaki
 *  @email: medayola@gmail.com, fatimah.alayaki@cwg-plc.com
 * @Created: 5/25/17
 */


@Service
public class DocumentOperationServiceImpl implements DocumentOperationService {


        private static Logger LOGGER = LoggerFactory.getLogger(DocumentOperationServiceImpl.class);

        @Autowired SystemAttachmentService systemAttachmentService;
        @Autowired AttachmentService attachmentService;
        @Autowired PolicyTypeService policyTypeService;
        @Autowired UploadedDocumentService uploadedDocumentService;
        @Autowired ApplicationFormService applicationFormService;
        @Autowired DocumentCycleService documentCycleService;
        @Autowired DocumentService documentService;

        @Autowired AgentTypeService agentTypeService;
        @Autowired PreAgentRegService preAgentRegService;
        @Autowired DocumentHolderService documentHolderService;
        @Autowired AgentRegStatusService agentRegStatusService;
        @Autowired DocumentCategoryService documentCategoryService;

        @Autowired ApplicationFormSelectedAgentService agentService;
        @Autowired FormDataService formDataService;
        @Autowired FormElementDefinitionService formElementDefinitionService;
        @Autowired UtilOperationService utilOperationService;
        @Autowired ApplicationFormSelectedAgentService selectedAgentService;
        @Autowired CartLineItemService cartLineItemService;
        @Autowired UserOperationService userOperationService;
        @Autowired PolicyOperationService policyOperationService;
        @Autowired PaymentOperationService paymentOperationService;
        @Autowired NotificationService notificationService;


        private List<ApplicationForm> applicationForms;

        @Value("${tender.file.name}")
        private String tenderFileName;


        @Override
        public Optional<List<SystemAttachmentDto>> retrieveAllDocument() {
            List<SystemAttachment> attachmentList = systemAttachmentService.findAll();

            if(attachmentList.isEmpty()) return Optional.empty();

            // CONVERT ENTITIES To DTO
            List<SystemAttachmentDto> systemAttachmentDtos =
                    (List<SystemAttachmentDto>) systemAttachmentService.entities2DTOs(attachmentList);

            return Optional.of(systemAttachmentDtos);
        }


        @Override
        public Optional<SystemAttachmentDto> retrieveDocumentById(String userTypeId) {
            SystemAttachment systemAttachment = systemAttachmentService.findByID(userTypeId);

            if(systemAttachment == null)
                return Optional.empty();

            return Optional.of(systemAttachmentService.entity2DTO(systemAttachment));
        }

        @Override
        public Optional<SystemAttachmentDto> retrieveOneDocumentByAgentType(String agentTypeId) {
            SystemAttachment systemAttachment = systemAttachmentService.getRepository().findByAgentType_Id(agentTypeId);

            if(systemAttachment == null) return Optional.empty();

            return Optional.of(systemAttachmentService.entity2DTO(systemAttachment));
        }

        @Override
        public Optional<List<SystemAttachmentDto>> searchForDocument(String searchValue) {

            List<SystemAttachment> systemAttachmentList = systemAttachmentService.getRepository().searchForEntityList(searchValue);

            return (systemAttachmentList.isEmpty())?Optional.empty():
                    Optional.of((List<SystemAttachmentDto>) systemAttachmentService.entities2DTOs(systemAttachmentList));
        }

        @Override
        public Optional<SystemAttachmentDto> createSystemDocument(SystemAttachmentDto systemAttachmentDto,
                                                                  CurrentAppUserDto currentAppUserDto)
                throws ModelAlreadyExistException {
            if(systemAttachmentDto == null) return Optional.empty();

            SystemAttachment systemAttachment = SystemAttachment.builder()
                    .name(systemAttachmentDto.getName())
                    .description(systemAttachmentDto.getDescription())
                    .agentType(agentTypeService.findByID(systemAttachmentDto.getAgentTypeId()))
                    .status(AppConstant.NEW_ENTITY)
                    .build();

            try {
                LOGGER.info("*** About Saving Attachment Details Type Details ***");
                systemAttachment = systemAttachmentService.saveNew(systemAttachment,
                        currentAppUserDto);
                LOGGER.info("*** Finished Saving User Type Details ***");

                return Optional.of(systemAttachmentService.entity2DTO(systemAttachment));

            } catch (Exception e) {
                e.printStackTrace();
                return Optional.empty();
            }
        }

        @Override
        public Optional<SystemAttachmentDto> modifyDocument(SystemAttachmentDto systemAttachmentDto,
                                                            CurrentAppUserDto currentAppUserDto)
                throws UserNotFoundException {
            if(systemAttachmentDto == null) return Optional.empty();

            SystemAttachment updatedSystemAttachment = systemAttachmentService.dto2Entity(systemAttachmentDto);
            updatedSystemAttachment.setName(systemAttachmentDto.getName());
            updatedSystemAttachment.setDescription(systemAttachmentDto.getDescription());
            updatedSystemAttachment.setAgentType(agentTypeService.findByID(systemAttachmentDto.getAgentTypeId()));
            systemAttachmentDto.setStatus(AppConstant.SEEN_ENTITY);

            try {
                LOGGER.info("*** About Saving Updated System Attachment Details, {}***");
                updatedSystemAttachment = systemAttachmentService.saveUpdate(updatedSystemAttachment, currentAppUserDto);
                LOGGER.info("*** Finished Saving Updated Attachment  Details ***");

                return Optional.of(systemAttachmentService.entity2DTO(updatedSystemAttachment));

            } catch (Exception e) {
                e.printStackTrace();
                return Optional.empty();
            }
        }

        @Override
        public Optional<SystemAttachmentDto> deleteDocument(SystemAttachmentDto systemAttachmentDto) throws UserNotFoundException {

            if(systemAttachmentDto == null)
                throw new UserNotFoundException("No Such Attachment  Found");

            SystemAttachment systemAttachment = systemAttachmentService.dto2Entity(systemAttachmentDto);

            SystemAttachment attachment = systemAttachmentService.delete(systemAttachment);
            LOGGER.info("**** Completed Deleting the attachment****");

            if(attachment == null)
                return Optional.of(systemAttachmentService.entity2DTO(systemAttachment));
            else
                return Optional.empty();
        }

        @Override
        public Optional<List<CustomAttachmentDto>> retrieveAllAttachmentDocument() {
            List<Attachment> attachmentList = attachmentService.findAll();

            if(attachmentList.isEmpty())
                return Optional.empty();

            // CONVERT ENTITIES To DTO
            List<CustomAttachmentDto> attachmentDtos = convertToCustomAttachmentDto(attachmentList);

            return Optional.of(attachmentDtos);
        }

        @Override
        public Optional<CustomAttachmentDto> retrieveAttachmentDocumentById(String userTypeId) {
            Attachment attachment = attachmentService.findByID(userTypeId);

            if(attachment == null)
                return Optional.empty();

            CustomAttachmentDto customAttachmentDto = convertToCustomAttachmentDto(attachment);

            return Optional.of(customAttachmentDto);
        }

        @Override
        public Optional<List<CustomAttachmentDto>> retrieveAttachmentByTypeId(String attachmentTypeId) {
            LOGGER.info("**** Attachment Id {} ", attachmentTypeId);
            List<Attachment> attachmentList = attachmentService.getRepository().findByAttachmentType(attachmentTypeId);

            LOGGER.info("*** Found a total of {} attachments ", attachmentList.size());
            if(attachmentList == null || attachmentList.isEmpty())
                return Optional.empty();

            List<CustomAttachmentDto> customAttachmentDtoList = convertToCustomAttachmentDto(attachmentList);

            return Optional.of(customAttachmentDtoList);
        }

        @Override
        public Optional<List<CustomAttachmentDto>> searchForAttachmentDocument(String searchValue) {
            List<Attachment> attachmentList = attachmentService.getRepository().searchForEntityList(searchValue);

            return (attachmentList.isEmpty())?Optional.empty():
                    Optional.of(convertToCustomAttachmentDto(attachmentList));
        }

        @Override
        public Optional<CustomAttachmentDto> createDocumentAttachment(CustomAttachmentDto attachmentDto, CurrentAppUserDto currentAppUserDto) throws ModelAlreadyExistException {
            if(attachmentDto == null)
                return Optional.empty();

            //getting all foreign entities for the Attachment
            PolicyTypeDto policyTypeDto = attachmentDto.getPolicyTypeDto();
            SystemAttachmentDto systemAttachmentDto = attachmentDto.getSystemAttachmentDto();
            AttachmentDto attachmentDto1 = attachmentDto.getAttachmentDto();

            SystemAttachment systemAttachment = null;
            PolicyType policyType = null;

            if(!isNull(policyTypeDto))
                policyType = policyTypeService.dto2Entity(policyTypeDto);
            if(!isNull(systemAttachmentDto))
                systemAttachment = systemAttachmentService.dto2Entity(systemAttachmentDto);

            Attachment attachment1 = Attachment.builder()
                    .name(attachmentDto1.getName())
                    .description(attachmentDto1.getDescription())
                    .extension(attachmentDto1.getExtension())
                    .fileSize(attachmentDto1.getFileSize())
                    .requiredDoc(attachmentDto1.isRequiredDoc())
                    .extensionRegex(AppConstant.RegexType.FILE_UPLOAD_ALLOW_TYPES
                            .replace("R", attachmentDto1.getExtension()))
                    .policyType(policyType)
                    .systemAttachment(systemAttachment)
                    .status(AppConstant.NEW_ENTITY)
                    .build();

            try {
                LOGGER.info("*** About Saving Attachment Details  ***");
                Attachment attachment = attachmentService.saveNew(attachment1,
                        currentAppUserDto);
                LOGGER.info("*** Finished Saving attachment Details ***");

                return Optional.of(convertToCustomAttachmentDto(attachment));

            } catch (Exception e) {
                e.printStackTrace();
                return Optional.empty();
            }
        }

        @Override
        public Optional<CustomAttachmentDto> modifyAttachmentDocument(CustomAttachmentDto attachmentDto,
                                                                      CurrentAppUserDto currentAppUserDto) throws UserNotFoundException {
            if (attachmentDto == null)
                return Optional.empty();

            //getting all foreign entities for the Attachment
            PolicyTypeDto policyTypeDto = attachmentDto.getPolicyTypeDto();
            SystemAttachmentDto systemAttachmentDto = attachmentDto.getSystemAttachmentDto();
            AttachmentDto attachmentDto1 = attachmentDto.getAttachmentDto();


            SystemAttachment systemAttachment = null;
            PolicyType policyType = null;

            LOGGER.info("about updating PolicyType {}", policyTypeDto);
            LOGGER.info("about updating the system attachment {}", systemAttachment);

            if(!isNull(policyTypeDto))
                policyType = policyTypeService.dto2Entity(policyTypeDto);
            if(!isNull(systemAttachmentDto))
                systemAttachment = systemAttachmentService.dto2Entity(systemAttachmentDto);

            Attachment sa = attachmentService.dto2Entity(attachmentDto1);
            sa.setName(attachmentDto1.getName());
            sa.setDescription(attachmentDto1.getDescription());
            sa.setExtension(attachmentDto1.getExtension());
            sa.setFileSize(attachmentDto1.getFileSize());
            sa.setExtensionRegex(AppConstant.RegexType.FILE_UPLOAD_ALLOW_TYPES
                    .replace("R", attachmentDto1.getExtension()));
            sa.setPolicyType(policyType);
            sa.setSystemAttachment(systemAttachment);
            sa.setStatus(AppConstant.SEEN_ENTITY);

            try {
                LOGGER.info("*** About Saving Updated Attachment Details, {}***");
                Attachment  attachment = attachmentService.saveUpdate(sa, currentAppUserDto);
                LOGGER.info("*** Finished Saving Updated Attachment  Details ***");

                return Optional.of(convertToCustomAttachmentDto(attachment));

            } catch (Exception e) {
                e.printStackTrace();
                return Optional.empty();
            }
        }

        @Override
        public Optional<CustomAttachmentDto> deleteAttachmentDocument(CustomAttachmentDto customAttachmentDto) throws UserNotFoundException {

            if(customAttachmentDto == null)
                throw new UserNotFoundException("No Such Attachment Found");

            Attachment attachment = attachmentService.dto2Entity(customAttachmentDto.getAttachmentDto());

            Attachment deletedAttachment = attachmentService.delete(attachment);
            LOGGER.info("**** Completed Deleting the attachment ****");

            if(deletedAttachment == null)
                return Optional.of(convertToCustomAttachmentDto(attachment));
            else
                return Optional.empty();

        }

        @Override
        public List<AttachmentDto> extractAttachmentDto(List<CustomAttachmentDto> customAttachmentDtos) {

            List<AttachmentDto> attachmentDtos = new ArrayList<>();

            if(customAttachmentDtos == null || customAttachmentDtos.isEmpty())
                return attachmentDtos;

            LOGGER.info("*** Extracting Attachment ***");
            for(CustomAttachmentDto cad : customAttachmentDtos)
                attachmentDtos.add(cad.getAttachmentDto());
            LOGGER.info("*** Extracted {} Attachment ***", attachmentDtos.size());

            return attachmentDtos;
        }

        @Override
        public Optional<UploadedDocument> saveUploadedDocument(String applicantId,
                                                               String filePath,
                                                               List<CustomAttachmentDto> customAttachmentDtoList,
                                                               CurrentAppUserDto currentAppUserDto)
                throws ModelAlreadyExistException {

            LOGGER.info("*** Pre-Validating Uploaded Document entry  *** ");
            if(applicantId == null || filePath == null || customAttachmentDtoList == null)
                return Optional.empty();

            List<UploadedDocument> uploadedDocumentList = new ArrayList<>();

            for(CustomAttachmentDto cad: customAttachmentDtoList) {
                if(cad.getFileName() == null) continue;

                Attachment attachment = attachmentService.dto2Entity(cad.getAttachmentDto());

                UploadedDocument uploadedDocument = UploadedDocument.builder()
                        .name(cad.getFileName())
                        .extension(cad.getFileName().substring(cad.getFileName().lastIndexOf(".") + 1))
                        .attachment(attachment)
                        .applicationId(applicantId)
                        .fileDocument(doFileAndBinaryConversion(filePath, cad.getFileName()))
                        .build();

                uploadedDocumentList.add(uploadedDocument);
            }

            try {
                LOGGER.info("*** About Saving Attached Document(s). Total: {} *** ", uploadedDocumentList.size());
                List<UploadedDocument> uploadedDocuments =
                        uploadedDocumentService.saveNew(uploadedDocumentList, currentAppUserDto);

                if(uploadedDocumentList != null && !uploadedDocumentList.isEmpty()) {
                    LOGGER.info("*** Completed Saving Attached Document(s) *** ");
                    deleteTempDir(filePath);
                    return Optional.of(uploadedDocuments.get(0));
                }

            } catch (Exception e) {
                e.printStackTrace();
            }

            return Optional.empty();
        }

        @Override
        public Optional<List<UploadedDocumentDto>> retrieveAttachedDocument(String applicantId) {
            Optional<List<UploadedDocument>> uploadedDocumentList = uploadedDocumentService
                    .getRepository()
                    .findUploadedDocumentByApplicationId(applicantId);

            if(!uploadedDocumentList.isPresent())
                return Optional.empty();

            return Optional.of((List<UploadedDocumentDto>) uploadedDocumentService.entities2DTOs(uploadedDocumentList.get()));
        }

        @Override
        public Optional<File> makeUserTempFile(String fileName, String filePath, byte[] contents){

            if(fileName == null || fileName == null || contents == null)
                return Optional.empty();

            File file = doFileAndBinaryConversion(filePath, fileName, contents);

            if(file == null)
                return Optional.empty();

            return Optional.of(file);
        }

        private byte[] doFileAndBinaryConversion(String filePath, String fileName) {
            byte[] byteArray = null;

            try {
                byteArray = Files.readAllBytes(Paths.get(filePath + File.separator + fileName));
            } catch (IOException e) {
                e.printStackTrace();
            }

            return byteArray;
        }

        private File doFileAndBinaryConversion(String filePath, String fileName, byte[] binaryFile) {

            // Will be reviewed later
            // save byte[] into a file
            Path path = Paths.get(filePath + File.separator + fileName);
            try {
                if (!Files.exists(path))
                    Files.createDirectories(path.getParent());
                Files.write((new File(filePath + File.separator + fileName)).toPath(), binaryFile);

            } catch (IOException e) {
                e.printStackTrace();
            }

            return new File(filePath + File.separator + fileName);
        }

        private boolean deleteTempDir(String filePath) {

            if(filePath == null)
                return false;

            try {
                FileUtils.deleteDirectory(new File(filePath));
            } catch (IOException e) {
                e.printStackTrace();
            }

            return true;
        }

        @Override
        public boolean validateAttachedDocument(List<CustomAttachmentDto> customAttachmentDtos) {
            int validUploadCount = 0;

            for(CustomAttachmentDto cad : customAttachmentDtos)
                if(cad.getFileName() != null)
                    validUploadCount++;

            return (customAttachmentDtos.size() == validUploadCount);
        }

    @Override
    public int validateAttachedDocument(List<CustomAttachmentDto> customAttachmentDtos, int totalRequiredDocument) {
        int validUploadCount = 0;

        for(CustomAttachmentDto cad : customAttachmentDtos)
            if(cad.getFileName() != null && cad.getAttachmentDto().isRequiredDoc())
                validUploadCount++;

        return (totalRequiredDocument - validUploadCount);
    }

    /*****************************************************************************************************************/
        /******************************************   IMPLEMENTING DOCUMENTS CYCLE METHODS *************************************************/
    @Override
    public Optional<List<DocumentCategoryDto>> searchForDocumentCategory(String searchValue) {
        List<DocumentCategory> categoryList = documentCategoryService.getRepository().searchForEntityList(searchValue);

        return (categoryList.isEmpty())?Optional.empty():
                Optional.of((List<DocumentCategoryDto>) documentCategoryService.entities2DTOs(categoryList));
    }

    @Override
    public Optional<DocumentCategoryDto> createNewDocumentCategory(DocumentCategoryDto documentCategoryDto, CurrentAppUserDto currentAppUserDto) throws ModelAlreadyExistException {
        if(documentCategoryDto == null)
            return Optional.empty();

        DocumentCategory documentCategory = DocumentCategory.builder()
                .name(documentCategoryDto.getName())
                .description(documentCategoryDto.getDescription())
                .status(AppConstant.NEW_ENTITY)
                .build();

        try {
            LOGGER.info("***** About Saving Category Details ******");
            documentCategory = documentCategoryService.saveNew(documentCategory,
                    currentAppUserDto);
            LOGGER.info("*** Finished Saving Category Details ***");

            return Optional.of(documentCategoryService.entity2DTO(documentCategory));

        } catch (Exception e) {
            e.printStackTrace();
            return Optional.empty();
        }

    }
    @Override
    public Optional<DocumentCategoryDto> modifyDocumentCategoryDto(DocumentCategoryDto documentCategoryDto, CurrentAppUserDto currentAppUserDto) throws UserNotFoundException {
        if(documentCategoryDto == null)
            return Optional.empty();

        DocumentCategory documentCategory;
        DocumentCategory category = documentCategoryService.dto2Entity(documentCategoryDto);
        category.setName(documentCategoryDto.getName());
        category.setDescription(documentCategoryDto.getDescription());
        category.setStatus(AppConstant.SEEN_ENTITY);

        try {
            LOGGER.info("*** About Saving Updated Category Details, {}-{} ***",category.getName(), category.getDescription());
            category = documentCategoryService.saveUpdate(category, currentAppUserDto);
            LOGGER.info("*** Finished Saving Updated Cycle  Details ***");

            return Optional.of(documentCategoryService.entity2DTO(category));

        } catch (Exception e) {
            e.printStackTrace();
            return Optional.empty();
        }

    }

    @Override
    public Optional<DocumentCategoryDto> deleteDocumentategory(DocumentCategoryDto documentCategoryDto) throws UserNotFoundException {
        if(documentCategoryDto == null)
            throw new UserNotFoundException("No Such Document Category Found");

        DocumentCategory category = documentCategoryService.dto2Entity(documentCategoryDto);

        LOGGER.info("**** About Deleting category ****");
        DocumentCategory category1 = documentCategoryService.delete(category);
        LOGGER.info("**** Completed Deleting the Category ****");

        if(category1 == null)
            return Optional.of(documentCategoryService.entity2DTO(category));
        else
            return Optional.empty();
    }

    @Override
    public Optional<List<DocumentCategoryDto>> retrieveAllDocumentCategory() {
        List<DocumentCategory> categoryList = documentCategoryService.findAll();

        if(categoryList.isEmpty())
            return Optional.empty();

        // CONVERT ENTITIES To DTO
        List<DocumentCategoryDto> categoryDtos =
                (List<DocumentCategoryDto>) documentCategoryService.entities2DTOs(categoryList);

        return Optional.of(categoryDtos);
    }

    @Override
    public Optional<List<CustomDocumentCategory>> retrieveCustomDocumentCategory(String docCategoryType) {
        List<DocumentCategory> categoryList = documentCategoryService.getRepository().findAllByName(docCategoryType);
        List<CustomDocumentCategory> customCategoryList = new ArrayList<>();

        if(categoryList.isEmpty()) return Optional.empty();

        // CONVERT ENTITIES To DTO
        categoryList.stream().forEach(dc -> {
            Optional<List<PolicyTypeDto>> typeDtoList =
                    policyOperationService.retrieveAllPolicyTypeByDocumentCategoryAndVisibility(dc.getId(),
                            AppConstant.DocumentTypeAccess.PUBLIC_ACCESS_VIEW);

            customCategoryList.add(
                    CustomDocumentCategory.builder()
                            .id(dc.getId())
                            .name(dc.getName())
                            .policyTypeDtoList(typeDtoList.isPresent()?typeDtoList.get():new ArrayList<>())
                            .build()
            );
        });
        LOGGER.info("*** Finished Retrieving and Building Custom Document Category/Type *** {}",
                customCategoryList.size());

        return Optional.of(customCategoryList);
    }

    @Override
    public Optional<List<CustomDocumentCategory>> retrieveCustomDocumentCategory() {
        List<DocumentCategory> categoryList = documentCategoryService.findAll();
        List<CustomDocumentCategory> customCategoryList = new ArrayList<>();

        LOGGER.info("*** Validating Document Category List Retrieved ***");
        if(categoryList.isEmpty()) return Optional.empty();

        categoryList.stream().forEach(dc -> {
            Optional<List<PolicyTypeDto>> typeDtoList =
                    policyOperationService.retrieveAllPolicyTypeByDocumentCategoryAndVisibility(dc.getId(),
                    AppConstant.DocumentTypeAccess.PUBLIC_ACCESS_VIEW);

            customCategoryList.add(
                    CustomDocumentCategory.builder()
                            .id(dc.getId())
                            .name(dc.getName())
                            .policyTypeDtoList(typeDtoList.isPresent()?typeDtoList.get():new ArrayList<>())
                            .build()
            );
        });
        LOGGER.info("*** Finished Retrieving and Building Custom Document Category/Type *** {}",
                customCategoryList.size());

        return Optional.of(customCategoryList);
    }

    @Override
    public Optional<DocumentCategoryDto> retrieveDocumentCategoryById(String documentId) {
        DocumentCategory appUserType = documentCategoryService.findByID(documentId);

        if(appUserType == null) return Optional.empty();

        // CONVERT ENTITY To DTO
        DocumentCategoryDto appUserTypeDto = documentCategoryService.entity2DTO(appUserType);

        return Optional.of(appUserTypeDto);
    }

    /*****************************************************************************************************************/


        @Override
        public Optional<List<DocumentCycleDto>> searchForDocumentCycle(String searchValue) {
            List<DocumentCycle> cycleList = documentCycleService.getRepository().searchForEntityList(searchValue);

            return (cycleList.isEmpty())?Optional.empty():
                    Optional.of((List<DocumentCycleDto>) documentCycleService.entities2DTOs(cycleList));
        }

        @Override
        public Optional<DocumentCycleDto> createNewDocumentCycle(DocumentCycleDto documentCycleDto, CurrentAppUserDto currentAppUserDto) throws ModelAlreadyExistException {
            if(documentCycleDto == null)
                return Optional.empty();

            DocumentCycle cycle = DocumentCycle.builder()
                    .name(documentCycleDto.getName())
                    .description(documentCycleDto.getDescription())
                    .duration(documentCycleDto.getDuration())
                    .status(AppConstant.NEW_ENTITY)
                    .build();

            try {
                LOGGER.info("***** About Saving Cycle Details ******");
                cycle = documentCycleService.saveNew(cycle,
                        currentAppUserDto);
                LOGGER.info("*** Finished Saving Cycle Details ***");

                return Optional.of(documentCycleService.entity2DTO(cycle));

            } catch (Exception e) {
                e.printStackTrace();
                return Optional.empty();
            }

        }


        @Override
        public Optional<DocumentCycleDto> modifyDocumentCycleDto(DocumentCycleDto documentCycleDto, CurrentAppUserDto currentAppUserDto) throws UserNotFoundException {
            if(documentCycleDto == null)
                return Optional.empty();

            DocumentCycle cycle;
            DocumentCycle cycle1 = documentCycleService.dto2Entity(documentCycleDto);
            cycle1.setName(documentCycleDto.getName());
            cycle1.setDescription(documentCycleDto.getDescription());
            cycle1.setDuration(documentCycleDto.getDuration());
            cycle1.setStatus(AppConstant.SEEN_ENTITY);

            try {
                LOGGER.info("*** About Saving Updated CycleDetails, {}-{} ***",cycle1.getName(), cycle1.getName());
                cycle = documentCycleService.saveUpdate(cycle1, currentAppUserDto);
                LOGGER.info("*** Finished Saving Updated Cycle  Details ***");

                return Optional.of(documentCycleService.entity2DTO(cycle));

            } catch (Exception e) {
                e.printStackTrace();
                return Optional.empty();
            }

        }

        @Override
        public Optional<DocumentCycleDto> deleteDocumentCycle(DocumentCycleDto documentCycleDto) throws UserNotFoundException {
            if(documentCycleDto == null)
                throw new UserNotFoundException("No Such Cycle Found");

            DocumentCycle cycle = documentCycleService.dto2Entity(documentCycleDto);

            LOGGER.info("**** About Deleting Cycle ****");
            DocumentCycle cycle1 = documentCycleService.delete(cycle);
            LOGGER.info("**** Completed Deleting the cycle ****");

            if(cycle1 == null)
                return Optional.of(documentCycleService.entity2DTO(cycle));
            else
                return Optional.empty();
        }

        @Override
        public Optional<List<DocumentCycleDto>> retrieveAllDocumentCycle() {
            List<DocumentCycle> cycleList = documentCycleService.findAll();

            if(cycleList.isEmpty())
                return Optional.empty();

            // CONVERT ENTITIES To DTO
            List<DocumentCycleDto> cycleDtos =
                    (List<DocumentCycleDto>) documentCycleService.entities2DTOs(cycleList);

            return Optional.of(cycleDtos);
        }

        @Override
        public Optional<DocumentCycleDto> retrieveDocumentCycleById(String userTypeId) {

            DocumentCycle appUserType = documentCycleService.findByID(userTypeId);

            if(appUserType == null) return Optional.empty();

            // CONVERT ENTITY To DTO
            DocumentCycleDto appUserTypeDto = documentCycleService.entity2DTO(appUserType);

            return Optional.of(appUserTypeDto);
        }

        @Override
        public Optional<List<ApplicationFormDto>> getAllApplicationForms() {
            List<ApplicationForm> applicationFormList = applicationFormService.findAll();

            return (!applicationFormList.isEmpty())?
                    Optional.of((List<ApplicationFormDto>)applicationFormService.entities2DTOs(applicationFormList))
                    :Optional.empty();
        }

        @Override
        public Optional<List<ApplicationFormDto>> getApplicationFormsByStatus(String statusId) {
            if(statusId == null) return Optional.empty();
            List<ApplicationForm> applicationFormList = applicationFormService.getRepository()
                    .findByApplicationStatusId(statusId);

            return (!applicationFormList.isEmpty())?
                    Optional.of((List<ApplicationFormDto>)applicationFormService.entities2DTOs(applicationFormList))
                    :Optional.empty();
        }

        @Override
        public Optional<List<CustomApplicationDto>> getAllCustomApplicationForms() {
            List<ApplicationForm> applicationFormList = applicationFormService.findAll();

            return (!applicationFormList.isEmpty())?
                    Optional.of(convertToCustomApplicationDto(applicationFormList, true)):Optional.empty();
        }

//    @Override
//    public Optional<List<CustomDocumentCategory>> getAllTenderCustomApplicationForms() {
//        List<ApplicationForm> applicationFormList = applicationFormService.findAll();
//
//        return (!applicationFormList.isEmpty())?
//                Optional.of(convertToCustomApplicationDto(applicationFormList, true)):Optional.empty();
//    }

    @Override
    public Optional<List<CustomApplicationDto>> getCustomApplicationFormsWithPaymentStatus(String status) {

        List<ApplicationForm> applicationFormList = applicationFormService.findAll();

        List<CustomApplicationDto> convertedCustomApplicationDtoList = (!applicationFormList.isEmpty())?
                convertToCustomApplicationDto(applicationFormList, true)
                :new ArrayList<>();

        List<CustomApplicationDto> customApplicationDtoList
                = extractApplicationWithPayment(convertedCustomApplicationDtoList, status);

        return (!customApplicationDtoList.isEmpty())? Optional.of(customApplicationDtoList):Optional.empty();
    }

    @Override
        public Optional<List<CustomApplicationDto>> getCustomApplicationFormsByStatus(String statusId) {
            if(statusId == null) return Optional.empty();
            List<ApplicationForm> applicationFormList = applicationFormService.getRepository()
                    .findByApplicationStateId(statusId);

            return (!applicationFormList.isEmpty())?
                    Optional.of(convertToCustomApplicationDto(applicationFormList, true)):Optional.empty();
        }

    @Override
    public Optional<List<CustomApplicationDto>> getCustomApplicationFormsByApplicantId(String applicantId) {
        if(applicantId == null) return Optional.empty();

        List<ApplicationForm> applicationFormList = applicationFormService.getRepository()
                .findByDocumentHolder_Id(applicantId);

        List<CustomApplicationDto> customApplicationDtoList
                = extractApplicationWithPayment(
                        convertToCustomApplicationDto(applicationFormList, true),
                        AppConstant.PaymentStatus.PAID);

        return (!customApplicationDtoList.isEmpty())? Optional.of(customApplicationDtoList) : Optional.empty();
    }

    @Override
    public Optional<CustomApplicationDto> getCustomApplicationFormByReference(String refNumber) {
        if(refNumber == null) return Optional.empty();
        Optional<ApplicationForm> applicationForm = applicationFormService.getRepository().findByReferenceCode(refNumber);

        return (applicationForm.isPresent())?
                Optional.of(convertToCustomApplicationDto(applicationForm.get())):Optional.empty();
    }



    @Override
    public Optional<CustomApplicationDto> getCustomApplicationFormByDocName(String policyName) {
        if(policyName == null) return Optional.empty();
        Optional<ApplicationForm> applicationForm = applicationFormService.getRepository().findByDocumentTypeName(policyName);

        return (applicationForm.isPresent())?
                Optional.of(convertToCustomApplicationDto(applicationForm.get())):Optional.empty();
    }

    @Override
    public Optional<CustomApplicationDto> getApplicationFormById(String applicationId) {
            if(applicationId == null) return Optional.empty();
            ApplicationForm applicationForm = applicationFormService.findByID(applicationId);

            return (applicationForm != null)?
                    Optional.of(convertToCustomApplicationDto(applicationForm)):Optional.empty();
    }

        /*********************************************************************************************
         * Application Form Services
         *********************************************************************************************/

        @Override
        public Optional<List<ApplicationFormDto>> getApplicationForms(String refCode, String status) {
            if(refCode == null || status == null) return Optional.empty();
            List<ApplicationForm> applicationFormList = applicationFormService.getRepository()
                    .findByReferenceCodeAndApplicationStatusId(refCode, status);

            return (!applicationFormList.isEmpty())?
                    Optional.of((List<ApplicationFormDto>)applicationFormService.entities2DTOs(applicationFormList))
                    :Optional.empty();
        }

        @Override
        public Optional<ApplicationFormDto> getApplicationForm(String applicationId) {
            if(applicationId == null) return Optional.empty();
            ApplicationForm applicationForm = applicationFormService.findByID(applicationId);

            return (applicationForm != null)?
                    Optional.of(applicationFormService.entity2DTO(applicationForm))
                    :Optional.empty();
        }

        @Override
        public Optional<ApplicationFormDto> saveApplicationForm(Optional<CartDto> cartDto,
                                                                CurrentAppUserDto currentAppUserDto)
                throws InvalidCartContentException {
            if(!cartDto.isPresent()) throw new InvalidCartContentException("No Content");

            // 1. Retrieve the list of cart line items
            Optional<List<CartLineItem>> cartLineItemList = cartLineItemService.getRepository()
                    .findByCart_Id(cartDto.get().getId());
            LOGGER.info("Found Cart: {}", cartLineItemList);
            if(!cartLineItemList.isPresent() || cartLineItemList.get().isEmpty()) return Optional.empty();
            List<CartLineItem> cartLineItems = cartLineItemList.get();
            // 2. Create the Application Form(s)
            applicationForms = new ArrayList<>();
            cartLineItems.stream().forEach(cli -> applicationForms.add(
                    ApplicationForm.builder()
                            .documentTypeName(cli.getProductName())
                            .amount(cli.getProductPrice())
                            .applicationStatusId(null)
                            .formData(cli.getFormData())
                            .policyType(cli.getPolicyType())
                            .referenceCode(cartDto.get().getCartCode())
                            .build()
            ));

            // 3. Save the application form
            try {
                applicationForms = applicationFormService.saveNew(applicationForms, currentAppUserDto);
            } catch (Exception e) {
                LOGGER.error("*** Saving the application form failed: {}", e.getLocalizedMessage());
                throw new InvalidCartContentException("Could not Save the Cart Details");
            }

            return Optional.of(applicationFormService.entity2DTO(applicationForms.get(0)));
        }

        @Override
        public Optional<ApplicationFormDto> saveApplicationForm(Optional<ApplicationFormDto> applicationFormDto,
                                                                Optional<List<FormGroup>> formGroups,
                                                                CurrentAppUserDto currentAppUserDto) throws InvalidCartContentException {
            if(!applicationFormDto.isPresent() || !formGroups.isPresent()) throw new InvalidCartContentException("No Content");

            // 1. Retrieve the Form Element Definition for the selected policy type
            Optional<FormElementDefinition> elementDefinition = formElementDefinitionService.getRepository()
                    .findByPolicyType_Id(applicationFormDto.get().getPolicyTypeId());

            // 2. Save the Form entry
            FormData formData = saveFormData(FormData.builder()
                    .formReferenceNumber(applicationFormDto.get().getDocumentId())
                    .formDataEntry(utilOperationService.generateJsonObjectFromFormGroup(formGroups.get()))
                    .formElementDefinition(elementDefinition.get())
                    .build(), currentAppUserDto);

            // 3. Build and Save the Application Form
            ApplicationForm applicationForm = ApplicationForm.builder()
                    .documentTypeName(applicationFormDto.get().getDocumentTypeName())
                    .amount(applicationFormDto.get().getAmount())
                    .applicationStatusId(null)
                    .formData(formData)
                    .policyType(policyTypeService.findByID(applicationFormDto.get().getPolicyTypeId()))
                    .referenceCode(applicationFormDto.get().getReferenceCode())
                    .build();

            // 4. Save the application form
            try {
                applicationForm = applicationFormService.saveNew(applicationForm, currentAppUserDto);
            } catch (Exception e) {
                LOGGER.error("*** Saving the application form failed: {}", e.getLocalizedMessage());
                throw new InvalidCartContentException("Could not Save the Cart Details");
            }

            return Optional.of(applicationFormService.entity2DTO(applicationForm));
        }

        @Override
        public Optional<ApplicationFormDto> saveApplicationForm(Optional<ApplicationFormDto> applicationFormDto,
                                                                Optional<PreAgentRegDto> preAgentRegDto,
                                                                Optional<List<FormGroup>> formGroups,
                                                                CurrentAppUserDto currentAppUserDto) throws InvalidCartContentException {
            if(!applicationFormDto.isPresent() || !preAgentRegDto.isPresent() || !formGroups.isPresent())
                throw new InvalidCartContentException("No Content");

            // 1. Retrieve the Form Element Definition for the selected policy type
            Optional<FormElementDefinition> elementDefinition = formElementDefinitionService.getRepository()
                    .findByPolicyType_Id(applicationFormDto.get().getPolicyTypeId());

            // 2. Save the Form entry
            FormData formData = saveFormData(FormData.builder()
                    .formReferenceNumber(applicationFormDto.get().getDocumentId())
                    .formDataEntry(utilOperationService.generateJsonObjectFromFormGroup(formGroups.get()))
                    .formElementDefinition(elementDefinition.get())
                    .build(), currentAppUserDto);

            // 3. Build and Save the Application Form
            ApplicationForm applicationForm = ApplicationForm.builder()
                    .documentTypeName(applicationFormDto.get().getDocumentTypeName())
                    .amount(applicationFormDto.get().getAmount())
                    .applicationStatusId(applicationFormDto.get().getApplicationStatusId())
                    .formData(formData)
                    .policyType(policyTypeService.findByID(applicationFormDto.get().getPolicyTypeId()))
                    .referenceCode(applicationFormDto.get().getReferenceCode())
                    .build();

            // 4. Save the application form
            try {
                applicationForm = applicationFormService.saveNew(applicationForm, currentAppUserDto);
                // Link application form to the selected underwriter (agent)
                ApplicationFormSelectedAgent formSelectedAgent = agentService.saveNew(
                        ApplicationFormSelectedAgent.builder()
                                .applicationForm(applicationForm)
                                .preAgentReg(preAgentRegService.dto2Entity(preAgentRegDto.get()))
                                .build(),
                        currentAppUserDto);
                if(formSelectedAgent != null) return Optional.of(applicationFormService.entity2DTO(applicationForm));

            } catch (Exception e) {
                LOGGER.error("*** Saving the application form failed: {}", e.getLocalizedMessage());
                throw new InvalidCartContentException("Could not Save the Cart Details");
            }

            return Optional.empty();
        }


        @Override
        public Optional<ApplicationFormDto> saveApplicationForm(Optional<ApplicationFormDto> applicationFormDto,
                                                                Optional<PreAgentRegDto> preAgentRegDto,
                                                                Optional<CustomUserDto> customUserDto,
                                                                Optional<List<FormGroup>> formGroups,
                                                                CurrentAppUserDto currentAppUserDto) throws InvalidCartContentException {
            if(!applicationFormDto.isPresent() || !preAgentRegDto.isPresent()
                    || !customUserDto.isPresent() || !formGroups.isPresent())
                throw new InvalidCartContentException("No Content");

            // 1. Retrieve the Form Element Definition for the selected policy type
            Optional<FormElementDefinition> elementDefinition = formElementDefinitionService.getRepository()
                    .findByPolicyType_Id(applicationFormDto.get().getPolicyTypeId());

            Optional<AgentRegStatus> agentRegStatus = agentRegStatusService.getRepository()
                    .findAgentRegStatusByStatusCodeEquals(AppConstant.RegistrationStatus.PENDING);
            String applicationStatus = agentRegStatus.get().getId();
            LOGGER.info("*** PENDING APPLICATION STATUS {}", applicationStatus);

            // Do a check for existing user
            Optional<AppUser> appUser;
            try {  appUser = userOperationService.createQuickUser(customUserDto.get(), currentAppUserDto);}
            catch (ModelAlreadyExistException e) {
                LOGGER.error("ModelAlreadyExistException: {}", e.getLocalizedMessage());
                return Optional.empty();
            }

            // 2. Save the Form entry
            FormData formData = saveFormData(FormData.builder()
                    .formReferenceNumber(applicationFormDto.get().getDocumentId())
                    .formDataEntry(utilOperationService.generateJsonObjectFromFormGroup(formGroups.get()))
                    .formElementDefinition(elementDefinition.get())
                    .build(), currentAppUserDto);

            // 3. Build and Save the Application Form
            ApplicationForm applicationForm = ApplicationForm.builder()
                    .documentTypeName(applicationFormDto.get().getDocumentTypeName())
                    .amount(applicationFormDto.get().getAmount())
                    .applicationStatusId(applicationStatus)
                    .documentHolder(getDocumentHolder(appUser, currentAppUserDto))
                    .formData(formData)
                    .policyType(policyTypeService.findByID(applicationFormDto.get().getPolicyTypeId()))
                    .referenceCode(applicationFormDto.get().getReferenceCode().substring(0,8))
                    .build();

            LOGGER.info("Application Status {}", applicationForm.getApplicationStatusId());
            // For some reason unknown, the application status id is not getting updated
            applicationForm.setApplicationStatusId(applicationStatus);

            // 4. Save the application form
            try {
                ApplicationForm applicationForm1 = applicationFormService.saveNew(applicationForm, currentAppUserDto);

                // Complete the linking of the application form to the selected underwriter (agent)
                ApplicationFormSelectedAgent formSelectedAgent = agentService.saveNew(
                        ApplicationFormSelectedAgent.builder()
                                .applicationForm(applicationForm1)
                                .preAgentReg(preAgentRegService.dto2Entity(preAgentRegDto.get()))
                                .build(),
                        currentAppUserDto);

                if(formSelectedAgent != null) return Optional.of(applicationFormService.entity2DTO(applicationForm1));

            } catch (Exception e) {
                LOGGER.error("*** Saving the application form  along with selected Agent failed: {}", e.getLocalizedMessage());
                throw new InvalidCartContentException("Could not Save the Application Details");
            }

            return Optional.empty();
        }

    @Override
    public Optional<ApplicationFormDto> saveApplicationForm(Optional<ApplicationFormDto> applicationFormDto,
                                                            List<FormDataDto> formData,
                                                            CurrentAppUserDto currentAppUserDto) throws InvalidCartContentException {

            if(!applicationFormDto.isPresent() || !Optional.ofNullable(formData).isPresent()
                || Optional.ofNullable(formData).get().isEmpty())
            throw new InvalidCartContentException("No Content");

        // 1. Retrieve the Form Element Definition for the selected policy type
        Optional<FormElementDefinition> elementDefinition = formElementDefinitionService.getRepository()
                .findByPolicyType_Id(applicationFormDto.get().getPolicyTypeId());

        Optional<AgentRegStatus> agentRegStatus = agentRegStatusService.getRepository()
                .findAgentRegStatusByStatusCodeEquals(AppConstant.RegistrationStatus.PENDING);

        String applicationStatus = agentRegStatus.get().getId();
        LOGGER.info("*** PENDING APPLICATION STATUS {}", applicationStatus);

        // Do a check for existing user
        Optional<AppUser> appUser = Optional.ofNullable(currentAppUserDto.getAppUser());
        if(!appUser.isPresent()) return Optional.empty();

        // Create an application list object to deal with batch submission
        List<ApplicationForm> applicationFormList = new ArrayList<>();
        FormElementDefinition fed = formElementDefinitionService.findByID(formData.get(0).getFormElementDefinitionId());

        formData.forEach(fm -> {
            FormData form_data = FormData.builder()
                    .formDataEntry(fm.getFormDataEntry())
                    .formElementDefinition(fed)
                    .formReferenceNumber(fm.getFormReferenceNumber())
                    .build();
            // 2. Save the Form entry
            FormData formData1 = saveFormData(form_data, currentAppUserDto);
            // Collect the Application Form and link to Form Data
            applicationFormList.add(ApplicationForm.builder()
                    .documentTypeName(applicationFormDto.get().getDocumentTypeName())
                    .amount(applicationFormDto.get().getAmount())
                    .applicationStatusId(applicationStatus)
                    .documentHolder(getDocumentHolder(appUser, currentAppUserDto))
                    .formData(formData1)
                    .policyType(policyTypeService.findByID(applicationFormDto.get().getPolicyTypeId()))
                    .referenceCode(applicationFormDto.get().getReferenceCode().substring(0,8))
                    .build());
        });

        // 4. Save the application form
        try {
            List<ApplicationForm> applicationForm1 = applicationFormService.saveNew(applicationFormList, currentAppUserDto);

            if(applicationForm1 != null && !applicationForm1.isEmpty())
                return Optional.of(applicationFormService.entity2DTO(applicationForm1.get(0)));

        } catch (Exception e) {
            LOGGER.error("*** Saving the application form  along with selected Agent failed: {}", e.getLocalizedMessage());
            throw new InvalidCartContentException("Could not Save the Cart Details");
        }

        return Optional.empty();
    }

    @Override
    public Optional<List<ApplicationFormDto>> saveApplicationForm(List<DemandNoticeDto> demandNoticeDtoList,
                                                            CurrentAppUserDto currentAppUserDto)
            throws InvalidCartContentException {

        if(demandNoticeDtoList == null || demandNoticeDtoList.isEmpty())
            throw new InvalidCartContentException("No details to process");

        // 1. Retrieve the Form Element Definition for the submitted demand notice
        Optional<FormElementDefinition> elementDefinition = formElementDefinitionService.getRepository()
                .findByPolicyType_Id(demandNoticeDtoList.get(0).getPolicyTypeDto().getId());

        // 2. Create an application list object to deal with batch submission
        List<ApplicationForm> applicationFormList = new ArrayList<>();

        Optional<AgentRegStatus> agentRegStatus = agentRegStatusService.getRepository()
                .findAgentRegStatusByStatusCodeEquals(AppConstant.RegistrationStatus.PENDING);

        String applicationStatus = agentRegStatus.get().getId();
        LOGGER.info("*** PENDING APPLICATION STATUS {}", applicationStatus);

        demandNoticeDtoList.forEach(demandNoticeDto -> {

            // 3. Do a check for existing user
            Optional<AppUser> appUser = Optional.empty();
            try {  appUser = userOperationService.createQuickUser(CustomUserDto.builder()
                    .appUser(AppUserDto.builder()
                            .email(checkForNotAvailable(demandNoticeDto.getEmail()))
                            .build())
                    .appUserDetail(AppUserDetailDto.builder()
                            .firstName(demandNoticeDto.getBusinessName())
                            .phoneNumber(checkForNotAvailable(demandNoticeDto.getPhone()))
                            .build())
                    .build(), currentAppUserDto);
            }
            catch (ModelAlreadyExistException e) {
                LOGGER.error("ModelAlreadyExistException: {}", e.getLocalizedMessage());
            }

            // Check for user creation here. TODO:
            // 4. Build and Save the Corresponding Form Data
            FormData formData1 = saveFormData(FormData.builder()
                    .formDataEntry(demandNoticeDto.getFormDataDto().getFormDataEntry())
                    .formElementDefinition(elementDefinition.get())
                    .formReferenceNumber(demandNoticeDto.getBillNumber())
                    .build(), currentAppUserDto);

            // Collect the Application Form and link to Form Data
            applicationFormList.add(ApplicationForm.builder()
                    .documentTypeName(demandNoticeDto.getPolicyTypeDto().getName())
                    .amount(demandNoticeDto.getTotalAmount())
                    .applicationStatusId(applicationStatus)
                    .documentHolder(getDocumentHolder(appUser, currentAppUserDto))
                    .formData(formData1)
                    .policyType(policyTypeService.findByID(demandNoticeDto.getPolicyTypeDto().getId()))
                    .referenceCode(demandNoticeDto.getBillNumber())
                    .build());
        });

        // 4. Save the application form
        try {
            List<ApplicationForm> savedApplicationList
                    = applicationFormService.saveNew(applicationFormList, currentAppUserDto);

            if(Optional.ofNullable(savedApplicationList).isPresent() && !savedApplicationList.isEmpty())
                return Optional.of((List<ApplicationFormDto>)applicationFormService.entities2DTOs(savedApplicationList));

        } catch (Exception e) {
            LOGGER.error("*** Saving the application form from Demand Notice along with: {}", e.getLocalizedMessage());
            throw new InvalidCartContentException("Could not Save all  Details");
        }

        return Optional.empty();
    }

    private String checkForNotAvailable(String email_phone) {
            return (email_phone != null && !email_phone.matches("NA|N/A|na|n/a" ))?email_phone:null;
    }

    @Override
    public Optional<DocumentHolder> createOrRetrieveDocumentHolder(Optional<CustomUserDto> customUserDto, CurrentAppUserDto currentAppUserDto) {
        if(!customUserDto.isPresent()) return Optional.empty();

        // Get AppUser
        Optional<AppUser> appUser = null;
        try {
            appUser = utilOperationService.verifyEntityExistence(
                    customUserDto.get().getAppUser().getId(),
                    AppConstant.EntityType.AGENT);
        } catch (ModelAlreadyExistException e) {
            e.printStackTrace();
            Optional.empty();
        }

        DocumentHolder documentHolder = getDocumentHolder(appUser, currentAppUserDto);
        return Optional.ofNullable(documentHolder);
    }

    private DocumentHolder getDocumentHolder(Optional<AppUser> appUser, CurrentAppUserDto currentAppUserDto) {
            // Check if DocumentHolder exist
            DocumentHolder holder = documentHolderService.findByID(appUser.get().getId());
            if(holder != null) return holder;
            holder = DocumentHolder.builder().id(appUser.get().getId()).appUser(appUser.get()).build();

            try { holder = documentHolderService.saveNew(holder, currentAppUserDto);} catch (Exception e) {
                e.printStackTrace();
            }
            return holder;
    }

        @Override
        public Optional<ApplicationFormDto> updateApplicationForm(Optional<ApplicationFormDto> applicationFormDto,
                                                                  Optional<List<FormGroup>> formGroups,
                                                                  CurrentAppUserDto currentAppUserDto)
                throws InvalidCartContentException {
            if(!applicationFormDto.isPresent() || !formGroups.isPresent())
                throw new InvalidCartContentException("No Content to Update");

            // 1. Build and Save the Application Form
            ApplicationForm updateApplicationForm = applicationFormService.dto2Entity(applicationFormDto.get());
            updateApplicationForm.setDocumentTypeName(applicationFormDto.get().getDocumentTypeName());
            updateApplicationForm.setAmount(applicationFormDto.get().getAmount());
            updateApplicationForm.setApplicationStatusId(applicationFormDto.get().getApplicationStatusId());
            updateApplicationForm.setFormData(formDataService.findByID(applicationFormDto.get().getFormDataId()));
            updateApplicationForm.setPolicyType(policyTypeService.findByID(applicationFormDto.get().getPolicyTypeId()));
            updateApplicationForm.setReferenceCode(applicationFormDto.get().getReferenceCode());

            // 4. Save the updated application form
            try {
                updateApplicationForm = applicationFormService.saveUpdate(updateApplicationForm, currentAppUserDto);
            } catch (Exception e) {
                LOGGER.error("*** Updating the application form failed: {}", e.getLocalizedMessage());
                throw new InvalidCartContentException("Could not Update the Cart Details");
            }

            return Optional.of(applicationFormService.entity2DTO(updateApplicationForm));
        }

        @Override
        public Optional<ApplicationFormDto> saveApplicationForms(Optional<List<ApplicationFormDto>> applicationFormDto,
                                                                 CurrentAppUserDto currentAppUserDto)
                throws InvalidCartContentException {
            if(!applicationFormDto.isPresent() || applicationFormDto.get().isEmpty())
                throw new InvalidCartContentException("Invalid or Empty Application Form Content");

            // 1. Save the application form
            applicationForms = new ArrayList<>();
            try {
                applicationForms = applicationFormService.saveNew(applicationForms, currentAppUserDto);
            } catch (Exception e) {
                LOGGER.error("*** Saving the application form details failed: {}", e.getLocalizedMessage());
                throw new InvalidCartContentException("Could not Save the Application Form Details");
            }
            return Optional.of(applicationFormService.entity2DTO(applicationForms.get(0)));
        }

        /********************************************************************************************
         * Issued Document Services
         *******************************************************************************************/
        @Override
        public Optional<List<DocumentDto>> retrieveDocumentByHolder(String holderId) {
            if(holderId == null) return Optional.empty();
//        List<Document> documentList = documentService.getRepository().findByDocumentHolder_Id(holderId);
            // Temporary Fix
            List<Document> documentList = documentService.getRepository().findByDocumentHolder_Id(holderId);

            return (!documentList.isEmpty())?
                    Optional.of((List<DocumentDto>)documentService.entities2DTOs(documentList)):Optional.empty();
        }

    @Override
    public Optional<List<DocumentSearchResultDto>> retrieveDocumentByHolderId(String holderId) {
        if(!Optional.ofNullable(holderId).isPresent()) return Optional.empty();

        // Temporary Fix
        List<Document> documentList = documentService.getRepository().findByDocumentHolder_Id(holderId);

        if(documentList.isEmpty()) return Optional.empty();

        List<DocumentSearchResultDto> searchResultDtos = new ArrayList<>();

        documentList.forEach(document ->
            searchResultDtos.add(DocumentSearchResultDto.builder()
                    .documentDto(documentService.entity2DTO(document))
                    .firstName(document.getDocumentHolder().getAppUser().getAppUserDetail().getFirstName())
                    .lastName(document.getDocumentHolder().getAppUser().getAppUserDetail().getLastName())
                    .phone(document.getDocumentHolder().getAppUser().getAppUserDetail().getPhoneNumber())
                    .email(document.getDocumentHolder().getAppUser().getEmail())
                    .build())
        );

        return (!searchResultDtos.isEmpty())? Optional.of(searchResultDtos) : Optional.empty();
    }

    @Override
    public Optional<List<DocumentSearchResultDto>> retrieveAllIssuedDocument() {

        List<DocumentSearchResultDto> searchResultDtos = new ArrayList<>();
        List<Document> documentList = documentService.getRepository().findAll();

        documentList.forEach(document ->
                searchResultDtos.add(DocumentSearchResultDto.builder()
                        .documentDto(documentService.entity2DTO(document))
                        .firstName(document.getDocumentHolder().getAppUser().getAppUserDetail().getFirstName())
                        .lastName(document.getDocumentHolder().getAppUser().getAppUserDetail().getLastName())
                        .phone(document.getDocumentHolder().getAppUser().getAppUserDetail().getPhoneNumber())
                        .email(document.getDocumentHolder().getAppUser().getEmail())
                        .build())
        );

        return (!searchResultDtos.isEmpty())? Optional.of(searchResultDtos) : Optional.empty();
    }

    @Override
        public Optional<DocumentDto> createDocument(Optional<ApplicationFormDto> applicationFormDto,
                                                    CurrentAppUserDto currentAppUserDto) throws InvalidDocumentDetailsException {
            if(!applicationFormDto.isPresent()) throw new InvalidDocumentDetailsException("No Application Form Content");

            // 1. Retrieve the Document Cycle
            PolicyType policyType = policyTypeService.findByID(applicationFormDto.get().getPolicyTypeId());
            // 2. Retrieve the Application Form
            ApplicationForm applicationForm = applicationFormService.dto2Entity(applicationFormDto.get());


            // 3. Build the document
            Document document = Document.builder()
                    .id(applicationForm.getId())
                    .applicationForm(applicationForm)
                    .amount(applicationFormDto.get().getAmount())
                    .documentHolder(applicationForm.getDocumentHolder())
                    .documentNumber(policyOperationService.generateCertificateNumber(
                            applicationFormDto.get().getDocumentTypeName().substring(0,4))) // Call the policy number generator
                    .documentReference(applicationFormDto.get().getReferenceCode())
                    .documentTitle(applicationFormDto.get().getDocumentTypeName())
                    .issuedDate(ZonedDateTime.now())
                    .expiryDate(ZonedDateTime.now().plusDays(policyType.getDocumentCycle().getDuration())) // implement strategy here
                    .policyType(policyType)
                    .build();

            // 4. Save the document
            try {
                document = documentService.saveNew(document, currentAppUserDto);
            } catch (Exception e) {
                LOGGER.error("*** Saving the new document failed: {}", e.getLocalizedMessage());
                throw new InvalidDocumentDetailsException("Could not issue the new document");
            }
            return (document != null)?Optional.of(documentService.entity2DTO(document)):Optional.empty();
        }

        @Override
        public Optional<DocumentDto> retrieveDocumentByAppFormId(String transactionId) {
            if(transactionId == null) return Optional.empty();
            Document document = documentService.getRepository().findByApplicationForm_Id(transactionId);

            return (document != null)?
                    Optional.of(documentService.entity2DTO(document)):Optional.empty();
        }

        @Override
        public Optional<DocumentSearchResultDto> retrieveDocumentByDocumentNumber(String searchEntry) {
            if(searchEntry == null) return Optional.empty();
            Document document = documentService.getRepository().findByDocumentNumber(searchEntry);

            if(document == null) return Optional.empty();

            DocumentHolder documentHolder = document.getDocumentHolder();
            return (document != null)?
                    Optional.of(DocumentSearchResultDto.builder()
                            .documentDto(documentService.entity2DTO(document))
                            .firstName(documentHolder.getAppUser().getAppUserDetail().getFirstName())
                            .lastName(documentHolder.getAppUser().getAppUserDetail().getLastName())
                            .email(documentHolder.getAppUser().getEmail())
                            .phone(documentHolder.getAppUser().getAppUserDetail().getPhoneNumber())
                            .build()):Optional.empty();
        }

    @Override
    public Optional<DocumentDto> sendDocumentAsAttachment(Optional<ApplicationFormDto> applicationFormDto) {

       if(!applicationFormDto.isPresent()) return Optional.empty();

       // Fetch the DocumentType
       PolicyType foundPolicyType = policyTypeService.findByID(applicationFormDto.get().getPolicyTypeId());

       // Fetch the Customer User needed for the applicant details
       Optional<CustomUserDto> foundCustomUserDto = userOperationService.retrieveOneAppUser(CustomUserDto.builder()
                    .id(applicationFormDto.get().getDocumentHolderId())
                    .build());

        LOGGER.info("Validating content of the document type and user details ...");
        if(foundPolicyType == null || !foundCustomUserDto.isPresent()) return Optional.empty();
        LOGGER.info("Valid content of the document type and user details found ...");

        // Check if the document type qualifies to be sent as attachment
        if(!foundPolicyType.getDocumentCategory().getName().contains(AppConstant.DocumentType.TENDER_RFP))
            return Optional.empty();


        String applicantName = foundCustomUserDto.get().getAppUserDetail().getFirstName();

        List<String> recipientList = new ArrayList<>();
        recipientList.add(foundCustomUserDto.get().getAppUser().getEmail());

        final Map<String, String> optionalData = new HashMap<>();
        optionalData.put("firstName", applicantName);
        optionalData.put("documentName", foundPolicyType.getName());
        optionalData.put("attachedFile", tenderFileName);
        optionalData.put("attachedFileName", applicantName + "_Tender.pdf");


        GenericMailDto genericMailDto = GenericMailDto.builder()
                .countryId(AppConstant.CountryConstant.NIGERIA)
                .notificationTemplateType(AppConstant.NotificationTemplateType.TENDER_DOCUMENT)
                .emailBody(applicantName)
                .emailRecipients(recipientList)
                .emailSubject(foundPolicyType.getDocumentCategory().getName() + " - " + foundPolicyType.getName())
                .extraObject(optionalData)
                .messageId(UUID.randomUUID().toString())
                .build();

        LOGGER.info("**** SENDING DOCUMENT AS EMAIL ATTACHMENT ****");
        try {
            notificationService.sendMail(genericMailDto);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        LOGGER.info("**** DOCUMENT SUCCESSFULLY SENT AS EMAIL ATTACHMENT ****");

        return Optional.empty();
    }

    /*****************************************************************************************************************/
        /******************************************   SUPPORTING METHODS *************************************************/
        /*****************************************************************************************************************/

        private List<CustomApplicationDto> extractApplicationWithPayment(
                List<CustomApplicationDto> convertedCustomApplicationDtoList, String status) {

            List<CustomApplicationDto> customApplicationDtoList = new ArrayList<>();

            convertedCustomApplicationDtoList.forEach(customApplicationDto -> {
                if(AppConstant.PaymentStatus.PAID.equals(status)) {
                    if (customApplicationDto.isPaymentStatus()) customApplicationDtoList.add(customApplicationDto);
                }
                else if(AppConstant.PaymentStatus.NOT_PAID.equals(status)) {
                    if (!customApplicationDto.isPaymentStatus()) customApplicationDtoList.add(customApplicationDto);
                }

            });

            return customApplicationDtoList;
        }

        private String getAgentRegStatus(String statusId) {
            if(statusId == null) return "";

            Optional<AgentRegStatus> agentRegStatus = agentRegStatusService.getRepository()
                    .findAgentRegStatusByStatusCodeEquals(Integer.parseInt(statusId));

            return agentRegStatus.isPresent()? agentRegStatus.get().getId():"";
        }

        private List<CustomAttachmentDto> convertToCustomAttachmentDto(List<Attachment> attachmentList) {

            // Create the CustomAttachmentDto List
            List<CustomAttachmentDto> customAttachmentDtos = new ArrayList<>();

            for(Attachment attachment:attachmentList) {

                //Build custom dto
                CustomAttachmentDto cad = convertToCustomAttachmentDto(attachment);
                // Add the CustomUserDto to the List
                customAttachmentDtos.add(cad);
            }

            return customAttachmentDtos;
        }

        private CustomAttachmentDto convertToCustomAttachmentDto (Attachment attachment) {
            // Fetch the attachment type and Check for referenced entity nullability
            PolicyType policyType = (attachment.getPolicyType() == null)?
                    PolicyType.builder()
                            .documentCycle(DocumentCycle.builder().build())
                            .build()
                    :attachment.getPolicyType();

            SystemAttachment systemAttachment = (attachment.getSystemAttachment() == null)?
                    SystemAttachment.builder().build()
                    :attachment.getSystemAttachment();

            // Update the attachment to avoid NullPointer
            attachment.setPolicyType(policyType);
            attachment.setSystemAttachment(systemAttachment);

            return CustomAttachmentDto.builder()
                    .attachmentDto(attachmentService.entity2DTO(attachment))
                    .policyTypeDto((policyType == null)? null
                            :policyTypeService.entity2DTO(policyType))
                    .systemAttachmentDto((systemAttachment == null)? null
                            :systemAttachmentService.entity2DTO(systemAttachment))
                    .build();
        }

        private List<CustomApplicationDto> convertToCustomApplicationDto(List<ApplicationForm> applicationFormList) {

            // Create the CustomApplicationDto List
            List<CustomApplicationDto> customApplicationDtoList = new ArrayList<>();

            for(ApplicationForm applicationForm : applicationFormList) {

                //Build custom dto
                CustomApplicationDto cad = convertToCustomApplicationDto(applicationForm);
                // Add the CustomApplicationFormDto to the List
                customApplicationDtoList.add(cad);
            }

            return customApplicationDtoList;
        }

        private List<CustomApplicationDto> convertToCustomApplicationDto(List<ApplicationForm> applicationFormList,
                                                                         boolean requiresPaymentStatus) {

            // Create the CustomApplicationDto List
            List<CustomApplicationDto> customApplicationDtoList = new ArrayList<>();

            for(ApplicationForm applicationForm : applicationFormList) {

                //Build custom dto
                CustomApplicationDto cad = convertToCustomApplicationDto(applicationForm);
                if(requiresPaymentStatus) {

//                    Optional<PaymentInvoiceDto> paymentInvoiceDto =
//                            paymentOperationService.findPaymentInvoiceByApplicatinFormId(cad.getApplicationFormDto().getId());

                    cad.setApplicationAmount(cad.getApplicationFormDto().getAmount());
                    Optional<PaymentTransactionDto> paymentDto =
                            paymentOperationService.findPaymentByApplicationFormId(cad.getApplicationFormDto().getId());

                    if(paymentDto.isPresent()) {
//                        LOGGER.info("Invoice ID: {}, \nSetting Payment Status {}",paymentInvoiceDto.get().getId(),
//                                paymentInvoiceDto.get().getPaymentStatusId());
                        cad.setPaymentStatus(paymentDto.get().getPaymentInvoiceDto().getPaymentStatusId()
                                .equals(AppConstant.PaymentStatus.PAID));

                        cad.setAmountPaid(cad.getApplicationFormDto().getAmount());
                        cad.setPaymentDate(paymentDto.get().getPaymentDto().getPaymentDate());
                    }
                }
                // Add the CustomApplicationFormDto to the List
                customApplicationDtoList.add(cad);
            }

            return customApplicationDtoList;
        }

//
//    private List<CustomDocumentCategory> convertToTenderApplicationDto(List<ApplicationForm> applicationFormList,
//                                                                     boolean requiresPaymentStatus) {
//
//        // Create the TenderApplicationDto List
//        List<CustomDocumentCategory> customDocumentCategoryList = new ArrayList<>();
//
//        for(ApplicationForm applicationForm : applicationFormList) {
//
//            //Build custom dto
//            CustomDocumentCategory cad = convertToTenderApplicationDto(applicationForm);
//            if(requiresPaymentStatus) {
//
////                    Optional<PaymentInvoiceDto> paymentInvoiceDto =
////                            paymentOperationService.findPaymentInvoiceByApplicatinFormId(cad.getApplicationFormDto().getId());
//
//                cad.setApplicationAmount(cad.getApplicationFormDto().getAmount());
//                Optional<PaymentTransactionDto> paymentDto =
//                        paymentOperationService.findPaymentByApplicationFormId(cad.getApplicationFormDto().getId());
//
//                if(paymentDto.isPresent()) {
////                        LOGGER.info("Invoice ID: {}, \nSetting Payment Status {}",paymentInvoiceDto.get().getId(),
////                                paymentInvoiceDto.get().getPaymentStatusId());
//                    cad.setPaymentStatus(paymentDto.get().getPaymentInvoiceDto().getPaymentStatusId()
//                            .equals(AppConstant.PaymentStatus.PAID));
//
//                    cad.setAmountPaid(cad.getApplicationFormDto().getAmount());
//                    cad.setPaymentDate(paymentDto.get().getPaymentDto().getPaymentDate());
//                }
//            }
//            // Add the CustomApplicationFormDto to the List
//            customApplicationDtoList.add(cad);
//        }
//
//        return customApplicationDtoList;
//    }



        private CustomApplicationDto convertToCustomApplicationDto (ApplicationForm applicationForm) {
            // Fetch the Document Holder/Applicant details and Check for referenced entity nullability
            DocumentHolder documentHolder = (applicationForm.getDocumentHolder() == null)?
                    DocumentHolder.builder()
                            .appUser(AppUser.builder().build())
                            .build()
                    :applicationForm.getDocumentHolder();

            // Update the attachment to avoid NullPointer
            applicationForm.setDocumentHolder(documentHolder);
            // Get the Associated User and UserDetails Object
            AppUser appUser = documentHolder.getAppUser();
            AppUserDetail appUserDetail = appUser.getAppUserDetail() != null?appUser.getAppUserDetail():
                    AppUserDetail.builder().build();
            Address address = appUser.getAddress() != null?appUser.getAddress(): Address.builder().build();

            // Get Associated Company
            Optional<ApplicationFormSelectedAgent> selectedAgent = selectedAgentService.getRepository()
                    .findByApplicationForm(applicationForm);

            // Get the Application Status
            AgentRegStatus agentRegStatus = agentRegStatusService.findByID(applicationForm.getApplicationStatusId());

            return CustomApplicationDto.builder()
                    .applicationFormDto(applicationFormService.entity2DTO(applicationForm))
                    .documentHolderDto((documentHolder == null)? null
                            :documentHolderService.entity2DTO(documentHolder))
                    .firstName(appUserDetail.getFirstName())
                    .lastName(appUserDetail.getLastName())
                    .email(appUser.getEmail())
                    .phoneNumber(appUserDetail.getPhoneNumber())
                    .address(address.getAddressLine1())
                    .companyName(selectedAgent.isPresent()?selectedAgent.get().getPreAgentReg().getProfileName():"")
                    .logo(selectedAgent.isPresent()?selectedAgent.get().getPreAgentReg().getCompanyLogo():"")
                    .applicationStatus(agentRegStatus.getName())
                    .applicationDate(applicationForm.getCreatedDate())
                    .build();
        }

        private FormData saveFormData(FormData entity, CurrentAppUserDto currentAppUserDto) {
            try {
                return formDataService.saveNew(entity, currentAppUserDto);
            } catch (Exception e) {
                LOGGER.error("Problem encountered while processing application form data {}", e.getMessage());
            }
            return null;
        }

        private boolean isNull(Object object) {
            return (object == null);
        }




    @Override
    public Optional<List<PolicyTypeDto>> searchForPolicyType(String searchValue) {
        List<PolicyType> policyTypeList = policyTypeService.getRepository().searchForEntityList(searchValue);

        return (policyTypeList.isEmpty())?Optional.empty():
                Optional.of((List<PolicyTypeDto>) policyTypeService.entities2DTOs(policyTypeList));
    }


    }
