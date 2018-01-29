package com.cwg.egaming.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 1/24/18
 */
@Data
@Builder
@AllArgsConstructor
public class ColumnModel implements Serializable {

    private String header;
    private String value;

    public ColumnModel() {
    }


}
