package com.cwg.egaming.service.dto.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Author Josiah Adetayo
 * @Email j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created November 11/22/2016 12:15 AM
 */
@Data
@Builder
@AllArgsConstructor
public class AbstractPayloadDto implements Serializable{

    //Common Properties
    private String paymentProcessorType;
    private String transactionId;
    private BigDecimal amount;
    private String callbackURL;
    private String currencyCode;
    private String macKey;
    private String extras;
    private String clientId;
    private String channelName;
    private String clientSecret;
    // More Specific Attribute
    private String productId;
    private String payerName; // This can also substitute with other attribute that are not captured i.e product description
    private String payerEmail;
    private String payerPhone;
    private String payerAddress;
    private String itemCode;
    private String paymentType;
    private String payerDescription;

    public AbstractPayloadDto() {
    }

    @Override
    public String toString() {
        return "AbstractPayloadDto{" +
                "paymentProcessorType='" + paymentProcessorType + '\'' +
                ", transactionId='" + transactionId + '\'' +
                ", amount=" + amount +
                ", callbackURL='" + callbackURL + '\'' +
                ", currencyCode='" + currencyCode + '\'' +
                ", payerName='" + payerName + '\'' +
                ", payerEmail='" + payerEmail + '\'' +
                ", payerPhone='" + payerPhone + '\'' +
                ", payerAddress='" + payerAddress + '\'' +
                ", payerDescription='" + payerDescription + '\'' +
                ", channelName='" + channelName + '\'' +
                ", itemCode='" + itemCode + '\'' +
                ", paymentType='" + paymentType + '\'' +
                '}';
    }
}
