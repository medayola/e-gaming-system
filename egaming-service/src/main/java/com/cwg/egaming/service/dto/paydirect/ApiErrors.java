package com.cwg.egaming.service.dto.paydirect;

import com.cwg.egaming.service.dto.api.ApiError;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author .: Owolabi Babalola Joseph
 * @email ..: babs.owolabi@gmail.com, owolabi.babalola@cwg-plc.com
 * @created : 10/25/17 3:02 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApiErrors implements Serializable{

    private List<ApiError> apiErrorList;

    private String errorCount;
}
