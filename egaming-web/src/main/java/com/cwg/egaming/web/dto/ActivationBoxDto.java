package com.cwg.egaming.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Date: 4/25/18
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ActivationBoxDto implements Serializable {

    private String id;
    private Integer integerValue;
    private BigDecimal decimalValue;

}
