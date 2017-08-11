package com.cwg.egaming.service.dto;

import com.cwg.egaming.domain.dto.AttachmentDto;
import com.cwg.egaming.domain.dto.PolicyTypeDto;
import com.cwg.egaming.domain.dto.SystemAttachmentDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author: Fatimah Alayaki
 * @email: medayola@gmail.com, fatimah.alayaki@cwg-plc.com
 * @createdDate: 5/26/2017
 */


@Data
@Builder
@AllArgsConstructor
public class CustomAttachmentDto implements Serializable {

    private PolicyTypeDto policyTypeDto;
    private SystemAttachmentDto systemAttachmentDto;
    private AttachmentDto attachmentDto;
    // Serves as a utility for uploaded files
    private String fileName;

    public CustomAttachmentDto() {
    }

    @Override
    public String toString() {
        return "CustomAttachmentDto{" +
                "policyTypeDto=" + policyTypeDto +
                ", systemAttachmentDto=" + systemAttachmentDto +
                ", attachmentDto=" + attachmentDto +
                '}';
    }
}

