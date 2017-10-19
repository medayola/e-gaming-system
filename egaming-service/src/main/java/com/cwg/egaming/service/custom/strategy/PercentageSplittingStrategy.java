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
 * @Created: 4/22/17
 */

public class PercentageSplittingStrategy implements SplittingStrategy {

    private static final Logger LOGGER = LoggerFactory.getLogger(PercentageSplittingStrategy.class);

    @Override
    public List<PayeeDto> splitAmount(List<PayeeDto> payeeDtoList,
                                      BigDecimal amountToBeShared)
            throws InvalidAmountSplittingException {

        // Perform a precondition check
        if(payeeDtoList == null
                || payeeDtoList.isEmpty()
                || amountToBeShared == null
                || amountToBeShared.doubleValue() <= 0)
            throw new InvalidAmountSplittingException("Invalid Beneficiary List or amount");


        //Iterate through the List and perform the actual splitting
        payeeDtoList.stream().forEach(payeeDto -> payeeDto.setActualShareAmount(
                new BigDecimal((payeeDto.getRatioValue() / 100.0)
                        * amountToBeShared.doubleValue() )
        ));


        return payeeDtoList;
    }
}
