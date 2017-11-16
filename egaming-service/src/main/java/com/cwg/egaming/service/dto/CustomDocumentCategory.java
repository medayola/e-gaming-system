package com.cwg.egaming.service.dto;

import com.cwg.egaming.domain.dto.PolicyTypeDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;
import java.util.List;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 11/16/17
 */

@Data
@Builder
@AllArgsConstructor
public class CustomDocumentCategory implements Serializable {

    private static final Logger LOGGER = LoggerFactory.getLogger(CustomDocumentCategory.class);

    private String id;
    private String name;
    private List<PolicyTypeDto> policyTypeDtoList;

    public CustomDocumentCategory() {
    }

    @Override
    public String toString() {
        return "CustomDocumentCategory{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", policyTypeDtoList=" + policyTypeDtoList +
                '}';
    }
}
