package com.cwg.egaming.service.custom.payment;


import com.cwg.egaming.service.dto.ResponseStatusDto;
import com.cwg.egaming.service.dto.model.AbstractPayloadDto;
import com.cwg.egaming.service.exception.ModelNotFoundException;

import java.util.Map;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 7/12/17
 */
public interface PaymentProcessorStrategy {
    /**
     * Implemented by the corresponding PaymentProcessor
     * @param abstractPayloadDto
     * @return
     */
    Map<String, Object> buildPayLoad(final AbstractPayloadDto abstractPayloadDto);

    ResponseStatusDto getTransactionStatus(Map<String, String> parameterMap);

    ResponseStatusDto getTransactionStatus(final AbstractPayloadDto abstractPayloadDto) throws ModelNotFoundException;
}
