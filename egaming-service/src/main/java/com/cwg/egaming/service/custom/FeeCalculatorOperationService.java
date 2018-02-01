package com.cwg.egaming.service.custom;

import com.cwg.egaming.domain.dto.FeeCalculatorDto;
import com.cwg.egaming.domain.dto.FeeCalculatorRuleDto;
import com.cwg.egaming.domain.dto.FeeCalculatorStrategyDto;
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
public interface FeeCalculatorOperationService {

    /**************************************************************************************/
    /*********                Fee Calculator Strategy Operations        *******************/
    /**************************************************************************************/
    Optional<FeeCalculatorStrategyDto> createFeeCalculatorStrategy(
            Optional<FeeCalculatorStrategyDto> feeCalculatorStrategyDto,
            CurrentAppUserDto currentAppUserDto) throws ModelAlreadyExistException;

    Optional<FeeCalculatorStrategyDto> updateFeeCalculatorStrategy(
            Optional<FeeCalculatorStrategyDto> feeCalculatorStrategyDto,
            CurrentAppUserDto currentAppUserDto) throws ModelAlreadyExistException;

    Optional<List<FeeCalculatorStrategyDto>> searchForFeeCalculatorStrategy(String searchValue);


    Optional<FeeCalculatorStrategyDto> retrieveOneFeeCalculatorStrategy(String feeCalculatorId);

    Optional<List<FeeCalculatorStrategyDto>> retrieveAllFeeCalculatorStrategy();

    Optional<FeeCalculatorStrategyDto> deleteFeeCalculatorStrategy(
            Optional<FeeCalculatorStrategyDto> feeCalculatorStrategyDto) throws ModelNotFoundException;

    /**************************************************************************************/
    /*********                    FeeCalculatorRule Operations          *******************/
    /**************************************************************************************/
    Optional<List<FeeCalculatorRuleDto>> retrieveAllFeeCalculatorRule();

    Optional<FeeCalculatorRuleDto> retrieveFeeCalculatorRuleById(String userTypeId);

    Optional<List<FeeCalculatorRuleDto>> retrieveFeeCalculatorRuleByPolicyType(String policyTypeId);

    Optional<List<FeeCalculatorRuleDto>> searchForFeeCalculatorRule(String searchValue);

    Optional<FeeCalculatorRuleDto> createFeeCalculatorRule(Optional<FeeCalculatorRuleDto> feeCalculatorRuleDto,
                                                           CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<FeeCalculatorRuleDto> modifyFeeCalculatorRule(Optional<FeeCalculatorRuleDto> feeCalculatorRuleDto,
                                                           CurrentAppUserDto currentAppUserDto)
            throws ModelNotFoundException;

    Optional<FeeCalculatorRuleDto> deleteFeeCalculatorRule(Optional<FeeCalculatorRuleDto> feeCalculatorRuleDto)
            throws ModelNotFoundException;

    /**************************************************************************************/
    /*********                    FeeCalculator Operations              *******************/
    /**************************************************************************************/

    Optional<List<FeeCalculatorDto>> retrieveFeeCalculatorByRuleId(String ruleId);

    Optional<List<FeeCalculatorDto>> retrieveFeeCalculatorByDocumentType(String documentTypeId);

    Optional<FeeCalculatorDto> addFee(Optional<FeeCalculatorDto> feeCalculatorDto,
                                      CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<FeeCalculatorDto> modifyFee(Optional<FeeCalculatorDto> feeCalculatorDto,
                                         CurrentAppUserDto currentAppUserDto)
            throws ModelNotFoundException;

    Optional<FeeCalculatorDto> deleteFee(Optional<FeeCalculatorDto> feeCalculatorDto)
            throws ModelNotFoundException;


}
