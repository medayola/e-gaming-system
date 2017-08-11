package com.cwg.egaming.service.custom.impl.payment;

import com.cwg.egaming.service.custom.payment.FeeCalculationStrategy;
import org.springframework.stereotype.Service;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 7/17/17
 */
@Service("percentageFeeService")
public class PercentageFeeCalculationStrategy implements FeeCalculationStrategy {
    @Override
    public double computePaymentByFeeStrategy(double amount, long divisor, long value)
            throws Exception {
        return ((amount / 100) * value);
    }
}
