package com.cwg.egaming.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * Created by Abiodun.Ayeola on 7/4/2017.
 */
@Data
@Builder
@AllArgsConstructor
public class PolicyDetails implements Serializable {
    private static final long serialVersionUID = 6026849258123878380L;

    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String policyName;
    private String companyAddress;
    private String policyCartCode;
    private String selectedPolicyId;
    private BigDecimal policyAmount;
    private String username;
    private String password;
    private String loginError;
    private long quantity;
    private List<FormGroup> formGroups; // Contains the User Form entries

    public PolicyDetails() {
    }

    @Override
    public String toString() {
        return "PolicyDetails{" +
                "firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", policyName='" + policyName + '\'' +
                ", companyAddress='" + companyAddress + '\'' +
                ", policyCartCode='" + policyCartCode + '\'' +
                ", selectedPolicyId='" + selectedPolicyId + '\'' +
                ", policyAmount=" + policyAmount +
                ", username='" + username + '\'' +
                ", password='" + password + '\'' +
                ", loginError='" + loginError + '\'' +
                ", formGroups=" + formGroups +
                '}';
    }
}
