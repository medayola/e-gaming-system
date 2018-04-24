package com.cwg.egaming.service.custom;

import com.cwg.egaming.domain.dto.PolicyTypeDto;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;
import com.cwg.egaming.service.exception.UserNotFoundException;

import java.util.List;
import java.util.Optional;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 5/26/17
 */
public interface PolicyOperationService {

    Optional<List<PolicyTypeDto>> retrieveAllPolicyType();

    Optional<List<PolicyTypeDto>> retrieveAllPolicyTypeByVisibility(boolean visibility);

    Optional<List<PolicyTypeDto>> retrieveAllPolicyTypeByRFP(boolean visibility);

    Optional<List<PolicyTypeDto>> retrieveAllPolicyTypeByDocumentCategoryAndVisibility(
            String documentCategoryId, boolean visibility);

    Optional<PolicyTypeDto> retrievePolicyTypeById(String policyTypeId);

    Optional<List<PolicyTypeDto>> searchForPolicyType(String searchValue);

    Optional<List<PolicyTypeDto>> retrievePolicyTypeWithFormDefinition();

    Optional<List<PolicyTypeDto>> retrievePolicyTypeWithFormDefinitionByName(String policyTypeName);

    Optional<PolicyTypeDto> createPolicyType(PolicyTypeDto policyTypeDto, CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<PolicyTypeDto> modifyPolicyType(PolicyTypeDto policyTypeDto, CurrentAppUserDto currentAppUserDto)
            throws UserNotFoundException;

    Optional<PolicyTypeDto> deletePolicyType(PolicyTypeDto policyTypeDto)
            throws UserNotFoundException;

    String generateCertificateNumber(String projectOwner);

}
