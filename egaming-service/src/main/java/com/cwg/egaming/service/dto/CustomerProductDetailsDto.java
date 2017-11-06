package com.cwg.egaming.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 7/12/17
 */
@Data
@Builder
@AllArgsConstructor
public class CustomerProductDetailsDto implements Serializable {

    private static final long serialVersionId = 10292992929292L;

    private CustomerDetailDto customerDetails;
    private ProductDetailDto productDetails;
    private CustomPaydirectDto customPaydirectDto;

    public CustomerProductDetailsDto() {
    }

    @Override
    public String toString() {
        return "CustomerProductDetailsDto{" +
                "customerDetails=" + customerDetails +
                ", productDetails=" + productDetails +
                '}';
    }
}
