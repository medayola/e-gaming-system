package com.cwg.egaming.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: Olamide Alayaki
 * @Email: medayola@gmail.com, fatimah.alayaki@cwg-plc.com
 * @Created: 5/3/18
 */

@Data
@Builder
@AllArgsConstructor
public class CustomTenderDto implements Serializable {

private CustomApplicationDto customApplicationDto;
private  CustomDocumentCategory customDocumentCategory;


    public CustomTenderDto(){}

    @Override
    public String toString() {
        return "CustomTenderDto{" +
                "customApplicationDto=" + customApplicationDto +
                ", customDocumentCategory=" + customDocumentCategory +
                '}';
    }
}
