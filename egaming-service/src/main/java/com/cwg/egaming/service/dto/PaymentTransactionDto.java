package com.cwg.egaming.service.dto;

import com.cwg.egaming.domain.dto.PaymentDto;
import com.cwg.egaming.domain.dto.PaymentInvoiceDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Date: 4/9/18
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentTransactionDto implements Serializable {

    private PaymentInvoiceDto paymentInvoiceDto;
    private PaymentDto paymentDto;

    @Override
    public String toString() {
        return "PaymentTransactionDto{" +
                "paymentInvoiceDto=" + paymentInvoiceDto +
                ", paymentDto=" + paymentDto +
                '}';
    }
}
