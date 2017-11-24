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
 * @Created: 7/12/17
 */
@Service("InterSwitchService")
public class InterswitchPaymentProcessorStrategy implements PaymentProcessorStrategy {

    private static final Logger LOGGER = LoggerFactory.getLogger(InterswitchPaymentProcessorStrategy.class);

    @Autowired
    private UtilOperationService utilOperationService;

    @Override
    public Map<String, Object> buildPayLoad(AbstractPayloadDto abstractPayloadDto) {
        Map<String, Object> params = new HashMap<>();

        String hash = MessageDigestGenerator.computeHash(
                new StringBuilder(abstractPayloadDto.getTransactionId())
                        .append(abstractPayloadDto.getClientId())
                        .append(abstractPayloadDto.getClientSecret()) // 101
                        .append(utilOperationService.convertToKobo(abstractPayloadDto.getAmount().doubleValue()))
                        .append(abstractPayloadDto.getCallbackURL())
                        .append(abstractPayloadDto.getMacKey())
                        .toString());

        // Build the key value parameters
        params.put("product_id", abstractPayloadDto.getClientId());
        params.put("cust_id", abstractPayloadDto.getPayerName());
        params.put("pay_item_id", abstractPayloadDto.getClientSecret());
        params.put("amount", utilOperationService.convertToKobo(abstractPayloadDto.getAmount().doubleValue()));
        params.put("currency", abstractPayloadDto.getCurrencyCode());
        params.put("txn_ref", abstractPayloadDto.getTransactionId());
        params.put("merchant_name","Computer Warehouse Group Plc");
        params.put("web_site","www.gaminginenugu.com");
        params.put("hash", hash);
        params.put("site_redirect_url", abstractPayloadDto.getCallbackURL());

        LOGGER.info("Generated Hash Value: {}",hash);

        return params;
    }

    @Override
    public ResponseStatusDto getTransactionStatus(Map<String, String> parameterMap) {
        return null;
    }

    @Override
    public ResponseStatusDto getTransactionStatus(AbstractPayloadDto abstractPayloadDto) {
        return null;
    }
}
