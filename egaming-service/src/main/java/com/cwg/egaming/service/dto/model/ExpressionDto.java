package com.cwg.egaming.service.dto.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 7/25/17
 */
@Data
@Builder
@AllArgsConstructor
public class ExpressionDto implements Serializable {
    private static final long serialVersionID = 129393948484L;

    private String operand;
    private String operator;
    private String value;

    public ExpressionDto() {
    }

    public String composeExpression() { return (operand + " " + operator + " " + value); }

    @Override
    public String toString() {
        return "ExpressionDto{" +
                "operand='" + operand + '\'' +
                ", operator='" + operator + '\'' +
                ", value='" + value + '\'' +
                '}';
    }
}
