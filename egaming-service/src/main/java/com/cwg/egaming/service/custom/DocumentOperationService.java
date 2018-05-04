package com.cwg.egaming.service.custom;

import com.cwg.egaming.domain.DocumentHolder;
import com.cwg.egaming.domain.UploadedDocument;
import com.cwg.egaming.domain.dto.*;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.dto.*;
import com.cwg.egaming.service.exception.InvalidCartContentException;
import com.cwg.egaming.service.exception.InvalidDocumentDetailsException;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;
import com.cwg.egaming.service.exception.UserNotFoundException;

import java.io.File;
import java.util.List;
import java.util.Optional;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 5/25/17
 */
public interface DocumentOperationService {

    Optional<List<SystemAttachmentDto>> retrieveAllDocument();

    Optional<SystemAttachmentDto> retrieveDocumentById(String userTypeId);

    Optional<SystemAttachmentDto> retrieveOneDocumentByAgentType(String agentTypeId);

    Optional<List<SystemAttachmentDto>> searchForDocument(String searchValue);

    Optional<SystemAttachmentDto> createSystemDocument(SystemAttachmentDto systemAttachmentDto, CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<SystemAttachmentDto> modifyDocument(SystemAttachmentDto systemAttachmentDto, CurrentAppUserDto currentAppUserDto)
            throws UserNotFoundException;

    Optional<SystemAttachmentDto> deleteDocument(SystemAttachmentDto systemAttachmentDto)
            throws UserNotFoundException;

    Optional<List<CustomAttachmentDto>> retrieveAllAttachmentDocument();

    Optional<CustomAttachmentDto> retrieveAttachmentDocumentById(String attachmentId);

    Optional<List<CustomAttachmentDto>> retrieveAttachmentByTypeId(String attachmentTypeId);

    Optional<List<CustomAttachmentDto>> searchForAttachmentDocument(String searchValue);

    Optional<CustomAttachmentDto> createDocumentAttachment(CustomAttachmentDto attachmentDto, CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<CustomAttachmentDto> modifyAttachmentDocument(CustomAttachmentDto attachmentDto, CurrentAppUserDto currentAppUserDto)
            throws UserNotFoundException;

    Optional<CustomAttachmentDto> deleteAttachmentDocument(CustomAttachmentDto attachmentDto)
            throws UserNotFoundException;

    List<AttachmentDto> extractAttachmentDto(List<CustomAttachmentDto> customAttachmentDtos);

    Optional<UploadedDocument> saveUploadedDocument(String applicantId,
                                                    String filePath,
                                                    List<CustomAttachmentDto> customAttachmentDtoList,
                                                    CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<List<UploadedDocumentDto>> retrieveAttachedDocument(String applicantId);

    Optional<File> makeUserTempFile(String fileName, String filePath, byte[] contents);

    boolean validateAttachedDocument(List<CustomAttachmentDto> customAttachmentDtos);

    int validateAttachedDocument(List<CustomAttachmentDto> customAttachmentDtos, int totalRequiredDocument);


    /*****************************************************************************************************************/
    /******************************************   IMPLEMENTING DOCUMENTS CYCLE METHODS *************************************************/
    /*****************************************************************************************************************/
    Optional<List<DocumentCycleDto>> searchForDocumentCycle(String searchValue);

    Optional<DocumentCycleDto> createNewDocumentCycle(DocumentCycleDto documentCycleDto, CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<DocumentCycleDto> modifyDocumentCycleDto(DocumentCycleDto  appUserTypeDto , CurrentAppUserDto currentAppUserDto)
            throws UserNotFoundException;

    Optional<DocumentCycleDto> deleteDocumentCycle(DocumentCycleDto documentCycleDto)
            throws UserNotFoundException;

    Optional<List<DocumentCycleDto>> retrieveAllDocumentCycle();

    Optional<DocumentCycleDto> retrieveDocumentCycleById(String documentId);




    /*****************************************************************************************************************/
    /******************************************   IMPLEMENTING DOCUMENTS CATEGORY METHODS *************************************************/
    /*****************************************************************************************************************/
    Optional<List<DocumentCategoryDto>> searchForDocumentCategory(String searchValue);

    Optional<DocumentCategoryDto> createNewDocumentCategory(DocumentCategoryDto documentCategoryDto, CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<DocumentCategoryDto> modifyDocumentCategoryDto(DocumentCategoryDto  appUserTypeDto , CurrentAppUserDto currentAppUserDto)
            throws UserNotFoundException;

    Optional<DocumentCategoryDto> deleteDocumentategory(DocumentCategoryDto documentCategoryDto)
            throws UserNotFoundException;

    Optional<List<DocumentCategoryDto>> retrieveAllDocumentCategory();

    Optional<List<CustomDocumentCategory>> retrieveCustomDocumentCategory(String docCategoryType);

    Optional<List<CustomDocumentCategory>> retrieveCustomDocumentCategory();

    Optional<DocumentCategoryDto> retrieveDocumentCategoryById(String documentId);

    /*********************************************************************************************
     * Application Form Services
     ********************************************************************************************/
    Optional<List<ApplicationFormDto>> getAllApplicationForms();

    Optional<List<ApplicationFormDto>> getApplicationFormsByStatus(String statusId);

    Optional<List<CustomApplicationDto>> getAllCustomApplicationForms();
//    Optional<List<CustomDocumentCategory>> getAllTenderCustomApplicationForms();

    Optional<List<CustomApplicationDto>> getCustomApplicationFormsWithPaymentStatus(String status);

    Optional<List<CustomApplicationDto>> getCustomApplicationFormsByStatus(String statusId);

    Optional<List<CustomApplicationDto>> getCustomApplicationFormsByApplicantId(String applicantId);

    Optional<CustomApplicationDto> getCustomApplicationFormByReference(String refNumber);
    Optional<CustomApplicationDto> getCustomApplicationFormByDocName(String policyName);

    Optional<List<ApplicationFormDto>> getApplicationForms(String refCode, String status);

    Optional<ApplicationFormDto> getApplicationForm(String applicationId);

    Optional<CustomApplicationDto> getApplicationFormById(String applicationId);

    Optional<ApplicationFormDto> saveApplicationForm(Optional<CartDto> cartDto,
                                                     CurrentAppUserDto currentAppUserDto)
            throws InvalidCartContentException;

    Optional<ApplicationFormDto> saveApplicationForm(Optional<ApplicationFormDto> applicationFormDto,
                                                     Optional<List<FormGroup>> formGroups,
                                                     CurrentAppUserDto currentAppUserDto)
            throws InvalidCartContentException;

    Optional<ApplicationFormDto> saveApplicationForm(Optional<ApplicationFormDto> applicationFormDto,
                                                     Optional<PreAgentRegDto> preAgentRegDto,
                                                     Optional<List<FormGroup>> formGroups,
                                                     CurrentAppUserDto currentAppUserDto)
            throws InvalidCartContentException;


    Optional<ApplicationFormDto> saveApplicationForm(Optional<ApplicationFormDto> applicationFormDto,
                                                     Optional<PreAgentRegDto> preAgentRegDto,
                                                     Optional<CustomUserDto> customUserDto,
                                                     Optional<List<FormGroup>> formGroups,
                                                     CurrentAppUserDto currentAppUserDto)
            throws InvalidCartContentException;

    Optional<ApplicationFormDto> saveApplicationForm(Optional<ApplicationFormDto> applicationFormDto,
                                                     List<FormDataDto> formData,
                                                     CurrentAppUserDto currentAppUserDto)
            throws InvalidCartContentException;

    Optional<List<ApplicationFormDto>> saveApplicationForm(List<DemandNoticeDto> demandNoticeDtoList,
                                                     CurrentAppUserDto currentAppUserDto)
            throws InvalidCartContentException;



    Optional<DocumentHolder> createOrRetrieveDocumentHolder(Optional<CustomUserDto> customUserDto,
                                                            CurrentAppUserDto currentAppUserDto);

    Optional<ApplicationFormDto> updateApplicationForm(Optional<ApplicationFormDto> applicationFormDto,
                                                       Optional<List<FormGroup>> formGroups,
                                                       CurrentAppUserDto currentAppUserDto)
            throws InvalidCartContentException;




    Optional<ApplicationFormDto> saveApplicationForms(Optional<List<ApplicationFormDto>> applicationFormDto,
                                                      CurrentAppUserDto currentAppUserDto)
            throws InvalidCartContentException;

    /********************************************************************************************
     * Issued Document Services
     *******************************************************************************************/
    Optional<List<DocumentDto>> retrieveDocumentByHolder(String holderId);

    Optional<List<DocumentSearchResultDto>> retrieveDocumentByHolderId(String holderId);

    Optional<List<DocumentSearchResultDto>> retrieveAllIssuedDocument();

    Optional<DocumentDto> createDocument(Optional<ApplicationFormDto> applicationFormDto,
                                         CurrentAppUserDto currentAppUserDto) throws InvalidDocumentDetailsException;

    Optional<DocumentDto> retrieveDocumentByAppFormId(String transactionId);

    Optional<DocumentSearchResultDto> retrieveDocumentByDocumentNumber(String searchEntry);

    Optional<List<PolicyTypeDto>> searchForPolicyType(String searchValue);


    Optional<DocumentDto> sendDocumentAsAttachment(Optional<ApplicationFormDto> applicationFormDto);


}
