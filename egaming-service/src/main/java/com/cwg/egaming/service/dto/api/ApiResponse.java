package com.cwg.egaming.service.dto.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.springframework.http.ResponseEntity;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  14:43 PM
 * -------------------------------------------------------------
 */
@Data
@Builder
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse {

	//    private HttpStatus status;
	private int statusCode = 0;
	private boolean requestSuccessful = false;
	private ApiSuccess apiSuccess;// = new ApiSuccess();
	private double executionTime = 0;
	private ApiErrors apiErrors;
	private ApiWarnings apiWarnings;

	private String requestedCommand = "";

	private ResponseEntity<?> responseEntity;

	public ApiResponse(){}


}
