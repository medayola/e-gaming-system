package com.cwg.egaming.service.custom.strategy;

import com.cwg.egaming.service.dto.PayeeDto;
import com.cwg.egaming.service.exception.InvalidAmountSplittingException;
import java.math.BigDecimal;
import java.util.List;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 5/3/17
 */
public interface SplittingStrategyManager {

    List<PayeeDto> splitFunds(final String STRATEGY_ID,
                              List<PayeeDto> payeeDtoList,
                              BigDecimal sharedAmount) throws InvalidAmountSplittingException;
}
