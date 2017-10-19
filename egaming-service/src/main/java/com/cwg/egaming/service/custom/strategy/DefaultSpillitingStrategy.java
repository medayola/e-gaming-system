package com.cwg.egaming.service.custom.strategy;

import com.cwg.egaming.service.dto.PayeeDto;
import com.cwg.egaming.service.exception.InvalidAmountSplittingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 4/24/17
 */

public class DefaultSpillitingStrategy implements SplittingStrategy {

    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultSpillitingStrategy.class);

    private int counter = 0;
    private BigDecimal beneficiaryAmount;

    @Override
    public List<PayeeDto> splitAmount(List<PayeeDto> payeeDtoList, BigDecimal amountToBeShared)
            throws InvalidAmountSplittingException {

        // Perform a precondition check
        if(payeeDtoList == null || payeeDtoList.isEmpty() || amountToBeShared == null
                || amountToBeShared.doubleValue() <= 0)
            throw new InvalidAmountSplittingException("Invalid Beneficiary List or amount");

        // Set the Beneficiary amount to the actual amount
        beneficiaryAmount = new BigDecimal(amountToBeShared.doubleValue());

        //Actual Beneficiary Share
        beneficiaryAmount = beneficiaryAmount.divide(
                new BigDecimal(payeeDtoList.size())
        );

        //Iterate through the List and perform the actual splitting
        payeeDtoList.stream().forEach(payeeDto -> payeeDto.setActualShareAmount(
                new BigDecimal(beneficiaryAmount.doubleValue() )
        ));

        return payeeDtoList;
    }

}
