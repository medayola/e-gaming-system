package com.cwg.egaming.service.custom.strategy;

import com.cwg.egaming.domain.util.AppConstant;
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

public class FlatRateSplittingStrategy implements SplittingStrategy {

    private static final Logger LOGGER = LoggerFactory.getLogger(FlatRateSplittingStrategy.class);

    private static String PRIMARY_BENEFICIARY;
    private int counter = 0;
    private BigDecimal totalAmount;
    private BigDecimal primaryBeneficiaryAmount;

    public FlatRateSplittingStrategy() {
        PRIMARY_BENEFICIARY = AppConstant.BeneficiaryType.PRIMARY;
    }

    @Override
    public List<PayeeDto> splitAmount(List<PayeeDto> payeeDtoList, BigDecimal amountToBeShared)
            throws InvalidAmountSplittingException {

        // Perform a precondition check
        if(payeeDtoList == null || payeeDtoList.isEmpty() || amountToBeShared == null
                || amountToBeShared.doubleValue() <= 0)
            throw new InvalidAmountSplittingException("Invalid Beneficiary List or amount");

        primaryBeneficiaryAmount = amountToBeShared.subtract(sumBeneficiaryAllocation(payeeDtoList));

        //Actual Beneficiary Share
        primaryBeneficiaryAmount = primaryBeneficiaryAmount.divide(
                new BigDecimal(getPrimaryBeneficiaryCount(payeeDtoList))
        );

        //Iterate through the List and perform the actual splitting
        payeeDtoList.stream().forEach(payeeDto -> payeeDto.setActualShareAmount(
                new BigDecimal(
                        (payeeDto.getPayeeType().equals(PRIMARY_BENEFICIARY))?
                                primaryBeneficiaryAmount.doubleValue():
                                payeeDto.getExpectedShareAmount().doubleValue()
                )
        ));

        return payeeDtoList;
    }

    private int getPrimaryBeneficiaryCount(List<PayeeDto> payeeDtos) {

        payeeDtos.stream().forEach(payeeDto -> {
            if(payeeDto.getPayeeType().equals(PRIMARY_BENEFICIARY))
                counter++;
        });

        return counter;
    }

    private BigDecimal sumBeneficiaryAllocation(List<PayeeDto> payeeDtos) {

        totalAmount = new BigDecimal(0);

        payeeDtos.stream().forEach(payeeDto -> {
            if(! payeeDto.getPayeeType().equals(PRIMARY_BENEFICIARY))
                totalAmount = totalAmount.add(payeeDto.getExpectedShareAmount());
        });

        return totalAmount;
    }
}
