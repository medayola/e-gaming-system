package com.cwg.egaming.service.dto;

import com.cwg.egaming.domain.dto.ApplicationFormDto;
import com.cwg.egaming.domain.dto.DocumentHolderDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.ZonedDateTime;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 9/20/17
 */

@Data
@Builder
@AllArgsConstructor
public class CustomApplicationDto implements Serializable{

    private ApplicationFormDto applicationFormDto;
    private DocumentHolderDto documentHolderDto;
    // Applicant Details
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String address;
    private ZonedDateTime applicationDate;
    private String  applicationStatus;
    // Company name/logo
    private String companyName;
    private String logo;
    private boolean paymentStatus;
    private BigDecimal amountPaid;
    private BigDecimal applicationAmount;
    private ZonedDateTime paymentDate;

    public CustomApplicationDto(){}

    @Override
    public String toString() {
        return "CustomApplicationDto{" +
                "applicationFormDto=" + applicationFormDto +
                ", documentHolderDto=" + documentHolderDto +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", address='" + address + '\'' +
                ", applicationDate=" + applicationDate +
                ", applicationStatus='" + applicationStatus + '\'' +
                ", companyName='" + companyName + '\'' +
                ", logo='" + logo + '\'' +
                ", paymentStatus=" + paymentStatus +
                ", amountPaid=" + amountPaid +
                '}';
    }
}
