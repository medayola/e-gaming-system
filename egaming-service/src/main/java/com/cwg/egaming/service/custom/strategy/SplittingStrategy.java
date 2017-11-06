package com.cwg.egaming.service.custom.strategy;


import com.cwg.egaming.service.dto.PayeeDto;
import com.cwg.egaming.service.exception.InvalidAmountSplittingException;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 4/22/17
 */
public interface SplittingStrategy {

    /**
     * Accepts a list of Beneficiaries with their settlement details
     * and the amount to be shared among them
     * @param payeeDtoList
     * @param amountToBeShared
     * @return List<PayeeDto>
     * @throws InvalidAmountSplittingException
     */
    List<PayeeDto> splitAmount(List<PayeeDto> payeeDtoList, BigDecimal amountToBeShared)
            throws InvalidAmountSplittingException;
}
