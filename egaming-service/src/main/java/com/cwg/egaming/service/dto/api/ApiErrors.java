package com.cwg.egaming.service.dto.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  14:43 PM
 * -------------------------------------------------------------
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiErrors {
	private int errorCount;
	private List<ApiError> apiErrorList = new ArrayList<>();

	public ApiErrors() {
	}

	public ApiErrors(int errorCount, List<ApiError> apiErrorList) {
		this.errorCount = errorCount;
		this.apiErrorList = apiErrorList;
	}
}
