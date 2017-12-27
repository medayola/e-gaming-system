package com.cwg.egaming.service.dto;

import com.cwg.egaming.domain.dto.ApplicationFormDto;
import com.cwg.egaming.domain.dto.FormDataDto;
import com.cwg.egaming.domain.dto.PolicyTypeDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Map;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 12/11/17
 */

@Data
@Builder
@AllArgsConstructor
public class DemandNoticeDto implements Serializable {

    private String businessName;
    private String address;
    private String phone;
    private String mobile;
    private String email;
    private String yearOfBilling;
    private String customerReferenceNumber;
    private String billIssueDate;
    private String billNumber;
    private String code;
    private ApplicationFormDto applicationFormDto;
    private PolicyTypeDto policyTypeDto;
    private FormDataDto formDataDto;
    private BigDecimal totalAmount;
    private Map<String,Object> lineItems;

    public DemandNoticeDto() { }

    @Override
    public String toString() {
        return "DemandNoticeDto{" +
                "businessName='" + businessName + '\'' +
                ", address='" + address + '\'' +
                ", phone='" + phone + '\'' +
                ", mobile='" + mobile + '\'' +
                ", email='" + email + '\'' +
                ", yearOfBilling='" + yearOfBilling + '\'' +
                ", customerReferenceNumber='" + customerReferenceNumber + '\'' +
                ", billIssueDate='" + billIssueDate + '\'' +
                ", billNumber='" + billNumber + '\'' +
                ", code='" + code + '\'' +
                ", policyTypeDto=" + policyTypeDto +
                ", totalAmount=" + totalAmount +
                ", lineItems=" + lineItems +
                '}';
    }
}
