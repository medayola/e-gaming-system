package com.cwg.egaming.service.dto;

import com.cwg.egaming.domain.dto.PaymentMethodDto;
import com.cwg.egaming.domain.dto.PaymentOptionDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 1/15/18
 */
@Data
@Builder
@AllArgsConstructor
public class CustomPaymentOptionDto implements Serializable{

    private PaymentMethodDto paymentMethodDto;
    private List<PaymentOptionDto> paymentOptionDtos;

    public CustomPaymentOptionDto() {
    }

    @Override
    public String toString() {
        return "CustomPaymentOptionDto{" +
                "paymentMethodDto=" + paymentMethodDto +
                ", paymentOptionDtos=" + paymentOptionDtos +
                '}';
    }
}
