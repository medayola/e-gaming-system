package com.cwg.egaming.service.dto;

import com.cwg.egaming.domain.FormData;
import com.cwg.egaming.domain.dto.FormElementDefinitionDto;
import com.cwg.egaming.domain.dto.PolicyTypeDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 7/5/17
 */
@Data
@Builder
@AllArgsConstructor
public class CustomFormDto implements Serializable {

    private FormElementDefinitionDto formElementDefinitionDto;
    private PolicyTypeDto policyTypeDto;
    private FormData formData;
    private boolean defaultTemplate;

    public CustomFormDto() {
    }

    @Override
    public String toString() {
        return "CustomFormDto{" +
                "formElementDefinitionDto=" + formElementDefinitionDto +
                ", policyTypeDto=" + policyTypeDto +
                ", formData=" + formData +
                ", isTemplateDefault=" + defaultTemplate +
                '}';
    }
}
