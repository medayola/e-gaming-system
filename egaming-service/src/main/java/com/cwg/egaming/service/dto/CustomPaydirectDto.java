package com.cwg.egaming.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author .: Owolabi Babalola Joseph
 * @email ..: babs.owolabi@gmail.com, owolabi.babalola@cwg-plc.com
 * @created : 10/27/17 8:52 AM
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomPaydirectDto {

    private String channelName;
    private String dateBooked;
    private String paymentMethodName;
    private String dateExpired;
    private String itemCode;
    private String paymentDate;

    @Override
    public String toString() {
        return "CustomPaydirectDto{" +
                "channelName='" + channelName + '\'' +
                ", dateBooked='" + dateBooked + '\'' +
                ", paymentMethodName='" + paymentMethodName + '\'' +
                ", dateExpired='" + dateExpired + '\'' +
                ", dateExpired='" + dateExpired + '\'' +
                ", paymentDate='" + paymentDate + '\'' +
                '}';
    }
}
