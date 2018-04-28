package com.cwg.egaming.service.custom.impl;

import com.cwg.egaming.domain.*;
import com.cwg.egaming.domain.dto.*;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.custom.*;
import com.cwg.egaming.service.dto.*;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;
import com.cwg.egaming.service.exception.ModelNotFoundException;
import com.cwg.egaming.service.gen.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Created by Abiodun.Ayeola on 5/26/2017.
 */

@Service
@Transactional
public class AgentOperationServiceImpl implements AgentOperationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AgentOperationServiceImpl.class);

    @Autowired private AgentRegStatusService agentRegStatusService;
    @Autowired private PreAgentRegService preAgentRegService;
    @Autowired private DocumentOperationService documentOperationService;
    @Autowired private AgentTypeService agentTypeService;
    @Autowired private BankService bankService;
    @Autowired private CompanyTypeService companyTypeService;
    @Autowired private ApplicationFormSelectedAgentService selectedAgentService;
    @Autowired private ReviewerOperationService reviewerOperationService;
    @Autowired private UtilOperationService utilOperationService;
    @Autowired private UserOperationService userOperationService;


    @Value("${fa.icon}")
    private String fontAwesomeIcon;

    @Value("${agent.selector}")
    private String AGENT_SELECTOR;

    @Override
    public Optional<PreAgentRegDto> retrieveOneAgentRegistration(String agentId) {
        PreAgentReg preAgentReg = preAgentRegService.findByID(agentId);

        if(preAgentReg == null)
            return Optional.empty();

        // Convert the entity to Dto and return as Optional
        return Optional.of(preAgentRegService.entity2DTO(preAgentReg));
    }

    @Override
    public Optional<List<PreAgentRegDto>> retrieveAllAgentRegistration() {
        List<PreAgentReg> preAgentRegList = preAgentRegService.findAll();

        if(preAgentRegList == null || preAgentRegList.isEmpty())
            return Optional.empty();

        List<PreAgentRegDto> preAgentRegDtos = (List<PreAgentRegDto>) preAgentRegService.entities2DTOs(preAgentRegList);

        // Return as Optional List
        return Optional.of(preAgentRegDtos);
    }

    @Override
    public Optional<List<CustomAgentDto>> retrieveAllCustomAgentRegistration() {
        List<CustomAgentDto> customAgentDtos = new ArrayList<>();

        List<PreAgentReg> preAgentRegList = preAgentRegService.findAll();
        LOGGER.info("Total Retrieved agents  {}", preAgentRegList.size());

        if(preAgentRegList == null || preAgentRegList.isEmpty())
            return Optional.empty();

        for (PreAgentReg preAgentReg: preAgentRegList){
            CompanyType companyType = preAgentReg.getCompanyType();
            //LOGGER.info("{}", companyType);
            AgentType agentType = (!companyType.getCreatedBy().equalsIgnoreCase(AGENT_SELECTOR))?
                    companyType.getAgentType()
                    :agentTypeService.findByID(AppConstant.StakeholderType.STAKEHOLDER_ID[2]);

            // Build Custom Agent Dto and add to list
            customAgentDtos.add(CustomAgentDto.builder()
                    .preAgentRegDto(preAgentRegService.entity2DTO(preAgentReg))
                    .companyTypeDto(companyTypeService.entity2DTO(companyType))
                    .agentTypeDto(agentTypeService.entity2DTO(agentType))
                    .build());

        }
       return (!customAgentDtos.isEmpty()) ? Optional.of(customAgentDtos):Optional.empty();
    }

    @Override
    public Optional<List<PreAgentRegDto>> retrieveAllAgentRegistrationByStatus(int statusId) {

        Optional<AgentRegStatus> agentRegStatus = agentRegStatusService
                .getRepository()
                .findAgentRegStatusByStatusCodeEquals(statusId);

        LOGGER.info("*** Evaluating Agent with Status ***");
        if(!agentRegStatus.isPresent())
            return Optional.empty();
        LOGGER.info("*** Evaluated Agent with Status {} ***", agentRegStatus.get().getName());

        Optional<List<PreAgentReg>> preAgentRegList = preAgentRegService
                .getRepository()
                .findPreAgentRegByAgentRegStatus(agentRegStatus.get());

        if(!preAgentRegList.isPresent())
            return Optional.empty();

        List<PreAgentRegDto> preAgentRegDtos =
                (List<PreAgentRegDto>) preAgentRegService.entities2DTOs(preAgentRegList.get());

        return Optional.of(preAgentRegDtos);
    }

    @Override
    public Optional<PreAgentRegDto> updateAgentRegistrationStatus(PreAgentRegDto preAgentRegDto, int regStatus,
                                                                  CurrentAppUserDto currentAppUserDto) throws Exception {
        if(preAgentRegDto == null)
            return Optional.empty();


        // Build the Agent Registration Dto Details to the entity
        PreAgentReg preAgentReg = preAgentRegService.dto2Entity(preAgentRegDto);
        // Retrieve the Bank and Agent Status Type
        Bank bank = bankService.findByID(preAgentRegDto.getBankId());

        Optional<AgentRegStatusDto> agentRegStatusDto = getAgentRegistrationStatus(regStatus);

        AgentRegStatus agentRegStatus = (agentRegStatusDto.isPresent())?
                agentRegStatusService.dto2Entity(agentRegStatusDto.get())
                :null;

        preAgentReg.setProfileName(preAgentRegDto.getProfileName());
        preAgentReg.setContactPerson(preAgentRegDto.getContactPerson());
        preAgentReg.setCompanyType(companyTypeService.findByID(preAgentRegDto.getCompanyTypeId()));
        preAgentReg.setEstablishmentYear(preAgentRegDto.getEstablishmentYear());
        preAgentReg.setNoOfBranches(preAgentRegDto.getNoOfBranches());
        preAgentReg.setTotalStaffAtHeadOffice(preAgentRegDto.getTotalStaffAtHeadOffice());
        preAgentReg.setStaffStrength(preAgentRegDto.getStaffStrength());
        preAgentReg.setBoardMembers(preAgentRegDto.getBoardMembers());
        preAgentReg.setRcNo(preAgentRegDto.getRcNo());
        preAgentReg.setRegisteredCapital(preAgentRegDto.getRegisteredCapital());
        preAgentReg.setWebsite(preAgentRegDto.getWebsite());
        preAgentReg.setEmail(preAgentRegDto.getEmail());
        preAgentReg.setPhoneNumber(preAgentRegDto.getPhoneNumber());
        preAgentReg.setAddress(preAgentRegDto.getAddress());
        preAgentReg.setBank(bank);
       // preAgentReg.setPolicyType(policyTypeService.findByID(preAgentRegDto.getPolicyId()));
        preAgentReg.setAccntNumber(preAgentRegDto.getAccntNumber());
        preAgentReg.setAccountName(preAgentRegDto.getAccountName());
        preAgentReg.setBvn(preAgentRegDto.getBvn());
        preAgentReg.setAgentRegStatus(agentRegStatus);
        preAgentReg.setStatus(AppConstant.SEEN_ENTITY);

        try {
            LOGGER.info("*** About Updating Agent Status Details for {} ***",preAgentReg.getProfileName());
            PreAgentReg updatedPreAgentReg = preAgentRegService.saveUpdate(preAgentReg, currentAppUserDto);
            LOGGER.info("*** Finished Updating Agent Status Details ***");

            if(updatedPreAgentReg != null) {
                return Optional.of(preAgentRegService.entity2DTO(updatedPreAgentReg));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return Optional.empty();
    }

    @Override
    public Optional<AgentRegStatusDto> getAgentRegistrationStatus(int statusCode) {

        Optional<AgentRegStatus> agentRegStatusOptional = agentRegStatusService.getRepository()
                .findAgentRegStatusByStatusCodeEquals(statusCode);

        if(agentRegStatusOptional.isPresent())
            return Optional.of(agentRegStatusService.entity2DTO(agentRegStatusOptional.get()));

        return Optional.empty();
    }

    @Override
    public Optional<List<AgentRegStatusDto>> fetchAgentRegistrationByStatus(int statusCode) {
        List<AgentRegStatus> agentRegStatusList = agentRegStatusService
                .getRepository()
                .findAgentRegStatusByStatusCode(statusCode);

       return  (agentRegStatusList.isEmpty())?Optional.empty():
         Optional.of((List<AgentRegStatusDto>) agentRegStatusService.entities2DTOs(agentRegStatusList));
    }

    @Override
    public Optional<List<AgentRegStatusDto>> fetchAllAgentRegistration() {
        List<AgentRegStatus> agentRegStatusList = agentRegStatusService
                .getRepository()
                .findAll();

        return  (agentRegStatusList.isEmpty())?Optional.empty():
         Optional.of((List<AgentRegStatusDto>) agentRegStatusService.entities2DTOs(agentRegStatusList));
    }

    @Override
    public Optional<CustomAgentDto> fetchAgentLinkedAppUser(String agentId) {

        LOGGER.info("Validating Agent Supplied ID {}", agentId);
        if(agentId == null) return Optional.empty();

        String foundAppUserId = "";
        PreAgentRegDto preAgentRegDto = PreAgentRegDto.builder().build();
        Optional<CustomUserDto> customUserDto = Optional.empty();

        // Fetch the agent with the ID
        List<ApplicationFormSelectedAgent> selectedAgents
                = selectedAgentService.getRepository().findByPreAgentReg_IdOrderByCreatedDateDesc(agentId);

        if(selectedAgents != null && !selectedAgents.isEmpty()) {
            Optional<CustomApplicationDto> applicationDto
                    = documentOperationService.getApplicationFormById(selectedAgents.get(0).getApplicationForm().getId());

            foundAppUserId = applicationDto.get().getDocumentHolderDto().getId();
            preAgentRegDto = preAgentRegService.entity2DTO(selectedAgents.get(0).getPreAgentReg());

            // Get the Linked user via Application Form
            LOGGER.info("Fetching the linked user via Application Form for {}", preAgentRegDto.getProfileName());

            // Fetch the attached user
            customUserDto = userOperationService.retrieveOneAppUser(
                    CustomUserDto.builder().id(foundAppUserId).build() );
        }else {
            // Get the linked user via User Details
            Optional<PreAgentRegDto> agentRegDto = retrieveOneAgentRegistration(agentId);

            preAgentRegDto = (agentRegDto.isPresent())?agentRegDto.get(): preAgentRegDto;

            // Get the linked user via User Details
            customUserDto = userOperationService.retrieveOneAppUserByUserDetails(
                    CustomUserDto.builder()
                            .appUserDetail(AppUserDetailDto.builder()
                                    .firstName(preAgentRegDto.getProfileName())
                                    .lastName(preAgentRegDto.getContactPerson())
                                    .phoneNumber(preAgentRegDto.getPhoneNumber())
                                    .build())
                            .build());
        }



        return (customUserDto.isPresent())?Optional.of(CustomAgentDto.builder()
                .preAgentRegDto(preAgentRegDto)
                .appUserDto(customUserDto.get().getAppUser())
                .build()) : Optional.empty();
    }

    @Override
    public Optional<List<PreAgentRegDto>> searchForAgentRegDto(String searchValue, int statusCode) {
        Optional<List<PreAgentReg>> agentRegs = preAgentRegService
                .getRepository()
                .searchForEntityList(searchValue, statusCode);

        if(!agentRegs.isPresent())
            return Optional.empty();

        return Optional.of((List<PreAgentRegDto>) preAgentRegService.entities2DTOs(agentRegs.get()));
    }

    @Override
    public Optional<List<PreAgentRegDto>> searchForAgentRegDtoByProfileName(String profileName) {
        Optional<List<PreAgentReg>> agentRegs = preAgentRegService
                .getRepository()
                .searchForEntityList(profileName);

        if(!agentRegs.isPresent())
            return Optional.empty();

        return Optional.of((List<PreAgentRegDto>) preAgentRegService.entities2DTOs(agentRegs.get()));
    }


    @Override
    public Optional<PreAgentRegDto> registerNewAgent(String filePath, PreAgentRegDto preAgentRegDto,
                                                List<CustomAttachmentDto> customAttachmentDtoList,
                                                CurrentAppUserDto currentAppUserDto) throws ModelAlreadyExistException {

        if(filePath == null || preAgentRegDto == null || customAttachmentDtoList == null)
            return null;

        Optional<AgentRegStatusDto> agentRegStatus =
                getAgentRegistrationStatus(AppConstant.RegistrationStatus.PENDING);

        AgentRegStatus regStatus = (agentRegStatus.isPresent())?
                agentRegStatusService.dto2Entity(agentRegStatus.get())
                :null;

        DateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String  establishmentYear = (sdf.format(preAgentRegDto.getSelectedDate())).substring(0,4);

        // Build the Agent Registration Dto Details to the entity
        PreAgentReg preAgentReg = PreAgentReg.builder()
                .profileName(preAgentRegDto.getProfileName())
                .contactPerson(preAgentRegDto.getContactPerson())
                .companyType(processCompanyType(preAgentRegDto))
                .establishmentYear(establishmentYear)
                .noOfBranches(preAgentRegDto.getNoOfBranches())
                .totalStaffAtHeadOffice(preAgentRegDto.getTotalStaffAtHeadOffice())
                .staffStrength(preAgentRegDto.getStaffStrength())
                .boardMembers(preAgentRegDto.getBoardMembers())
                .rcNo(preAgentRegDto.getRcNo())
                .registeredCapital(preAgentRegDto.getRegisteredCapital())
                .website(preAgentRegDto.getWebsite())
                .email(preAgentRegDto.getEmail())
                .phoneNumber(preAgentRegDto.getPhoneNumber())
                .address(preAgentRegDto.getAddress())
                .bank(bankService.findByID(preAgentRegDto.getBankId()))
           //     .policyType(processPolicyType(preAgentRegDto))
                .accntNumber(preAgentRegDto.getAccntNumber())
                .accountName(preAgentRegDto.getAccountName())
                .bvn(preAgentRegDto.getBvn())
                .agentRegStatus(regStatus)
                .companyLogo(preAgentRegDto.getCompanyLogo())
                .status(AppConstant.NEW_ENTITY)
                .build();

        try {
            LOGGER.info("*** About Saving Agent Details for {} ***",preAgentReg.getProfileName());
            PreAgentReg savedPreAgentReg = preAgentRegService.saveNew(preAgentReg, currentAppUserDto);
            LOGGER.info("*** Finished Saving Agent Details ***");

            if(savedPreAgentReg != null) {
                Optional<UploadedDocument> uploadedDocument = null;
                if( customAttachmentDtoList != null && !customAttachmentDtoList.isEmpty() ) {
                    uploadedDocument = documentOperationService
                            .saveUploadedDocument(savedPreAgentReg.getId(), filePath,
                                    customAttachmentDtoList, currentAppUserDto);
                }

                return Optional.of(preAgentRegService.entity2DTO(savedPreAgentReg));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return Optional.empty();
    }

    @Override
    public Optional<PreAgentRegDto> registerNewAgent(String filePath,
                                                     PreAgentRegDto preAgentRegDto,
                                                     List<FormGroup> formGroupList,
                                                     List<CustomAttachmentDto> customAttachmentDtoList,
                                                     PolicyTypeDto policyTypeDto,
                                                     CurrentAppUserDto currentAppUserDto) throws ModelAlreadyExistException {
        LOGGER.info(" *** Validating Agent Registration Parameters \nFilePath: {}\nAgent Details: {}" +
                "\nForm Details: {}\nDocument Type: {}",filePath, preAgentRegDto,
                Optional.ofNullable(formGroupList).get(), policyTypeDto);

        if(!Optional.ofNullable(preAgentRegDto).isPresent() || !Optional.ofNullable(formGroupList).isPresent()
                || formGroupList.isEmpty() || !Optional.ofNullable(policyTypeDto).isPresent()) return Optional.empty();

        Optional<AgentRegStatusDto> agentRegStatus =
                getAgentRegistrationStatus(AppConstant.RegistrationStatus.PENDING);

        AgentRegStatus regStatus = (agentRegStatus.isPresent())?
                agentRegStatusService.dto2Entity(agentRegStatus.get())
                :null;

        // Check if the Agent is registered by email/phone
        Optional<PreAgentReg> regOptional = preAgentRegService
                .getRepository()
                .findPreAgentRegByEmailOrPhoneNumber(preAgentRegDto.getPhoneNumber());

        PreAgentReg preAgentReg = null, savedPreAgentReg;

        if(!regOptional.isPresent()) {
            DateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String establishmentYear = (sdf.format(preAgentRegDto.getSelectedDate())).substring(0, 4);

            // Build the Agent Registration Dto Details to the entity
            preAgentReg = PreAgentReg.builder()
                    .profileName(preAgentRegDto.getProfileName())
                    .contactPerson(preAgentRegDto.getContactPerson())
                    .companyType(processCompanyType(preAgentRegDto, policyTypeDto))
                    .establishmentYear(establishmentYear)
                    .noOfBranches(preAgentRegDto.getNoOfBranches())
                    .totalStaffAtHeadOffice(preAgentRegDto.getTotalStaffAtHeadOffice())
                    .staffStrength(preAgentRegDto.getStaffStrength())
                    .boardMembers(preAgentRegDto.getBoardMembers())
                    .rcNo(preAgentRegDto.getRcNo())
                    .registeredCapital(preAgentRegDto.getRegisteredCapital())
                    .website(preAgentRegDto.getWebsite())
                    .email(preAgentRegDto.getEmail())
                    .phoneNumber(preAgentRegDto.getPhoneNumber())
                    .address(preAgentRegDto.getAddress())
                    .bank(bankService.findByID(preAgentRegDto.getBankId()))
                    //     .policyType(processPolicyType(preAgentRegDto))
                    .accntNumber(preAgentRegDto.getAccntNumber())
                    .accountName(preAgentRegDto.getAccountName())
                    .bvn(preAgentRegDto.getBvn())
                    .agentRegStatus(regStatus)
                    .companyLogo(preAgentRegDto.getCompanyLogo())
                    .status(AppConstant.NEW_ENTITY)
                    .build();
        }

        try {
            if(regOptional.isPresent()) {
                LOGGER.info("*** About Retrieving Agent Details for {} ***", regOptional.get().getProfileName());
                savedPreAgentReg = preAgentRegService.findByID(regOptional.get().getId());
            }else {
                LOGGER.info("*** About Saving the new Agent Details for {} ***", preAgentReg.getProfileName());
                savedPreAgentReg = preAgentRegService.saveNew(preAgentReg, currentAppUserDto);
                LOGGER.info("*** Finished Saving the new Agent Details ***");
            }
            if(Optional.ofNullable(savedPreAgentReg).isPresent()) {
                Optional<UploadedDocument> uploadedDocument = null;
                if( customAttachmentDtoList != null && !customAttachmentDtoList.isEmpty()
                        && Optional.ofNullable(filePath).isPresent()) {
                    uploadedDocument = documentOperationService
                            .saveUploadedDocument(savedPreAgentReg.getId(), filePath,
                                    customAttachmentDtoList, currentAppUserDto);
                }

                ApplicationFormDto applicationFormDto = ApplicationFormDto.builder()
                        .documentTypeName(policyTypeDto.getName())
                        .applicationStatusId(agentRegStatus.get().getId())
                        .referenceCode(UUID.randomUUID().toString().substring(0,8))
                        .amount(policyTypeDto.getApplicationFee())
                        .policyTypeId(policyTypeDto.getId())
                        .build();

                // Build the custom user object
                CustomUserDto customUserDto = CustomUserDto.builder()
                        .appUser(AppUserDto.builder().email(savedPreAgentReg.getPhoneNumber()).build())
                        .appUserDetail(AppUserDetailDto.builder()
                                .firstName(savedPreAgentReg.getProfileName())
                                .lastName(savedPreAgentReg.getContactPerson())
                                .phoneNumber(savedPreAgentReg.getPhoneNumber())
                                .build())
                        .build();

                //Save the associated application form
                Optional<ApplicationFormDto> applicationFormDto1
                        = documentOperationService.saveApplicationForm(Optional.of(applicationFormDto),
                        Optional.of(preAgentRegService.entity2DTO(savedPreAgentReg)),
                        Optional.of(customUserDto),
                        Optional.of(formGroupList),
                        currentAppUserDto);

                // Create User Account if not exist
                //if(!regOptional.isPresent()) createUserAccount(savedPreAgentReg, applicationFormDto1, currentAppUserDto);

                PreAgentRegDto preAgentRegDto1 = preAgentRegService.entity2DTO(savedPreAgentReg);
                preAgentRegDto1.setId(applicationFormDto1.get().getId());

                return (applicationFormDto1.isPresent())?Optional.of(preAgentRegDto1)
                        :Optional.of(preAgentRegService.entity2DTO(savedPreAgentReg));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return Optional.empty();
    }


    @Override
    public Optional<ApplicationFormDto> createNewApplication(String filePath,
                                                             PreAgentRegDto preAgentRegDto,
                                                             List<FormGroup> formGroupList,
                                                             List<CustomAttachmentDto> customAttachmentDtoList,
                                                             PolicyTypeDto policyTypeDto,
                                                             CurrentAppUserDto currentAppUserDto) throws ModelAlreadyExistException {

        LOGGER.info(" *** Validation of Application Form Entries/Agent Registration Parameters " +
                        "\nFilePath: {}\nAgent Details: {}" +
                        "\nForm Details: {}\nDocument Type: {}",filePath, preAgentRegDto,
                Optional.ofNullable(formGroupList).get(), policyTypeDto);

        if(!Optional.ofNullable(preAgentRegDto).isPresent()
                || !Optional.ofNullable(formGroupList).isPresent()
                || formGroupList.isEmpty()
                || !Optional.ofNullable(policyTypeDto).isPresent())
            throw new ModelAlreadyExistException("Empty Record","No Customer information to process");

        Optional<AgentRegStatusDto> agentRegStatus =
                getAgentRegistrationStatus(AppConstant.RegistrationStatus.PENDING);

        AgentRegStatus regStatus = (agentRegStatus.isPresent())? agentRegStatusService.dto2Entity(agentRegStatus.get())
                :null;

        // Check if the Agent is registered by email/phone
        Optional<PreAgentReg> registerOptional = preAgentRegService.getRepository()
                .findPreAgentRegByEmailOrPhoneNumber(preAgentRegDto.getPhoneNumber());

        PreAgentReg preAgentReg = null, savedPreAgentReg;

        // Check for the Agent non-existence and Build the Agent Registration Dto Details to the entity
        if(!registerOptional.isPresent())
            preAgentReg = buildNewPreAgentEntity(preAgentRegDto, regStatus, policyTypeDto);

        try {
            if(registerOptional.isPresent()) {
                LOGGER.info("*** About Retrieving Agent Details for {} ***", registerOptional.get().getProfileName());
                savedPreAgentReg = preAgentRegService.findByID(registerOptional.get().getId());
            }else {
                LOGGER.info("*** About Saving the new Agent Details for {} ***", preAgentReg.getProfileName());
                savedPreAgentReg = preAgentRegService.saveNew(preAgentReg, currentAppUserDto);
                LOGGER.info("*** Finished Saving the new Agent Details ***");
            }


            if(Optional.ofNullable(savedPreAgentReg).isPresent()) {

                String agentEmail  = savedPreAgentReg.getEmail();

                if( customAttachmentDtoList != null && !customAttachmentDtoList.isEmpty()
                        && Optional.ofNullable(filePath).isPresent())
                    documentOperationService.saveUploadedDocument(savedPreAgentReg.getId(), filePath,
                                    customAttachmentDtoList, currentAppUserDto);

                // Build the Application Form Details
                ApplicationFormDto applicationFormDto = ApplicationFormDto.builder()
                        .documentTypeName(policyTypeDto.getName())
                        .applicationStatusId(agentRegStatus.get().getId())
                        .referenceCode(utilOperationService.generateReferenceNumber(
                                UUID.randomUUID().toString()).toUpperCase()) // Get a Unique code gen
                        .amount(policyTypeDto.getApplicationFee())
                        .policyTypeId(policyTypeDto.getId())
                        .build();

                // Build the custom user object
                CustomUserDto customUserDto = CustomUserDto.builder()
                        .appUser(AppUserDto.builder().email((agentEmail != null && !agentEmail.isEmpty())? agentEmail
                                : savedPreAgentReg.getPhoneNumber()).build())
                        .appUserDetail(AppUserDetailDto.builder()
                                .firstName(savedPreAgentReg.getProfileName())
                                .lastName(savedPreAgentReg.getContactPerson())
                                .phoneNumber(savedPreAgentReg.getPhoneNumber())
                                .build())
                        .build();

                //Save the associated application form
                Optional<ApplicationFormDto> applicationFormDto1
                        = documentOperationService.saveApplicationForm(Optional.of(applicationFormDto),
                        Optional.of(preAgentRegService.entity2DTO(savedPreAgentReg)),
                        Optional.of(customUserDto),
                        Optional.of(formGroupList),
                        currentAppUserDto);

                return (applicationFormDto1.isPresent())? applicationFormDto1
                        :Optional.empty();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }



        return Optional.empty();
    }


    @Override
    public String[] getStakeholderType(String stakeholderId) {

        StringBuilder stakeholderInfo = new StringBuilder();

        switch (stakeholderId) {
            case AppConstant.StakeholderType.UNDERWRITER: {
                stakeholderInfo.append(AppConstant.StakeholderType.STAKEHOLDER_NAME[1])
                        .append(":")
                        .append(extractFA(fontAwesomeIcon, 1))
                        .append(":")
                        .append(AppConstant.StakeholderType.STAKEHOLDER_ID[1]);
            }
            break;
            case AppConstant.StakeholderType.BROKER:
                stakeholderInfo.append(AppConstant.StakeholderType.STAKEHOLDER_NAME[2])
                        .append(":")
                        .append(extractFA(fontAwesomeIcon, 2))
                        .append(":")
                        .append(AppConstant.StakeholderType.STAKEHOLDER_ID[2]);
                break;
            case AppConstant.StakeholderType.AGENT:
                stakeholderInfo.append(AppConstant.StakeholderType.STAKEHOLDER_NAME[3])
                        .append(":")
                        .append(extractFA(fontAwesomeIcon, 3))
                        .append(":")
                        .append(AppConstant.StakeholderType.STAKEHOLDER_ID[3]);
        }

        return stakeholderInfo.toString().split(":");
    }

    @Override
    public Optional<AgentTypeDto> getAgentType(String stakeholderId) {
        switch (stakeholderId) {
            case AppConstant.StakeholderType.UNDERWRITER:
                return Optional.of(agentTypeService.entity2DTO(
                            agentTypeService.findByID(AppConstant.StakeholderType.STAKEHOLDER_ID[1])
                        ));
            case AppConstant.StakeholderType.BROKER:
                return Optional.of(agentTypeService.entity2DTO(
                        agentTypeService.findByID(AppConstant.StakeholderType.STAKEHOLDER_ID[2])
                ));
            case AppConstant.StakeholderType.AGENT:
                return Optional.of(agentTypeService.entity2DTO(
                        agentTypeService.findByID(AppConstant.StakeholderType.STAKEHOLDER_ID[3])
                ));
        }

        return Optional.of(AgentTypeDto.builder().build());
    }

    private String extractFA(String faIcon, int index) {
        try {
            if (faIcon == null || faIcon.isEmpty()) return "";
            return faIcon.split(",")[index];
        }catch (Exception ex) {return "";}
    }

    @Override
    public List<String> convertStringToList(String strValue) {
        String[] listValue = strValue.split(",");
        return Arrays.asList(listValue);
    }

    @Override
    public String convertListToString(List<String> strList) {
        StringBuilder converted = new StringBuilder();
        String comma = "";
        int i = 0;

        for(String str : strList) {
            converted.append(comma).append(str);
            if(i == 0) {
                comma = ",";
                i = 1;
            }
        }
        return converted.toString();
    }

    @Override
    public List<BankDto> retrieveAllBank() {
        // Retrieve the Bank List
        List<Bank> bankList = bankService.findAll();

        if(bankList.isEmpty())
            return new ArrayList<>();
        LOGGER.info("retrieve all bank ");

        return (List<BankDto>) bankService.entities2DTOs(bankList);
    }


    @Override
    public List<CompanyTypeDto> retrieveAllCompanyType() {
        // Retrieve the CompanyType List
        List<CompanyType> companyTypeList = companyTypeService.findAll();

        if(companyTypeList.isEmpty())
            return new ArrayList<>();

        LOGGER.info(" fetching all company ");

        return (List<CompanyTypeDto>) companyTypeService.entities2DTOs(companyTypeList);

    }

    @Override
    public List<CompanyTypeDto> retrieveAllCompanyTypeByAgentTypeId(String agentTypeId) {
        // Retrieve the CompanyType List
        List<CompanyType> companyTypeList = companyTypeService.getRepository().findByAgentType_Id(agentTypeId);

        if(companyTypeList.isEmpty()) return new ArrayList<>();

        return (List<CompanyTypeDto>) companyTypeService.entities2DTOs(companyTypeList);
    }

    @Override
    public List<CompanyTypeDto> retrieveCompanyTypeByDocumentCategory(String categoryName) {
        if(!Optional.ofNullable(categoryName).isPresent()) return new ArrayList<>();

        LOGGER.info("*** Operator Type: {}", categoryName);
        String createdBy = "SYSTEM";

        // Retrieve the CompanyType List
        List<CompanyType> companyTypeList = (categoryName.contains(AppConstant.StakeholderType.STAKEHOLDER_NAME[1]))?
                companyTypeService.getRepository().findByCreatedByNotAndAgentType_IdNot(createdBy, AppConstant.StakeholderType.STAKEHOLDER_ID[3]):
                companyTypeService.getRepository().findByCreatedBy(createdBy);

        if(companyTypeList.isEmpty()) return new ArrayList<>();

        return (List<CompanyTypeDto>) companyTypeService.entities2DTOs(companyTypeList);
    }

    @Override
    public Optional<BankDto> retrieveOneBank(String bankId) {
        Bank bank = bankService.findByID(bankId);

        if(bank == null)return Optional.empty();

        return Optional.of(bankService.entity2DTO(bank));
    }

    @Override
    public Optional<CompanyTypeDto> retrieveOneCompanyType(String companyTypeId) {
        CompanyType companyType = companyTypeService.findByID(companyTypeId);

        if(companyType == null)return Optional.empty();

        return Optional.of(companyTypeService.entity2DTO(companyType));
    }

    @Override
    public Optional<AgentTypeDto> createAgentType(Optional<AgentTypeDto> agentTypeDto, CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException {
        if(!agentTypeDto.isPresent()) throw new ModelAlreadyExistException("", "Invalid Agent Type was selected!");

        AgentType agentType = AgentType.builder()
                .name(agentTypeDto.get().getName())
                .description(agentTypeDto.get().getDescription())
                .build();


        LOGGER.info("***** About Saving Agent Type Details ******");
        AgentType savedAgentType = null;
        try {
            savedAgentType = agentTypeService.saveNew(agentType, currentAppUserDto);
        } catch (Exception e) {
            LOGGER.error("Could not create Agent Type: {}",e.getMessage());
            throw new ModelAlreadyExistException("","Sorry We could create the Agent Type at this time!");
        }
        LOGGER.info("*** Finished Saving Agent Type ***");

        return (savedAgentType != null)?Optional.of(agentTypeService.entity2DTO(savedAgentType)):Optional.empty();
    }

    @Override
    public Optional<AgentTypeDto> modifyAgentype(Optional<AgentTypeDto> agentTypeDto, CurrentAppUserDto currentAppUserDto)
            throws ModelNotFoundException {
        if(!agentTypeDto.isPresent()) throw new ModelNotFoundException("", "Invalid Settlement Strategy was selected!");

        AgentType updatedAgentType = agentTypeService.dto2Entity(agentTypeDto.get());
        updatedAgentType.setName(agentTypeDto.get().getName());
        updatedAgentType.setDescription(agentTypeDto.get().getDescription());


        LOGGER.info("***** About Updating Settlement Strategy Details ******");
        AgentType at = null;
        try {
            at = agentTypeService.saveUpdate(updatedAgentType, currentAppUserDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
        LOGGER.info("*** Finished Updating Settlement StrategyDetails ***");

        return (at != null)?Optional.of(agentTypeService.entity2DTO(at)):Optional.empty();
    }

    @Override
    public Optional<AgentTypeDto> retrieveOneAgentType(String agentTypeId) {
        if(agentTypeId == null) return Optional.empty();

        LOGGER.info("*** Retrieving AgentType ***");
        AgentType foundAgentType = agentTypeService.findByID(agentTypeId);
        LOGGER.info("*** Finished Retrieving Strategy ***");

        return (foundAgentType == null)? Optional.empty():
                Optional.of(agentTypeService.entity2DTO(foundAgentType));
    }

    @Override
    public Optional<List<AgentTypeDto>> retrieveAllAgentType() {
        LOGGER.info("*** Retrieving Agent Type(s) ***");
        List<AgentType> agentTypeList = agentTypeService.findAll();
        LOGGER.info("*** Finished Retrieving Agent Type(s) {} ***", agentTypeList.size());

        if(agentTypeList.isEmpty()) return Optional.empty();

        return Optional.of((List<AgentTypeDto>)agentTypeService.entities2DTOs(agentTypeList));
    }

    @Override
    public Optional<List<AgentTypeDto>> retrieveAllRegularAgentType(String exclusionId) {
        LOGGER.info("*** Retrieving All Regular Agent Type(s) ***");
        List<AgentType> agentTypeList = agentTypeService.getRepository().findByAgentTypeWithoutId(exclusionId);
        LOGGER.info("*** Finished Retrieving All Regular Agent Type(s) {} ***", agentTypeList.size());

        if(agentTypeList.isEmpty()) return Optional.empty();

        return Optional.of((List<AgentTypeDto>)agentTypeService.entities2DTOs(agentTypeList));
    }

    @Override
    public Optional<AgentTypeDto> deleteAgentType(Optional<AgentTypeDto> agentTypeDto) throws ModelNotFoundException {
        if(!agentTypeDto.isPresent()) throw new ModelNotFoundException("","Invalid Agent Type!");

        AgentType agentType = agentTypeService.dto2Entity(agentTypeDto.get());

        LOGGER.info("**** About Deleting Chosen Agent Type ****");
        AgentType deletedAgentType = agentTypeService.delete(agentType);
        LOGGER.info("**** Completed Deleting the Chosen Agent Type ****");

        return (deletedAgentType == null)?Optional.of(agentTypeService.entity2DTO(agentType)):
                Optional.empty();
    }

    @Override
    public Optional<List<AgentTypeDto>> searchAgentType(String searchValue) {
        List<AgentType> agentTypeList = agentTypeService.getRepository().searchForEntityList(searchValue);

        return (agentTypeList.isEmpty()) ? Optional.empty() :
                Optional.of((List<AgentTypeDto>) agentTypeService.entities2DTOs(agentTypeList));
    }

    @Override
    public Optional<List<AgentTypeDto>>searchPreAgentType(String searchValue) {
        List<AgentType> agentTypeList = agentTypeService.getRepository().searchForEntityList(searchValue);

        return (agentTypeList.isEmpty()) ? Optional.empty() :
                Optional.of((List<AgentTypeDto>) agentTypeService.entities2DTOs(agentTypeList));

    }



    @Override
    public Optional<PreAgentRegDto> retrieveOneAgentByEmailOrPhone(String email) {
        if(!Optional.ofNullable(email).isPresent()) return Optional.empty();

        LOGGER.info("*** Retrieving Agent Details By Email ***");
        Optional<PreAgentReg> preAgentReg = preAgentRegService.getRepository().findPreAgentRegByEmailOrPhoneNumber(email);
        LOGGER.info("*** Finished Agent Details by Email ***");

        return (!preAgentReg.isPresent()? Optional.empty():
                Optional.of(preAgentRegService.entity2DTO(preAgentReg.get())));
    }

    @Override
    public Optional<PreAgentRegDto> retrieveOneSelectedAgentByApplicationFormId(String appFormId) {
        if(!Optional.ofNullable(appFormId).isPresent()) return Optional.empty();
        Optional<ApplicationFormSelectedAgent> selectedAgent = selectedAgentService
                .getRepository()
                .findByApplicationForm_Id(appFormId);

        return (selectedAgent.isPresent())?
                Optional.of(preAgentRegService.entity2DTO(selectedAgent.get().getPreAgentReg()))
                :Optional.empty();
    }

    /***********************************************************************/
    /************************** SUPPOTING METHODS *************************/

    private PreAgentReg buildNewPreAgentEntity(PreAgentRegDto preAgentRegDto,
                                               AgentRegStatus regStatus,
                                               PolicyTypeDto policyTypeDto) {

        DateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String establishmentYear = (sdf.format(preAgentRegDto.getSelectedDate())).substring(0, 4);

        return PreAgentReg.builder()
                .profileName(preAgentRegDto.getProfileName())
                .contactPerson(preAgentRegDto.getContactPerson())
                .companyType(processCompanyType(preAgentRegDto, policyTypeDto))
                .establishmentYear(establishmentYear)
                .noOfBranches(preAgentRegDto.getNoOfBranches())
                .totalStaffAtHeadOffice(preAgentRegDto.getTotalStaffAtHeadOffice())
                .staffStrength(preAgentRegDto.getStaffStrength())
                .boardMembers(preAgentRegDto.getBoardMembers())
                .rcNo(preAgentRegDto.getRcNo())
                .registeredCapital(preAgentRegDto.getRegisteredCapital())
                .website(preAgentRegDto.getWebsite())
                .email(preAgentRegDto.getEmail())
                .phoneNumber(preAgentRegDto.getPhoneNumber())
                .address(preAgentRegDto.getAddress())
                .bank(bankService.findByID(preAgentRegDto.getBankId()))
                .accntNumber(preAgentRegDto.getAccntNumber())
                .accountName(preAgentRegDto.getAccountName())
                .bvn(preAgentRegDto.getBvn())
                .agentRegStatus(regStatus)
                .companyLogo(preAgentRegDto.getCompanyLogo())
                .status(AppConstant.NEW_ENTITY)
                .build();
    }


    private void createUserAccount(PreAgentReg savedPreAgentReg,
                                   Optional<ApplicationFormDto> applicationFormDto1,
                                   CurrentAppUserDto currentAppUserDto) {
        try {
            reviewerOperationService.autoCreateAgent(preAgentRegService.entity2DTO(savedPreAgentReg),
                    AppConstant.RegistrationStatus.REVIEW,
                    "autoGenerated","",currentAppUserDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * @param agentRegDto********************************************************************/
    private CompanyType processCompanyType(PreAgentRegDto agentRegDto) {
        if(agentRegDto.getCompanyTypeId() == null || agentRegDto.getCompanyTypeId().isEmpty()) {
            createCompanyType(agentRegDto);
            return null;
        }
        return companyTypeService.findByID(agentRegDto.getCompanyTypeId());
    }

    private CompanyType processCompanyType(PreAgentRegDto agentRegDto, PolicyTypeDto policyTypeDto) {
        LOGGER.info("Category Name: {} == {}", policyTypeDto.getDocumentCategoryName(), agentRegDto.getCompanyTypeId());
        if(policyTypeDto.getDocumentCategoryName().contains(AppConstant.StakeholderType.STAKEHOLDER_NAME[1]))
            createCompanyType(agentRegDto);
        return companyTypeService.findByID(agentRegDto.getCompanyTypeId());
    }



    private void createCompanyType(PreAgentRegDto agentRegDto) {
        CompanyType ct = CompanyType.builder()
                .agentType(agentTypeService.findByID(AppConstant.StakeholderType.STAKEHOLDER_ID[1]))
                .name(agentRegDto.getProfileName())
                .description(agentRegDto.getProfileName())
                .build();
        try { companyTypeService.saveNew(ct, null); } catch (Exception e) {
            LOGGER.error("Error Creating New Operator Type {}",e.getLocalizedMessage());
        }
    }


}
