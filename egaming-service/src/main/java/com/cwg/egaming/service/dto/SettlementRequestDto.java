package com.cwg.egaming.service.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.ZonedDateTime;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Date: 3/12/18
 */
@Data
@Builder
@AllArgsConstructor
public class SettlementRequestDto implements Serializable {

    private String transactionId;
    @JsonIgnore
    private String transactionReference;
    @JsonIgnore
    private BigDecimal amountPaid;
    @JsonIgnore
    private ZonedDateTime paymentDate;

    public SettlementRequestDto() {
    }

    @Override
    public String toString() {
        return "SettlementRequestDto{" +
                "transactionId='" + transactionId + '\'' +
                ", transactionReference='" + transactionReference + '\'' +
                ", amountPaid=" + amountPaid +
                ", paymentDate=" + paymentDate +
                '}';
    }
}
