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
public class ApiSuccess implements Serializable{

    private String message;

    private String code;

}
