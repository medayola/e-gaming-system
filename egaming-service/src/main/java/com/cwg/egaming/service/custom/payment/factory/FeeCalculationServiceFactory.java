package com.cwg.egaming.service.custom.payment.factory;

import com.cwg.egaming.service.custom.impl.payment.FlatFeeCalculationStrategy;
import com.cwg.egaming.service.custom.impl.payment.PerFeeCalculationStrategy;
import com.cwg.egaming.service.custom.impl.payment.PercentageFeeCalculationStrategy;
import com.cwg.egaming.service.custom.payment.FeeCalculationStrategy;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 7/17/17
 */
@Component
public class FeeCalculationServiceFactory {
    @Autowired
    private BeanFactory factory;

    public FeeCalculationStrategy getPaymentCalculator(final String type) {
        switch (type) {
            case "FLAT":
                return factory.getBean("flatFeeService", FlatFeeCalculationStrategy.class);
            case "PERCENTAGE":
                return factory.getBean("percentageFeeService", PercentageFeeCalculationStrategy.class);
            case "PER":
                return factory.getBean("perFeeService", PerFeeCalculationStrategy.class);
        }
        return null;
    }
}
