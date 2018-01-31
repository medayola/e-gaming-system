package com.cwg.egaming.service.custom.impl.payment;

import com.cwg.egaming.service.custom.UtilOperationService;
import com.cwg.egaming.service.custom.payment.PaymentProcessorStrategy;
import com.cwg.egaming.service.custom.util.MessageDigestGenerator;
import com.cwg.egaming.service.dto.ResponseStatusDto;
import com.cwg.egaming.service.dto.model.AbstractPayloadDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 1/30/18
 */

@Service("QuickTellerService")
public class QuickTellerPaymentProcessorStrategy implements PaymentProcessorStrategy {

    private static final Logger LOGGER = LoggerFactory.getLogger(InterswitchPaymentProcessorStrategy.class);


    @Override
    public Map<String, Object> buildPayLoad(AbstractPayloadDto abstractPayloadDto) {
        Map<String, Object> params = new HashMap<>();

        String hash = MessageDigestGenerator.computeHash(
                new StringBuilder(abstractPayloadDto.getClientId())
                        .append(abstractPayloadDto.getPayerPhone())
                        .append(abstractPayloadDto.getTransactionId())
                        .append(abstractPayloadDto.getClientSecret())
                        .toString());

        // Build the key value parameters
        params.put("clientId", abstractPayloadDto.getClientId());
        params.put("payerEmail", abstractPayloadDto.getPayerEmail());
        params.put("paymentCode", abstractPayloadDto.getProductId());
        params.put("amount", abstractPayloadDto.getAmount().doubleValue());
        params.put("currency", abstractPayloadDto.getCurrencyCode());
        params.put("transactionId", abstractPayloadDto.getTransactionId());
        params.put("payerPhone",abstractPayloadDto.getPayerPhone());
        params.put("hash", hash);
        params.put("returnUrl", abstractPayloadDto.getCallbackURL());

        LOGGER.info("Generated Hash Value: {}",hash);

        return params;
    }

    @Override
    public ResponseStatusDto getTransactionStatus(Map<String, String> parameterMap) {
        return ResponseStatusDto.builder()
                .responseCode(parameterMap.get("responseCode"))
                .responseCodeFlag((parameterMap.get("responseCode").equals("00")))
                .responseDescription(parameterMap.get("description"))
                .fullResponseFromPaymentProcessor(buildFullResponse(parameterMap))
                .build();
    }

    @Override
    public ResponseStatusDto getTransactionStatus(AbstractPayloadDto abstractPayloadDto) {
        return null;
    }

    private String buildFullResponse(Map<String, String> parameterMap) {
        StringBuffer fullResponse = new StringBuffer();

        parameterMap.forEach((key, value) ->
            fullResponse.append(key).append(":").append(value).append(",")
        );

        return fullResponse.toString()
                .substring(0, fullResponse.toString()
                        .lastIndexOf(","));
    }

}
