package com.cwg.egaming.service.custom.payment.factory;

import com.cwg.egaming.service.custom.impl.payment.InterswitchPaymentProcessorStrategy;
import com.cwg.egaming.service.custom.impl.payment.PaydirectPaymentProcessorStrategy;
import com.cwg.egaming.service.custom.impl.payment.QuickTellerPaymentProcessorStrategy;
import com.cwg.egaming.service.custom.impl.payment.RemitaPaymentProcessorStrategy;
import com.cwg.egaming.service.custom.payment.PaymentProcessorStrategy;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 7/12/17
 */
@Service
public class PaymentProcessorServiceFactory {

    @Autowired
    private BeanFactory bf;


    public PaymentProcessorStrategy getPaymentStrategyService(final String type) {
        switch(type.toLowerCase()) {
            case "remita": return bf.getBean("RemitaService", RemitaPaymentProcessorStrategy.class);
            case "paydirect": return bf.getBean("PayDirectService", PaydirectPaymentProcessorStrategy.class);
            case "interswitch": return bf.getBean("InterSwitchService", InterswitchPaymentProcessorStrategy.class);
            case "quickteller": return bf.getBean("QuickTellerService", QuickTellerPaymentProcessorStrategy.class);
        }
        return null;
    }

}
