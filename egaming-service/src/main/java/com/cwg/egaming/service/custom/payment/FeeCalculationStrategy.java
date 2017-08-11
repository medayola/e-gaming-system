package com.cwg.egaming.service.custom.payment;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 7/17/17
 */
public interface FeeCalculationStrategy {

    double computePaymentByFeeStrategy(final double amount, final long divisor,
                                       final long value) throws Exception;
}
