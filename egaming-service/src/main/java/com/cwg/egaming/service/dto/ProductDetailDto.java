package com.cwg.egaming.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 7/12/17
 */
@Data
@Builder
@AllArgsConstructor
public class ProductDetailDto implements Serializable {

    private String productName;
    private String productDescription;
    private String productCode;
    private String productId;
    private BigDecimal productPrice;

    public ProductDetailDto() {
    }

    @Override
    public String toString() {
        return "ProductDetailDto{" +
                "productName='" + productName + '\'' +
                ", productDescription='" + productDescription + '\'' +
                ", productCode='" + productCode + '\'' +
                ", productId='" + productId + '\'' +
                ", productPrice=" + productPrice +
                '}';
    }
}
