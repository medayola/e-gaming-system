package com.cwg.egaming.service.custom.impl;

import com.cwg.egaming.domain.FormElementDefinition;
import com.cwg.egaming.domain.PolicyType;
import com.cwg.egaming.domain.dto.PolicyTypeDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.custom.PolicyOperationService;
import com.cwg.egaming.service.custom.UtilOperationService;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;
import com.cwg.egaming.service.exception.UserNotFoundException;
import com.cwg.egaming.service.gen.DocumentCategoryService;
import com.cwg.egaming.service.gen.DocumentCycleService;
import com.cwg.egaming.service.gen.FormElementDefinitionService;
import com.cwg.egaming.service.gen.PolicyTypeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 5/26/17
 */
@Service
public class PolicyOperationServiceImpl implements PolicyOperationService {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(PolicyOperationServiceImpl.class);

    @Autowired private PolicyTypeService policyTypeService;
    @Autowired private FormElementDefinitionService formElementDefinitionService;
    @Autowired private DocumentCycleService documentCycleService;
    @Autowired private DocumentCategoryService documentCategoryService;
    @Autowired private UtilOperationService utilOperationService;

    @Override
    public Optional<List<PolicyTypeDto>> retrieveAllPolicyType() {
        List<PolicyType> policyTypeList = policyTypeService.findAll();

        if(policyTypeList.isEmpty())
            return Optional.empty();

        // CONVERT ENTITIES To DTO
        List<PolicyTypeDto> policyTypeDtos =
                (List<PolicyTypeDto>) policyTypeService.entities2DTOs(policyTypeList);

        return Optional.of(policyTypeDtos);
    }

    @Override
    public Optional<List<PolicyTypeDto>> retrieveAllPolicyTypeByVisibility(boolean visibility) {

        List<PolicyType> policyTypeList = policyTypeService.getRepository().findByPublicVisibility(visibility);

        return (!policyTypeList.isEmpty())?Optional.of
                ((List<PolicyTypeDto>) policyTypeService.entities2DTOs(policyTypeList)):Optional.empty();
    }

    @Override
    public Optional<List<PolicyTypeDto>> retrieveAllPolicyTypeByRFP(boolean visibility) {
        List<PolicyType> policyTypeList = policyTypeService.getRepository().findByPublicVisibility(visibility);

        return (!policyTypeList.isEmpty())?Optional.of
                ((List<PolicyTypeDto>) policyTypeService.entities2DTOs(policyTypeList)):Optional.empty();
    }

    @Override
    public Optional<List<PolicyTypeDto>> retrieveAllPolicyTypeByDocumentCategoryAndVisibility(
            String documentCategoryId, boolean visibility) {
        if(!Optional.ofNullable(documentCategoryId).isPresent()) return Optional.empty();

        List<PolicyType> policyTypeList =
                policyTypeService.getRepository().findByDocumentCategory_IdAndPublicVisibility(documentCategoryId, visibility);

        return (!policyTypeList.isEmpty())?Optional.of
                ((List<PolicyTypeDto>) policyTypeService.entities2DTOs(policyTypeList)):Optional.empty();
    }

    @Override
    public Optional<PolicyTypeDto> retrievePolicyTypeById(String policyTypeId) {
        PolicyType policyType = policyTypeService.findByID(policyTypeId);

        if(policyType == null)
            return Optional.empty();

        // CONVERT ENTITY To DTO
        PolicyTypeDto policyTypeDto = policyTypeService.entity2DTO(policyType);

        return Optional.of(policyTypeDto);
    }

    @Override
    public Optional<List<PolicyTypeDto>> retrievePolicyTypeWithFormDefinition() {
        List<PolicyTypeDto> policyTypeDtoList = new ArrayList<>();
        // 1. Fetch all the Forms defined for a policy type
        List<FormElementDefinition> formElementDefinitionList = formElementDefinitionService.findAll();
        // 2. Iterate through and build the policy type list
        formElementDefinitionList.stream().forEach(fed -> {
            PolicyType policyType = fed.getPolicyType();
            policyTypeDtoList.add(policyTypeService.entity2DTO(policyType));
        });

        return Optional.of(policyTypeDtoList);
    }

    @Override
    public Optional<List<PolicyTypeDto>> retrievePolicyTypeWithFormDefinitionByName(String policyTypeName) {
        if(!Optional.ofNullable(policyTypeName).isPresent()) return Optional.empty();

        List<PolicyTypeDto> policyTypeDtoList = new ArrayList<>();
        // 1. Fetch all the Forms defined for the policy type
        List<FormElementDefinition> formElementDefinitionList = formElementDefinitionService.findAll();
        // 2. Iterate through and build the policy type list
        formElementDefinitionList.stream().forEach(fed -> {
            PolicyType policyType = fed.getPolicyType();
            if(policyType.getName().contains(policyTypeName))
                policyTypeDtoList.add(policyTypeService.entity2DTO(policyType));
        });

        return Optional.of(policyTypeDtoList);
    }

    @Override
    public Optional<List<PolicyTypeDto>> searchForPolicyType(String searchValue) {
        List<PolicyType> policyTypeList = policyTypeService.getRepository().searchForEntityList(searchValue);

        return (policyTypeList.isEmpty())?Optional.empty():
                Optional.of((List<PolicyTypeDto>) policyTypeService.entities2DTOs(policyTypeList));
    }

    @Override
    public Optional<PolicyTypeDto> createPolicyType(PolicyTypeDto policyTypeDto, CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException {

        if(policyTypeDto == null)
            return Optional.empty();

        PolicyType newPolicyType = PolicyType.builder()
                .name(policyTypeDto.getName())
                .description(policyTypeDto.getDescription())
                .applicationFee(policyTypeDto.getApplicationFee())
                .documentCategory(documentCategoryService.findByID(policyTypeDto.getDocumentCategoryId()))
                .documentCycle(documentCycleService.findByID(policyTypeDto.getDocumentCycleId()))
                .bgPic(policyTypeDto.getBgPic())
                .publicVisibility(policyTypeDto.isPublicVisibility())
                .status(AppConstant.NEW_ENTITY)
                .build();

        try {
            LOGGER.info("*** About Saving User Type Details ***");
            newPolicyType = policyTypeService.saveNew(newPolicyType,
                    currentAppUserDto);
            LOGGER.info("*** Finished Saving User Type Details ***");

            return Optional.of(policyTypeService.entity2DTO(newPolicyType));

        } catch (Exception e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    @Override
    public Optional<PolicyTypeDto> modifyPolicyType(PolicyTypeDto policyTypeDto, CurrentAppUserDto currentAppUserDto)
            throws UserNotFoundException {
        if(policyTypeDto == null)
            return Optional.empty();

        PolicyType updatedPolicyType = null;
        PolicyType pt = policyTypeService.dto2Entity(policyTypeDto);
        pt.setName(policyTypeDto.getName());
        pt.setDescription(policyTypeDto.getDescription());
        pt.setDocumentCategory(documentCategoryService.findByID(policyTypeDto.getDocumentCategoryId()));
        pt.setDocumentCycle(documentCycleService.findByID(policyTypeDto.getDocumentCycleId()));
        pt.setApplicationFee(policyTypeDto.getApplicationFee());
        pt.setBgPic(policyTypeDto.getBgPic());
        pt.setPublicVisibility(policyTypeDto.isPublicVisibility());
        policyTypeDto.setStatus(AppConstant.SEEN_ENTITY);

        try {
            LOGGER.info("**** About Saving Updated Policy Type Details, {} ****", policyTypeDto.getName());
            updatedPolicyType = policyTypeService.saveUpdate(pt, currentAppUserDto);
            LOGGER.info("*** Finished Saving Updated Policy Type Details ***");

            return Optional.of(policyTypeService.entity2DTO(updatedPolicyType));

        } catch (Exception e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    @Override
    public Optional<PolicyTypeDto> deletePolicyType(PolicyTypeDto policyTypeDto) throws UserNotFoundException {
        if(policyTypeDto == null)
            throw new UserNotFoundException("No Such Policy Type Found");

        PolicyType policyType = policyTypeService.dto2Entity(policyTypeDto);

        LOGGER.info("**** About Deleting Policy Type ****");
        PolicyType aUserType = policyTypeService.delete(policyType);
        LOGGER.info("**** Completed Deleting Policy Type ****");

        if(aUserType == null)
            return Optional.of(policyTypeService.entity2DTO(policyType));
        else
            return Optional.empty();
    }

    @Override
    public String generateCertificateNumber(String projectOwner) {
        return new StringBuilder(projectOwner)
                .append('-')
                .append(utilOperationService.generateProductNumber(System.nanoTime()))
                .toString();
    }
}
