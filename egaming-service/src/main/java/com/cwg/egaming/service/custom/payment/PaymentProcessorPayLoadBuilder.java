package com.cwg.egaming.service.custom.payment;


import com.cwg.egaming.service.custom.payment.factory.PaymentProcessorServiceFactory;
import com.cwg.egaming.service.dto.model.AbstractPayloadDto;
import com.cwg.egaming.service.dto.model.FormField;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Author Josiah Adetayo
 * @Email j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created November 11/21/2016 8:32 PM
 */
@Component
public class PaymentProcessorPayLoadBuilder {

    private static Logger LOGGER = LoggerFactory.getLogger(PaymentProcessorPayLoadBuilder.class);

    @Autowired
    private PaymentProcessorServiceFactory paymentProcessorServiceFactory;

    /**
     *  buildFormFieldPayLoad Method
     * @param abstractPayloadDto
     * @param strategyName
     * @return
     */
    public List<FormField> buildFormFieldPayLoad(final AbstractPayloadDto abstractPayloadDto, final String strategyName){
        // Declare the container for the FormFields to be built
       List<FormField> formFields = new ArrayList<>();

       Map<String, Object> params = paymentProcessorServiceFactory
               .getPaymentStrategyService(strategyName)
               .buildPayLoad(abstractPayloadDto);

       for(String key : params.keySet()) {

           formFields.add(FormField.builder()
                   .name(key)
                   .value(params.get(key)+ "")
                   .type("hidden")
                   .build());
       }
       LOGGER.info("Form Field {}", formFields);
        return formFields;
    }

}
