package com.cwg.egaming.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 11/2/17
 */

@Builder
@Data
@AllArgsConstructor
public class PaymentUpdateRequestDto implements Serializable {

//    private static final long serialVersionId = -29300000l;

    private String transactionId;
    private String paymentReference;
    private BigDecimal amount;
    private LocalDate paymentDate;
    private String paymentDescription;
    private String clientId;
    private LocalDate settlementDate;
    private String paymentMethod;
    private String customerName;
    private String paymentLogId;
    private String bankName;
    private String branchName;
    private String customerReference;
    private boolean isReversed;

    public PaymentUpdateRequestDto(){}

    @Override
    public String toString() {
        return "PaymentUpdateRequestDto{" +
                "transactionId='" + transactionId + '\'' +
                ", paymentReference='" + paymentReference + '\'' +
                ", amount=" + amount +
                ", paymentDate=" + paymentDate +
                ", paymentDescription='" + paymentDescription + '\'' +
                ", clientId='" + clientId + '\'' +
                ", settlementDate=" + settlementDate +
                ", paymentMethod='" + paymentMethod + '\'' +
                ", customerName='" + customerName + '\'' +
                ", paymentLogId='" + paymentLogId + '\'' +
                ", bankName='" + bankName + '\'' +
                ", branchName='" + branchName + '\'' +
                ", customerReference='" + customerReference + '\'' +
                ", isReversed=" + isReversed +
                '}';
    }
}
