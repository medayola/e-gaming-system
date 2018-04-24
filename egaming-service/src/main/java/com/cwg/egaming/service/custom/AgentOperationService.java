package com.cwg.egaming.service.custom;

import com.cwg.egaming.domain.dto.*;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.dto.CustomAgentDto;
import com.cwg.egaming.service.dto.CustomAttachmentDto;
import com.cwg.egaming.service.dto.FormGroup;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;
import com.cwg.egaming.service.exception.ModelNotFoundException;

import java.util.List;
import java.util.Optional;

/**
 * Created by Abiodun.Ayeola on 5/26/2017.
 */
public interface AgentOperationService {

    Optional<PreAgentRegDto> retrieveOneAgentRegistration(String agentId);

    Optional<List<PreAgentRegDto>> retrieveAllAgentRegistration();

    Optional<List<CustomAgentDto>> retrieveAllCustomAgentRegistration();

    Optional<List<PreAgentRegDto>> retrieveAllAgentRegistrationByStatus(int statusCode);

    Optional<PreAgentRegDto> updateAgentRegistrationStatus(PreAgentRegDto preAgentRegDto, int regStaus,
                                                           CurrentAppUserDto currentAppUserDto) throws Exception;

    Optional<AgentRegStatusDto> getAgentRegistrationStatus(int statusCode);

    Optional<List<AgentRegStatusDto>> fetchAgentRegistrationByStatus(int statusCode);

    Optional<List<AgentRegStatusDto>> fetchAllAgentRegistration();

    Optional<CustomAgentDto> fetchAgentLinkedAppUser(String agentId);

    Optional<List<PreAgentRegDto>> searchForAgentRegDto(String agentId, int statusCode);

    Optional<List<PreAgentRegDto>> searchForAgentRegDtoByProfileName(String profileName);

    Optional<PreAgentRegDto> registerNewAgent(String filePath, PreAgentRegDto preAgentRegDto,
                                    List<CustomAttachmentDto> customAttachmentDtoList,
                                    CurrentAppUserDto currentAppUserDto) throws ModelAlreadyExistException;

    Optional<PreAgentRegDto> registerNewAgent(String filePath,
                                              PreAgentRegDto preAgentRegDto,
                                              List<FormGroup> formGroupList,
                                              List<CustomAttachmentDto> customAttachmentDtoList,
                                              PolicyTypeDto policyTypeDto,
                                              CurrentAppUserDto currentAppUserDto) throws ModelAlreadyExistException;

    Optional<ApplicationFormDto> createNewApplication(String filePath,
                                              PreAgentRegDto preAgentRegDto,
                                              List<FormGroup> formGroupList,
                                              List<CustomAttachmentDto> customAttachmentDtoList,
                                              PolicyTypeDto policyTypeDto,
                                              CurrentAppUserDto currentAppUserDto) throws ModelAlreadyExistException;





    String[] getStakeholderType(String stakeholderId);

    Optional<AgentTypeDto> getAgentType(String stakeholderId);

    List<String> convertStringToList(String strValue);

    String convertListToString(List<String> strList);

    /**
     *  Bank and CompanyType Operations
     */
    List<BankDto> retrieveAllBank();

    List<CompanyTypeDto> retrieveAllCompanyType();

    List<CompanyTypeDto> retrieveAllCompanyTypeByAgentTypeId(String agentTypeId);

    List<CompanyTypeDto> retrieveCompanyTypeByDocumentCategory(String categoryName);

    Optional<BankDto> retrieveOneBank(String bankId);

    Optional<CompanyTypeDto> retrieveOneCompanyType(String companyTypeId);

    /**
     *  Agent Type Operations
     */
    Optional<AgentTypeDto> createAgentType(Optional<AgentTypeDto> agentTypeDto, CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<AgentTypeDto> modifyAgentype(Optional<AgentTypeDto> agentTypeDto, CurrentAppUserDto currentAppUserDto)
            throws ModelNotFoundException;

    Optional<AgentTypeDto> retrieveOneAgentType(String agentTypeId);

    Optional<List<AgentTypeDto>> retrieveAllAgentType();

    Optional<List<AgentTypeDto>> retrieveAllRegularAgentType(String exclusionId);

    Optional<AgentTypeDto> deleteAgentType(Optional<AgentTypeDto> agentTypeDto)
            throws ModelNotFoundException;

    Optional<List<AgentTypeDto>>searchAgentType(String searchValue);

    Optional<List<AgentTypeDto>>searchPreAgentType(String searchValue);


    Optional<PreAgentRegDto> retrieveOneAgentByEmailOrPhone(String email);

    Optional<PreAgentRegDto> retrieveOneSelectedAgentByApplicationFormId(String appFormId);
}
