package com.cwg.egaming.service.custom;

import com.cwg.egaming.domain.dto.CompanyTypeDto;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;
import com.cwg.egaming.service.exception.UserNotFoundException;

import java.util.List;
import java.util.Optional;

/**
 * Created by Abiodun.Ayeola on 6/15/2017.
 */
public interface CompanyTypeOperationService {
    Optional<List<CompanyTypeDto>>searchCompanyType(String searchValue);
    Optional<CompanyTypeDto> createNewCompanyType(CompanyTypeDto companyTypeDto, CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;
    Optional<CompanyTypeDto> modifyCompanyType(CompanyTypeDto companyTypeDto, CurrentAppUserDto currentAppUserDto)
            throws UserNotFoundException;
    Optional<CompanyTypeDto> deleteCompanyType(CompanyTypeDto companyTypeDto)
            throws UserNotFoundException;
    Optional<List<CompanyTypeDto>> retrieveAllCompanyType();
    Optional<CompanyTypeDto> retrieveCompanyTypeById(String companyTypeId);
}
