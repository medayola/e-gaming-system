package com.cwg.egaming.service.custom.impl.payment;

import com.cwg.egaming.service.custom.payment.PaymentProcessorStrategy;
import com.cwg.egaming.service.custom.util.MessageDigestGenerator;
import com.cwg.egaming.service.dto.ResponseStatusDto;
import com.cwg.egaming.service.dto.model.AbstractPayloadDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 7/12/17
 */
@Service("RemitaService")
public class RemitaPaymentProcessorStrategy implements PaymentProcessorStrategy {

    private static Logger LOGGER = LoggerFactory.getLogger(RemitaPaymentProcessorStrategy.class);

    @Override
    public Map<String, Object> buildPayLoad(AbstractPayloadDto abstractPayloadDto) {
        Map<String, Object> params = new HashMap<>();

        LOGGER.info("appName {}, amount {}, transaction ID {}, callback URL {}, remita secret {}",
                abstractPayloadDto.getClientId(),abstractPayloadDto.getAmount().doubleValue(),
                abstractPayloadDto.getTransactionId(),abstractPayloadDto.getCallbackURL(),
                abstractPayloadDto.getClientSecret());

        String hash = MessageDigestGenerator.computeHash(
                new StringBuilder(abstractPayloadDto.getClientId())
                        .append(abstractPayloadDto.getAmount().doubleValue())
                        .append(abstractPayloadDto.getTransactionId())
                        .append(abstractPayloadDto.getCallbackURL())
                        .append(abstractPayloadDto.getClientSecret())
                        .toString());

        // Build the key value parameters
        params.put("payerName", abstractPayloadDto.getPayerName());
        params.put("payerEmail", abstractPayloadDto.getPayerEmail());
        params.put("payerPhone", abstractPayloadDto.getPayerPhone());
        params.put("amt", abstractPayloadDto.getAmount().doubleValue());
        params.put("paymentType", abstractPayloadDto.getPaymentType());
        params.put("transactionId", abstractPayloadDto.getTransactionId());
        params.put("appName", abstractPayloadDto.getClientId());
        params.put("returnURL", abstractPayloadDto.getCallbackURL());
        params.put("hash", hash);

        return params;
    }

    @Override
    public ResponseStatusDto getTransactionStatus(Map<String, String> parameterMap) {
        // Retrieve the transactionId for Remita
        String rrr = parameterMap.get("rrr");
        String orderId = parameterMap.get("orderId");
        String amount = parameterMap.get("amount");
        String status = parameterMap.get("status");
        String fullResponse = "";

        for(Map.Entry<String, String> e : parameterMap.entrySet()){
            fullResponse += e.getKey() + ":" + e.getValue() + "\n";
        }
        LOGGER.info("*** Full Response {} \n", fullResponse);

        ResponseStatusDto statusResponse = ResponseStatusDto.builder()
                .responseCode(status)
                .responseDescription(rrr + ":" + amount + ":" + orderId)
                .fullResponseFromPaymentProcessor(fullResponse)
                .responseCodeFlag(status.equals("00") || status.equals("01"))
                .build();

        return statusResponse;
    }

    @Override
    public ResponseStatusDto getTransactionStatus(AbstractPayloadDto abstractPayloadDto) {
        return null;
    }
}
