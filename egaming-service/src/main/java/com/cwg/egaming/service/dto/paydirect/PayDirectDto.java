package com.cwg.egaming.service.dto.paydirect;

import com.cwg.egaming.service.dto.model.AbstractPayloadDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author .: Owolabi Babalola Joseph
 * @email ..: babs.owolabi@gmail.com, owolabi.babalola@cwg-plc.com
 * @created : 10/24/17 3:32 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PayDirectDto implements Serializable{

    private static final Long serialVersiuonUID= 1L;

    private String lastName;

    private String paymentDate;

    private String channelName;

    private String hash;

    private String location;

    private String paymentMethodName;

    private String dateExpired;

    private String clientId;

    private BigDecimal amount;

    private String serviceNumber;

    private String email;

    private String description;

    private String firstName;

    private String dateBooked;

    private String itemCode;

    @Override
    public String toString() {
        return "PayDirectDto{" +
                ", lastName='" + lastName + '\'' +
                ", paymentDate=" + paymentDate +
                ", channelName=" + channelName +
                ", hash=" + hash +
                ", dateExpired='" + dateExpired + '\'' +
                ", clientId='" + clientId + '\'' +
                ", amount='" + amount + '\'' +
                ", serviceNumber='" + serviceNumber + '\'' +
                ", email='" + email + '\'' +
                ", location='" + location + '\'' +
                ", description='" + description + '\'' +
                ", firstName='" + firstName + '\'' +
                ", itemCode='" + itemCode + '\'' +
                ", dateBooked='" + dateBooked + '\'' +
                ", paymentMethodName='" + paymentMethodName + '\'' +
                '}';
    }
}
