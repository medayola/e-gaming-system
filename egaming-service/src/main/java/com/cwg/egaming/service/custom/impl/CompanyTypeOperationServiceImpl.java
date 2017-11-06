package com.cwg.egaming.service.custom.impl;


import com.cwg.egaming.domain.CompanyType;
import com.cwg.egaming.domain.dto.CompanyTypeDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.custom.CompanyTypeOperationService;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;
import com.cwg.egaming.service.exception.UserNotFoundException;
import com.cwg.egaming.service.gen.AgentTypeService;
import com.cwg.egaming.service.gen.CompanyTypeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Created by Abiodun.Ayeola on 6/15/2017.
 */
@Service
public class CompanyTypeOperationServiceImpl implements CompanyTypeOperationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CompanyTypeOperationServiceImpl.class);
    @Autowired
    CompanyTypeService companyTypeService;
    @Autowired
    AgentTypeService agentTypeService;


    @Override
    public Optional<List<CompanyTypeDto>> searchCompanyType(String searchValue) {

//        List<CompanyType> companyTypeList = companyTypeService.getRepository().searchForEntityList(searchValue);
        List<CompanyType> companyTypeList = companyTypeService.getRepository().findByNameContaining(searchValue);

        return (companyTypeList.isEmpty())?Optional.empty():
                Optional.of((List<CompanyTypeDto>) companyTypeService.entities2DTOs(companyTypeList));
    }

    @Override
    public Optional<CompanyTypeDto> createNewCompanyType(CompanyTypeDto companyTypeDto, CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException {

        if (companyTypeDto == null) return Optional.empty();

        CompanyType newCompanyType = CompanyType.builder()
                .name(companyTypeDto.getName())
                .description(companyTypeDto.getDescription())
                .agentType(agentTypeService.findByID(companyTypeDto.getAgentTypeId()))
                .status(AppConstant.NEW_ENTITY)
                .build();

        try {
            LOGGER.info("***** About Saving Company Details ******");
            newCompanyType = companyTypeService.saveNew(newCompanyType,
                    currentAppUserDto);
            LOGGER.info("*** Finished Saving Company type Details ***");

            return Optional.of(companyTypeService.entity2DTO(newCompanyType));

        } catch (Exception e) {
            e.printStackTrace();
            return Optional.empty();
        }

    }

    @Override
    public Optional<CompanyTypeDto> modifyCompanyType(CompanyTypeDto companyTypeDto, CurrentAppUserDto currentAppUserDto)
            throws UserNotFoundException {

        if (companyTypeDto == null)
            return Optional.empty();

        CompanyType updatedCompanyType = companyTypeService.dto2Entity(companyTypeDto);
        updatedCompanyType.setName(companyTypeDto.getName());
        updatedCompanyType.setDescription(companyTypeDto.getDescription());
        updatedCompanyType.setAgentType(agentTypeService.findByID(companyTypeDto.getAgentTypeId()));
        companyTypeDto.setStatus(AppConstant.SEEN_ENTITY);

        try {
            LOGGER.info("*** About Saving Company Type Details, {} ***", updatedCompanyType.getName());
            updatedCompanyType = companyTypeService.saveUpdate(updatedCompanyType, currentAppUserDto);
            LOGGER.info("*** Finished Saving Company Type Details ***");

            return Optional.of(companyTypeService.entity2DTO(updatedCompanyType));

        } catch (Exception e) {
            e.printStackTrace();
            return Optional.empty();
        }

    }

    @Override
    public Optional<CompanyTypeDto> deleteCompanyType(CompanyTypeDto appUserTypeDto) throws UserNotFoundException {

        if (appUserTypeDto == null)
            throw new UserNotFoundException("No Such Company Type Found");

        CompanyType companyType = companyTypeService.dto2Entity(appUserTypeDto);

        LOGGER.info("**** About Deleting Company Type ****");
        CompanyType aCompanyType = companyTypeService.delete(companyType);
        LOGGER.info("**** Completed Deleting Company Type ****");

        if (aCompanyType == null)
            return Optional.of(companyTypeService.entity2DTO(companyType));
        else
            return Optional.empty();
    }

    @Override
    public Optional<List<CompanyTypeDto>> retrieveAllCompanyType() {
        List<CompanyType> companyTypeList = companyTypeService.findAll();

        if (companyTypeList.isEmpty())
            return Optional.empty();

        // CONVERT ENTITIES To DTO
        List<CompanyTypeDto> companyTypeDtos =
                (List<CompanyTypeDto>) companyTypeService.entities2DTOs(companyTypeList);

        return Optional.of(companyTypeDtos);
    }

    @Override
    public Optional<CompanyTypeDto> retrieveCompanyTypeById(String companyTypeId) {

        CompanyType appUserType = companyTypeService.findByID(companyTypeId);

        if(appUserType == null)
            return Optional.empty();

        // CONVERT ENTITY To DTO
        CompanyTypeDto companyTypeDto = companyTypeService.entity2DTO(appUserType);

        return Optional.of(companyTypeDto);
    }
}
