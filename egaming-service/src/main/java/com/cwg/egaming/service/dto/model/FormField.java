package com.cwg.egaming.service.dto.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author Josiah Adetayo
 * @Email j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created November 11/24/2016 12:19 AM
 */
@Data
@Builder
@AllArgsConstructor
public class FormField implements Serializable {

    private String name;
    private String type;
    private String value;

}
