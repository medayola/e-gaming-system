package com.cwg.egaming.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 7/17/17
 */
@Data
@Builder
@AllArgsConstructor
public class PremiumDetailsDto implements Serializable {
    private static final long serialVersion = -20393333333l;

    private String productNo;
    private String productType;
    private int duration;
    private BigDecimal amount;
    private LocalDate expiryDate;
    private Date productionDate;

    public PremiumDetailsDto() {
    }


    @Override
    public String toString() {
        return "PremiumDetailsDto{" +
                "productNo='" + productNo + '\'' +
                ", productType='" + productType + '\'' +
                ", duration=" + duration +
                ", amount=" + amount +
                ", expiryDate=" + expiryDate +
                ", productionDate=" + productionDate +
                '}';
    }
}
