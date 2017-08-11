package com.cwg.egaming.service.custom;

import com.cwg.egaming.domain.UploadedDocument;
import com.cwg.egaming.domain.dto.AttachmentDto;
import com.cwg.egaming.domain.dto.SystemAttachmentDto;
import com.cwg.egaming.domain.dto.UploadedDocumentDto;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.dto.CustomAttachmentDto;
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

}
