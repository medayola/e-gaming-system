package com.cwg.egaming.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author: Fatimah Alayaki
 * @email: medayola@gmail.com, fatimah.alayaki@cwg-plc.com
 * @createdDate: 7/12/2017
 */

@Data
@Builder
@AllArgsConstructor
public class CustomPaymentDto implements Serializable {
    private static final long serialVersionUID = 6026849258123878384L;

    private String firstName;
    private String lastName;
    private String amount;
    private String policyName;
    private String policyCartCode;
    private String selectedPolicyId;

    @Override
    public String toString() {
        return "paymentdto{" +
                "firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", amount='" + amount + '\'' +
                ", policyName='" + policyName + '\'' +
                ", policyCartCode='" + policyCartCode + '\'' +
                ", selectedPolicyId='" + selectedPolicyId + '\'' +
                '}';
    }
}
