package com.cwg.egaming.service.custom;

import com.cwg.egaming.domain.dto.*;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;
import com.cwg.egaming.service.exception.ModelNotFoundException;

import java.util.List;
import java.util.Optional;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 6/28/17
 */
public interface PayeeSharingFormulaOperationService {

    /**************************************************************************************/
    /*********                    Settlement Strategy Operations       *******************/
    /**************************************************************************************/
    Optional<SettlementStrategyDto> createSettlementStrategy(Optional<SettlementStrategyDto> settlementStrategyDto,
                                                             CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<SettlementStrategyDto> updateSettlementStrategy(Optional<SettlementStrategyDto> settlementStrategyDto,
                                                             CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<SettlementStrategyDto> retrieveOneSettlementStrategy(String settlementId);

    Optional<List<SettlementStrategyDto>> retrieveAllSettlementStrategy();

    Optional<SettlementStrategyDto> deleteSettlementStrategy(Optional<SettlementStrategyDto> settlementStrategyDto)
            throws ModelNotFoundException;

    /**************************************************************************************/
    /*********                    Beneficiary/Payee Operations       *******************/
    /**************************************************************************************/
    Optional<BeneficiaryDto> createBeneficiary(Optional<BeneficiaryDto> beneficiaryDto,
                                               CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<BeneficiaryDto> updateBeneficiary(Optional<BeneficiaryDto> beneficiaryDto,
                                               CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<BeneficiaryDto> retrieveOneBeneficiary(String beneficiaryId);

    Optional<List<BeneficiaryDto>> retrieveAllBeneficiary();

    Optional<BeneficiaryDto> deleteBeneficiary(Optional<BeneficiaryDto> beneficiaryDto)
            throws ModelNotFoundException;

    /**************************************************************************************/
    /*********                    BeneficiaryType/PayeeType Operations       *******************/
    /**************************************************************************************/
    Optional<BeneficiaryTypeDto> createBeneficiaryType(Optional<BeneficiaryTypeDto> beneficiaryTypeDto,
                                                       CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<BeneficiaryTypeDto> updateBeneficiaryType(Optional<BeneficiaryTypeDto> beneficiaryTypeDto,
                                                       CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<BeneficiaryTypeDto> retrieveOneBeneficiaryType(String beneficiaryTypeId);

    Optional<List<BeneficiaryTypeDto>> retrieveAllBeneficiaryType();

    Optional<BeneficiaryTypeDto> deleteBeneficiaryType(Optional<BeneficiaryTypeDto> beneficiaryTypeDto)
            throws ModelNotFoundException;


    /**************************************************************************************/
    /*********                    Settlement Scheme Operations          *******************/
    /**************************************************************************************/
    Optional<SettlementSchemeDto> createSettlementScheme(Optional<SettlementSchemeDto> settlementSchemeDto,
                                                         CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<SettlementSchemeDto> updateSettlementScheme(Optional<SettlementSchemeDto> settlementSchemeDto,
                                                         CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<SettlementSchemeDto> retrieveOneSettlementScheme(String settlementSchemeId);

    Optional<List<SettlementSchemeDto>> retrieveAllSettlementScheme();

    Optional<SettlementSchemeDto> deleteSettlementScheme(Optional<SettlementSchemeDto> settlementSchemeDto)
            throws ModelNotFoundException;

    Optional<List<SettlementSchemeDto>> searchForSettlementScheme(String searchValue);


    /**************************************************************************************/
    /*********                    Payee Settlement Scheme Operations          *******************/
    /**************************************************************************************/
    Optional<BeneficiarySettlementSchemeDto> createBeneficiarySettlementScheme(
            Optional<BeneficiarySettlementSchemeDto> beneficiarySettlementSchemeDto, CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<BeneficiarySettlementSchemeDto> updateBeneficiarySettlementScheme(
            Optional<BeneficiarySettlementSchemeDto> beneficiarySettlementSchemeDto, CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<BeneficiarySettlementSchemeDto> retrieveOneBeneficiarySettlementScheme(String beneficiarySettlementSchemeId);

    Optional<List<BeneficiarySettlementSchemeDto>> retrieveAllBeneficiarySettlementScheme();

    Optional<List<BeneficiarySettlementSchemeDto>> retrieveBeneficiarySettlementSchemeBySchemeId(String settlementSchemeId);

    Optional<BeneficiarySettlementSchemeDto> deleteBeneficiarySettlementScheme(
            Optional<BeneficiarySettlementSchemeDto> beneficiarySettlementSchemeDto)
            throws ModelNotFoundException;

    /**************************************************************************************/
    /*********                    Payee Settlement Status Operations          *******************/
    /**************************************************************************************/
    Optional<BeneficiarySettlementSchemeStatusDto> createBeneficiarySettlementStatus(
            Optional<BeneficiarySettlementSchemeStatusDto> beneficiarySettlementSchemeDto, CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<BeneficiarySettlementSchemeStatusDto> updateBeneficiarySettlementStatus(
            Optional<BeneficiarySettlementSchemeStatusDto> beneficiarySettlementStatusDto, CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<BeneficiarySettlementSchemeStatusDto> retrieveOneBeneficiarySettlementStatus(String beneficiarySettlementStatusId);

    Optional<List<BeneficiarySettlementSchemeStatusDto>> retrieveAllBeneficiarySettlementStatus();

    Optional<List<BeneficiarySettlementSchemeStatusDto>> retrieveBeneficiarySettlementStatusByStatuseId(String settlementStatusId);

    Optional<BeneficiarySettlementSchemeStatusDto> deleteBeneficiarySettlementStatus(
            Optional<BeneficiarySettlementSchemeStatusDto> beneficiarySettlementStatusDto)
            throws ModelNotFoundException;

    /**************************************************************************************/
    /*********                    Settlement Scheme Revenue  Operations                 ***/
    /**************************************************************************************/
    Optional<SettlementSchemeRevenueTypeDto> createSettlementSchemeRevenueType(Optional<SettlementSchemeRevenueTypeDto> settlementSchemeRevenueTypeDto,
                                                                               CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<SettlementSchemeRevenueTypeDto> updateSettlementSchemeRevenueType(Optional<SettlementSchemeRevenueTypeDto> settlementSchemeRevenueTypeDto,
                                                                               CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<SettlementSchemeRevenueTypeDto> retrieveOneSettlementSchemeRevenue(String settlementSchemeRevenueTypeId);

    Optional<SettlementSchemeRevenueTypeDto> deleteSettlementSchemeRevenue(Optional<SettlementSchemeRevenueTypeDto> settlementSchemeRevenueTypeDto)
            throws ModelNotFoundException;

    Optional<List<SettlementSchemeRevenueTypeDto>> searchForSettlementSchemeRevenue(String searchValue);

    Optional<List<SettlementSchemeRevenueTypeDto>> retrieveAllSettlementSchemeRevenue();



}
