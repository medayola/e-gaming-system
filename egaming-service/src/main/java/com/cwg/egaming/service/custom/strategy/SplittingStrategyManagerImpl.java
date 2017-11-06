package com.cwg.egaming.service.custom.strategy;

import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.dto.PayeeDto;
import com.cwg.egaming.service.exception.InvalidAmountSplittingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 4/24/17
 */

@Service
public class SplittingStrategyManagerImpl implements SplittingStrategyManager {

    private static final Logger LOGGER = LoggerFactory.getLogger(SplittingStrategyManagerImpl.class);

    // Defines the current strategy instance
    private SplittingStrategy splittingStrategy;

    @Override
    public List<PayeeDto> splitFunds(final String STRATEGY_ID, List<PayeeDto> payeeDtoList, BigDecimal sharedAmount)
            throws InvalidAmountSplittingException {

        splittingStrategy = selectStrategy(STRATEGY_ID);

        // Perform the splitting based on the strategy selected
        return  splittingStrategy.splitAmount(payeeDtoList, sharedAmount);
    }

    private SplittingStrategy selectStrategy(final String STRATEGY_ID) {

        switch (STRATEGY_ID) {
            case AppConstant.SettlementStrategy.PERCENTAGE:
                return new PercentageSplittingStrategy();
            case AppConstant.SettlementStrategy.FLAT_RATE:
                return new FlatRateSplittingStrategy();
            default:
                return new DefaultSpillitingStrategy();
        }
    }
}
