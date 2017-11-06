package com.cwg.egaming.service.dto;

import com.cwg.egaming.domain.dto.DocumentDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 9/19/17
 */

@Data
@Builder
@AllArgsConstructor
public class DocumentSearchResultDto implements Serializable {

    private static final long serialVerionID = 293949444443L;

    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private DocumentDto documentDto;

    public DocumentSearchResultDto(){}


}
