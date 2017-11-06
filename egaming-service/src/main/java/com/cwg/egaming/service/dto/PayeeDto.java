package com.cwg.egaming.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 4/22/17
 */
@Data
@Builder
@AllArgsConstructor
public class PayeeDto implements Serializable {

    private String id;
    private String payeeName;
    private double ratioValue;
    private BigDecimal actualShareAmount;
    private BigDecimal expectedShareAmount;
    private String payeeType;
    private String transactionReference;

    public PayeeDto() {
    }

    @Override
    public String toString() {
        return "PayeeDto{" +
                "id='" + id + '\'' +
                ", payeeName='" + payeeName + '\'' +
                ", ratioValue=" + ratioValue +
                ", actualShareAmount=" + actualShareAmount +
                ", expectedShareAmount=" + expectedShareAmount +
                ", payeeType='" + payeeType + '\'' +
                ", transactionReference='" + transactionReference + '\'' +
                '}';
    }
}
