package com.cwg.egaming.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 7/16/17
 */
@Data
@Builder
@AllArgsConstructor
public class FeeBuilderDto implements Serializable{

    private String strategyName;
    private BigDecimal actualValue;
    private long additionalValue;
    private String selectedFormLabel;
    private String strategyExpression;

    public FeeBuilderDto() {
    }

    @Override
    public String toString() {
        return "FeeBuilderDto{" +
                "strategyName='" + strategyName + '\'' +
                ", actualValue=" + actualValue +
                ", additionalValue=" + additionalValue +
                ", selectedFormLabel='" + selectedFormLabel + '\'' +
                ", strategyExpression='" + strategyExpression + '\'' +
                '}';
    }
}
