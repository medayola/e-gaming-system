package com.cwg.egaming.service.util;

import com.google.gson.Gson;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Map;

/**
 * author   : Clement Nosariemen Ojo
 * email    : clement.ojo@live.com, clement.ojo@cwlgroup.com
 * date     : October 04, 2016  9:01 AM
 * -------------------------------------------------------------
 */
@Service
public class LoggerUtil {

	private static final Logger LOGGER = LoggerFactory.getLogger(LoggerUtil.class);

	private final Gson gson;

	public LoggerUtil(Gson gson) {
		this.gson = gson;
	}

	@Async
	public void logData(Object requestData) {

		LOGGER.debug("raw {}", requestData);
		String s = gson.toJson(requestData);
		LOGGER.debug("pretty as JSON [] -- \n{}\n", s);
	}
	@Async
	public void logDataDebugNotPretty(Object requestData) {
		LOGGER.debug("raw {}", requestData);
	}

	/*@Async
	public void logFinalApiResponse(ApiResponse apiResponse) {

		LOGGER.debug("resp {}", apiResponse);
		String s = gson.toJson(apiResponse);
		LOGGER.debug("Response [] -- \n{}\n", s);
	}*/

	@Async
	public void logAround(ProceedingJoinPoint joinPoint, Signature signature) {

		LOGGER.debug("Enter: {}.{}() with argument[s] = {}", signature.getDeclaringTypeName(),
				signature.getName(), Arrays.toString(joinPoint.getArgs()));
	}

	@Async
	public void logAroundError(ProceedingJoinPoint joinPoint, Signature signature) {

		LOGGER.error("Illegal argument: {} in {}.{}()", Arrays.toString(joinPoint.getArgs()),
				signature.getDeclaringTypeName(), signature.getName());
	}

	@Async
	public void mapLogger(Map<String, Object> map) {
		//*****************************************************
		for (Map.Entry<String, Object> entry : map.entrySet()) {
			String key = entry.getKey();
			//String value = entry.getValue().toString();
			if (entry != null) {
				if (entry.getValue() != null) {
					if (entry.getValue().toString() != null) {
						String value = entry.getValue().toString();
						LOGGER.debug(" key -> {}, value -> {}", key, value);
					} else {
						LOGGER.debug(" key -> {},", key);
					}
				}
			}
			// do stuff
		}//*****************************************************


	}
}
