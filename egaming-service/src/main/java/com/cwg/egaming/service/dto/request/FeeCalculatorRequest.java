package com.cwg.egaming.service.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 7/15/17
 */
@Data
@Builder
@AllArgsConstructor
public class FeeCalculatorRequest implements Serializable{

    private static final long serialVersion = 10673393944L;

    private String label;

    public FeeCalculatorRequest() {
    }

    @Override
    public String toString() {
        return "Fee{" +
                "label='" + label + '\'' +
                '}';
    }
}
