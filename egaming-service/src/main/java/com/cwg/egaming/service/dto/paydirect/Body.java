package com.cwg.egaming.service.dto.paydirect;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author .: Owolabi Babalola Joseph
 * @email ..: babs.owolabi@gmail.com, owolabi.babalola@cwg-plc.com
 * @created : 10/25/17 3:01 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Body implements Serializable {

    private String responseMessage;

    private String lastName;

    private String serviceNumber;

    private String responseCode;

    private String email;

    private String custReferenceNumber;

    private String firstName;


}
