package com.cwg.egaming.service.dto;

import com.cwg.egaming.service.dto.paydirect.PayDirectResponseDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 7/14/17
 */
@Data
@Builder
@AllArgsConstructor
public class ResponseStatusDto implements Serializable {

    private String responseCode;
    private String responseDescription;
    private String fullResponseFromPaymentProcessor;
    private boolean responseCodeFlag;
    private PayDirectResponseDto payDirectResponseDto;

    public ResponseStatusDto() {
    }

    @Override
    public String toString() {
        return "ResponseStatusDto{" +
                "responseCode='" + responseCode + '\'' +
                ", responseDescription='" + responseDescription + '\'' +
                ", fullResponseFromPaymentProcessor='" + fullResponseFromPaymentProcessor + '\'' +
                ", responseCodeFlag=" + responseCodeFlag +
                ", payDirectResponseDto=" + payDirectResponseDto +
                '}';
    }
}
