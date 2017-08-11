package com.cwg.egaming.service.custom.impl;


import com.cwg.egaming.domain.Attachment;
import com.cwg.egaming.domain.PolicyType;
import com.cwg.egaming.domain.SystemAttachment;
import com.cwg.egaming.domain.UploadedDocument;
import com.cwg.egaming.domain.dto.AttachmentDto;
import com.cwg.egaming.domain.dto.PolicyTypeDto;
import com.cwg.egaming.domain.dto.SystemAttachmentDto;
import com.cwg.egaming.domain.dto.UploadedDocumentDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.custom.DocumentOperationService;
import com.cwg.egaming.service.dto.CustomAttachmentDto;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;
import com.cwg.egaming.service.exception.UserNotFoundException;
import com.cwg.egaming.service.gen.*;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


/**
 *  @author: Fatimah Alayaki
 *  @email: medayola@gmail.com, fatimah.alayaki@cwg-plc.com
 * @Created: 5/25/17
 */


@Service
public class DocumentOperationServiceImpl implements DocumentOperationService {

    private static Logger LOGGER = LoggerFactory.getLogger(DocumentOperationServiceImpl.class);

    @Autowired
    SystemAttachmentService systemAttachmentService;
    @Autowired
    AttachmentService attachmentService;
    @Autowired
    PolicyTypeService policyTypeService;
    @Autowired
    UploadedDocumentService uploadedDocumentService;
    @Autowired
    AgentTypeService agentTypeService;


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
        List<Attachment> attachmentList = attachmentService.getRepository().findByAttachmentType(attachmentTypeId);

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

        /*LOGGER.info("Fetch the policyType dto {}\n {}\n {}", policyTypeDto.getId(),
                attachmentDto1.getId(),
                systemAttachmentDto.getId());*/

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
//            FileOutputStream fileOutputStream = new FileOutputStream(filePath + File.separator + fileName);
//
//            fileOutputStream.write(binaryFile);
//            fileOutputStream.flush();
//            fileOutputStream.close();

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



    /*****************************************************************************************************************/
    /******************************************   SUPPORTING METHODS *************************************************/
    /*****************************************************************************************************************/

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
                PolicyType.builder().build()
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

    private boolean isNull(Object object) {
        return (object == null);
    }

}
