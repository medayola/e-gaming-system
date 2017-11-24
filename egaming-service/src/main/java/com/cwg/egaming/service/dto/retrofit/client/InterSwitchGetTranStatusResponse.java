package com.cwg.egaming.service.dto.retrofit.client;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 11/24/17
 */
@Data
public class InterSwitchGetTranStatusResponse implements Serializable {

    @JsonProperty(value = "Amount")
    private double Amount;

    @JsonProperty(value = "CardNumber")
    private String CardNumber;

    @JsonProperty(value = "MerchantReference")
    private String MerchantReference;

    @JsonProperty(value = "PaymentReference")
    private String PaymentReference;
    @JsonProperty(value = "RetrievalReferenceNumber")
    private String RetrievalReferenceNumber;
    @JsonProperty(value = "LeadBankCbnCode")
    private String LeadBankCbnCode;
    @JsonProperty(value = "LeadBankName")
    private String LeadBankName;
    @JsonProperty(value = "SplitAccounts")
    private String[] SplitAccounts;
    @JsonProperty(value = "TransactionDate")
    private String TransactionDate;
    @JsonProperty(value = "ResponseCode")
    private String ResponseCode;
    @JsonProperty(value = "ResponseDescription")
    private String ResponseDescription;
}
