package com.cwg.egaming.service.util;

import com.cwg.egaming.domain.util.AppUtil;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.dto.api.*;
import com.cwg.egaming.service.dto.service.*;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.provider.OAuth2Authentication;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: September 12, 2016  10:11 AM
 * -------------------------------------------------------------
 * <p>
 * Housing utility methods used in the API controllers, RestApiErrorHandler
 */
@Component
@Data
public class ApiUtil {


	private static final Logger LOGGER = LoggerFactory.getLogger(ApiUtil.class);

	private List<ApiError> apiErrorsList;

	private List<ApiWarning> apiWarningsList;

	private ApiWarnings apiWarnings;

	private ApiErrors apiErrors;

	private long startTime = 0;

	@Inject
	private LoggerUtil loggerUtil;

	@Inject
	private HttpServletRequest request;

	StopWatch watch;

	@PostConstruct
	private void init() {
		LOGGER.debug("inside init");
		apiErrorsList = new ArrayList<>();
		apiWarningsList = new ArrayList<>();

		apiErrors = new ApiErrors();
		apiWarnings = new ApiWarnings();
		LOGGER.debug("leaving init");
	}

	public void logRouteStarted() {
		LOGGER.info("*********************** " + getRouteID() + " - STARTED ******************************");
		LOGGER.info("\n\n******************************************************************************************" +
				"**********************************************************************************************************");
	}

	public void logRouteEnded() {
		LOGGER.info("\n\n******************************************************************************************" +
				"**********************************************************************************************************");
		LOGGER.info("*********************** " + getRouteID() + " - ENDED ******************************\n\n");
	}


	public ApiResponse arrangeInitialResponse(int statusCode) {

		logRouteStarted();

		watch = new StopWatch();
		watch.start();

		startTime = System.nanoTime();

		ApiResponse apiResponse = new ApiResponse();
		apiResponse.setRequestedCommand(request.getServletPath());
		apiResponse.setStatusCode(statusCode);


		this.apiErrorsList = new ArrayList<>();
		this.apiWarningsList = new ArrayList<>();

		this.apiErrors = new ApiErrors();
		this.apiWarnings = new ApiWarnings();

		return apiResponse;
	}

	@Deprecated
	public ApiResponse arrangeSuccessResponse(ApiResponse apiResponse) {

		ApiSuccess apiSuccess = new ApiSuccess("0", "request was successful");
		apiResponse.setRequestSuccessful(true);
		apiResponse.setApiSuccess(apiSuccess);

		return apiResponse;
	}

	public ApiResponse arrangeSuccessResponse(ApiResponse apiResponse, ServiceResponse sr) {

		if (sr == null) return arrangeSuccessResponse(apiResponse);

		ApiSuccess apiSuccess = new ApiSuccess(sr.getServiceSuccess().getCode(), sr.getServiceSuccess().getMessage());
		apiResponse.setRequestSuccessful(true);
		apiResponse.setApiSuccess(apiSuccess);
		return apiResponse;
	}


	private ApiErrors convertServiceErrorsToApiErrors(ServiceErrors serviceErrors) {

		final List<ServiceError> serviceErrorList = serviceErrors.getServiceErrorList();

		final List<ApiError> apiErrorsList = serviceErrorList.stream().map(
				serviceError -> convertServiceErrorToApiError(serviceError)
		).collect(Collectors.toList());

		ApiErrors apiErrors = new ApiErrors(apiErrorsList.size(), apiErrorsList);

		return apiErrors;
	}

	private ApiError convertServiceErrorToApiError(ServiceError serviceError) {
		ApiError apiError = new ApiError(serviceError.getErrorCode(), serviceError.getDeveloperMessage());
		return apiError;
	}

	private ApiWarnings convertServiceWarningsToApiWarnings(ServiceWarnings serviceWarnings) {

		final List<ServiceWarning> serviceWarningList = serviceWarnings.getServiceWarningList();

		final List<ApiWarning> apiWarningList = serviceWarningList.stream().map(
				serviceError -> convertServiceWarningToApiWarning(serviceError)
		).collect(Collectors.toList());

		ApiWarnings apiWarnings = new ApiWarnings(apiWarningList.size(), apiWarningList);

		return apiWarnings;
	}


	private ApiWarning convertServiceWarningToApiWarning(ServiceWarning serviceWarning) {
		ApiWarning apiWarning = new ApiWarning(serviceWarning.getCode(), serviceWarning.getInternalMessage());
		return apiWarning;
	}

	public ApiResponse prepareFinalResponse(ApiResponse apiResponse, ServiceResponse serviceResponse) {

		ApiErrors apiErrors1 = convertServiceErrorsToApiErrors(serviceResponse.getServiceErrors());
		ApiWarnings apiWarnings1 = convertServiceWarningsToApiWarnings(serviceResponse.getServiceWarnings());

		apiResponse.setApiErrors(apiErrors1);
		apiResponse.setApiWarnings(apiWarnings1);

		return apiResponse;
	}


	@Deprecated
	public ApiResponse prepareFinalResponse(ApiResponse apiResponse, final List<ApiError> apiErrorsList,
	                                        final List<ApiWarning> apiWarningsList) {

		ApiErrors apiErrors1 = new ApiErrors(apiErrorsList.size(), apiErrorsList);
		ApiWarnings apiWarnings1 = new ApiWarnings(apiWarningsList.size(), apiWarningsList);

		apiResponse.setApiErrors(apiErrors1);
		apiResponse.setApiWarnings(apiWarnings1);


		return apiResponse;
	}

	public ApiResponse arrangeFinalResponse(ApiResponse apiResponse, final List<ApiError> apiErrorsList,
	                                        final List<ApiWarning> apiWarningsList) {

		apiResponse = prepareFinalResponse(apiResponse, apiErrorsList, apiWarningsList);

		watch.stop();
		loggerUtil.logDataDebugNotPretty(watch.prettyPrint());

//		apiResponse.setExecutionTime((watch.getTotalTimeMillis()));

		apiResponse.setExecutionTime((Double.valueOf(System.nanoTime() - startTime) / 1000000000));

		//wiretap here to log this in another thread.
		loggerUtil.logData(apiResponse);
		logRouteEnded();
		return apiResponse;
	}


	public String getRouteID() {
		return request.getServletPath() + " " + request.getMethod();
	}


	public ApiResponse entityList(Collection collection, ApiResponse apiResponse) {

		if (collection.isEmpty()) {
			apiResponse.setRequestSuccessful(false);

			LOGGER.error("List is Empty");
			apiErrorsList.add(new ApiError(null, "list is empty"));

		} else {

			apiResponse = arrangeSuccessResponse(apiResponse);

			ResponseEntity<?> responseEntity =
					new ResponseEntity<>(collection,
							HttpStatus.valueOf(apiResponse.getStatusCode()));
			apiResponse.setResponseEntity(responseEntity);
		}
		return apiResponse;
	}

	public ApiResponse entityList(Page collection, ApiResponse apiResponse) {

		if (!collection.hasContent()) {
			apiResponse.setRequestSuccessful(false);

			LOGGER.error("List is Empty");
			apiErrorsList.add(new ApiError(null, "list is empty"));

		} else {

			apiResponse = arrangeSuccessResponse(apiResponse);

			ResponseEntity<?> responseEntity =
					new ResponseEntity<>(collection,
							HttpStatus.valueOf(apiResponse.getStatusCode()));
			apiResponse.setResponseEntity(responseEntity);
		}
		return apiResponse;
	}

	/**
	 * This is an override so that task-as-tasker wont return list is empty error
	 *
	 * @param collection
	 * @param apiResponse
	 * @return
	 */
	public ApiResponse entityListIgnoreEmpty(Page collection, ApiResponse apiResponse) {


		apiResponse = arrangeSuccessResponse(apiResponse);

		ResponseEntity<?> responseEntity =
				new ResponseEntity<>(collection,
						HttpStatus.valueOf(apiResponse.getStatusCode()));
		apiResponse.setResponseEntity(responseEntity);
		return apiResponse;
	}


	public CurrentAppUserDto getCurrentUserPrincipalFromOauth2() {

		LOGGER.debug("XCurrentAppUserDto getCurrentUserPrincipalFromOauth2");

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		final UsernamePasswordAuthenticationToken userAuthentication =
				(UsernamePasswordAuthenticationToken) ((OAuth2Authentication) authentication).getUserAuthentication();

		final Map<String, Object> map = (Map<String, Object>) userAuthentication.getDetails();
		LOGGER.debug("userAuthentication.getDetails() {}", map);

		LinkedHashMap lhMap = (LinkedHashMap) map.get("principal");
		LOGGER.debug("lhMap {}", lhMap);

		String username = (!AppUtil.INSTANCE.stringIsNullOrEmpty((String) lhMap.get("username"))) ? (String) lhMap.get("username") : "";
		String password = (!AppUtil.INSTANCE.stringIsNullOrEmpty((String) lhMap.get("password"))) ? (String) lhMap.get("password") : "";

		boolean enabled = (boolean) lhMap.get("enabled");
		boolean accountNonExpired = (boolean) lhMap.get("accountNonExpired");
		boolean credentialsNonExpired = (boolean) lhMap.get("credentialsNonExpired");
		boolean accountNonLocked = (boolean) lhMap.get("accountNonLocked");

		final List<GrantedAuthority> authorities = (List<GrantedAuthority>) lhMap.get("authorities");
//        LOGGER.debug("authorities {}", authorities);

		String firstName = (String) lhMap.get("firstName");
		String lastName = (String) lhMap.get("lastName");
		String otherName = (String) lhMap.get("otherName");
		String groupId = (String) lhMap.get("groupId");
		String groupName = (String) lhMap.get("groupName");

		String imei = (String) lhMap.get("imei");

		boolean imeiChanged = (boolean) lhMap.get("imeiChanged");

		String customSessionId = (!AppUtil.INSTANCE.stringIsNullOrEmpty((String) lhMap.get("customSessionId"))) ? (String) lhMap.get("customSessionId") : "";
		String currentUserId = (String) lhMap.get("currentUserId");

		String twoLetterCountryCode = (!AppUtil.INSTANCE.stringIsNullOrEmpty((String) lhMap.get("twoLetterCountryCode"))) ? (String) lhMap.get("twoLetterCountryCode") : "";
		String phoneNumber = (!AppUtil.INSTANCE.stringIsNullOrEmpty((String) lhMap.get("phoneNumber"))) ? (String) lhMap.get("phoneNumber") : "";

		String locale = (!AppUtil.INSTANCE.stringIsNullOrEmpty((String) lhMap.get("locale"))) ? (String) lhMap.get("locale") : "";

		List<String> internationalPhoneNumberWithDialingCodeList = (List<String>) lhMap.get("internationalPhoneNumberWithDialingCodeList");


		/*ZonedDateTime lastLoginTime = ZonedDateTime.now();
		LOGGER.debug("lastLoginTime {}", lastLoginTime);
		LOGGER.debug("appUser.getId() {}", appUser.getId());

		List<AppUserLoginHistory> appUserLoginHistories
				= (List<AppUserLoginHistory>) xUserService
				.findByAppUserIdAndLoginSuccessful(appUser.getId());

		LOGGER.debug("appUserLoginHistories {}", appUserLoginHistories.isEmpty());
		LOGGER.debug("appUserLoginHistories {}", appUserLoginHistories.size());

		if (!appUserLoginHistories.isEmpty()) {
			final Optional<AppUserLoginHistory> appUserLoginHistoryOptional
					= appUserLoginHistories.stream().findFirst();

			if (appUserLoginHistoryOptional.isPresent()) {
				final ZonedDateTime loginTime = appUserLoginHistoryOptional.get().getLoginTime();
				lastLoginTime = loginTime;
			}
		}*/


		CurrentAppUserDto xCurrentAppUserDto = new CurrentAppUserDto(
				username, password,
				enabled, accountNonExpired,
				credentialsNonExpired, accountNonLocked,
				AuthorityUtils.NO_AUTHORITIES,
				firstName, lastName,
				otherName, groupId, groupName,
				imei, imeiChanged,
				customSessionId, currentUserId,
				twoLetterCountryCode, phoneNumber,
				internationalPhoneNumberWithDialingCodeList,
				locale, null
		);

		LOGGER.debug("xCurrentAppUserDto {}", xCurrentAppUserDto);

		return xCurrentAppUserDto;
	}
}
