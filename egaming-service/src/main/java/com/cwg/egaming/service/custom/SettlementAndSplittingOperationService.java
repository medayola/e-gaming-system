package com.cwg.egaming.service.custom;

import com.cwg.egaming.domain.dto.BeneficiarySettlementSchemeDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.dto.PayeeDto;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 10/18/17
 */
public interface SettlementAndSplittingOperationService {

    /**
     *
     * @param settlementServiceList
     * @param strategyType
     * @return
     */
    double computeSettlementAllocationValue(List<BeneficiarySettlementSchemeDto> settlementServiceList,
                                            String strategyType);

    /**
     *
     * @param rate
     * @param transactionId
     * @param currentAppUserDto
     */
    //void performSplit(BigDecimal rate, String transactionId, CurrentAppUserDto currentAppUserDto);

    /**
     *
     * @param rate
     * @param transactionId
     * @param currentAppUserDto
     */
    List<PayeeDto> performSplit(BigDecimal rate, String transactionId,
                                AppConstant.SettlementOptions options, CurrentAppUserDto currentAppUserDto);



    /**
     * This method provides the hook for performing the splitting
     * and updating the beneficiary settlement record
     * @param amount
     * @param settlementServiceId
     * @param currentAppUserDto
     */
    void splitAndAllocateBeneficiaryRevenue(BigDecimal amount,
                                            String settlementServiceId,
                                            String transReference,
                                            CurrentAppUserDto currentAppUserDto);

    /**
     * This method provides the hook for performing the settling
     * and updating of the beneficiary settlement record
     * @param payeeDtos
     * @param transRef
     * @param currentAppUserDto
     */
    void allocateBeneficiaryRevenue(List<PayeeDto> payeeDtos, String transRef, CurrentAppUserDto currentAppUserDto);


}
