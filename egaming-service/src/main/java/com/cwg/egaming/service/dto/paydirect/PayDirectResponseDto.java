package com.cwg.egaming.service.dto.paydirect;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author .: Owolabi Babalola Joseph
 * @email ..: babs.owolabi@gmail.com, owolabi.babalola@cwg-plc.com
 * @created : 10/25/17 2:36 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PayDirectResponseDto implements Serializable{

    private String requestSuccessful;

    private String executionTime;

    private ApiErrors apiErrors;

    private ResponseEntity responseEntity;

    private ApiWarnings apiWarnings;

    private ApiSuccess apiSuccess;

    private String requestedCommand;

}
