package com.cwg.egaming.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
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
    private String yearOfBilling;
    private String cutomerReferenceNumber;
    private String billIssueDate;
    private String billNumber;
    private Map<String,Object> lineItems;

    public DemandNoticeDto() { }

    @Override
    public String toString() {
        return "DemandNoticeDto{" +
                "businessName='" + businessName + '\'' +
                ", address='" + address + '\'' +
                ", yearOfBilling='" + yearOfBilling + '\'' +
                ", cutomerReferenceNumber='" + cutomerReferenceNumber + '\'' +
                ", billIssueDate='" + billIssueDate + '\'' +
                ", billNumber='" + billNumber + '\'' +
                ", lineItems=" + lineItems +
                '}';
    }
}
