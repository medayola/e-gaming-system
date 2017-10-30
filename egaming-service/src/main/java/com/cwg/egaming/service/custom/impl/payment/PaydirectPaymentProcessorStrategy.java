package com.cwg.egaming.service.custom.impl.payment;

import com.cwg.egaming.service.custom.payment.PaymentProcessorStrategy;
import com.cwg.egaming.service.dto.ResponseStatusDto;
import com.cwg.egaming.service.dto.model.AbstractPayloadDto;

import java.util.Map;

/**
 * @author .: Owolabi Babalola Joseph
 * @email ..: babs.owolabi@gmail.com, owolabi.babalola@cwg-plc.com
 * @created : 10/26/17 9:17 AM
 */
public class PaydirectPaymentProcessorStrategy implements PaymentProcessorStrategy {


    @Override
    public Map<String, Object> buildPayLoad(AbstractPayloadDto abstractPayloadDto) {
        return null;
    }

    @Override
    public ResponseStatusDto getTransactionStatus(Map<String, String> parameterMap) {
        return null;
    }
}
