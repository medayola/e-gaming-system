package com.cwg.egaming.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 7/17/17
 */
@Data
@Builder
@AllArgsConstructor
public class ReceiptDto implements Serializable {
    private static final long serialVersion = 394049494882l;

    private String receiptNo;
    private ZonedDateTime receiptDate;
    private String recipientName;
    private String recipientAddress;
    private String recipientPhone;
    private String recipientEmail;
    private BigDecimal totalAmount;
    private BigDecimal subTotalAmount;
    private BigDecimal charges;
    private List<PremiumDetailsDto> premiumDetailsDtoList;

    public ReceiptDto() {
    }

    @Override
    public String toString() {
        return "ReceiptDto{" +
                "receiptNo='" + receiptNo + '\'' +
                ", receiptDate=" + receiptDate +
                ", recipientName='" + recipientName + '\'' +
                ", recipientAddress='" + recipientAddress + '\'' +
                ", recipientPhone='" + recipientPhone + '\'' +
                ", recipientEmail='" + recipientEmail + '\'' +
                ", totalAmount=" + totalAmount +
                ", subTotalAmount=" + subTotalAmount +
                ", charges=" + charges +
                ", premiumDetailsDtoList=" + premiumDetailsDtoList +
                '}';
    }
}
