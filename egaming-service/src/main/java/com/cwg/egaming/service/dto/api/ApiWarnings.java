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
public class ApiWarnings {
	private int warningCount;
	private List<ApiWarning> apiWarningList = new ArrayList<>();

	public ApiWarnings() {
	}

	public ApiWarnings(int warningCount, List<ApiWarning> apiWarningList) {
		this.warningCount = warningCount;
		this.apiWarningList = apiWarningList;
	}
}
