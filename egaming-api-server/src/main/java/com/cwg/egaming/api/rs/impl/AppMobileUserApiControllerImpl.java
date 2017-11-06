package com.cwg.egaming.api.rs.impl;/*package com.cwg.cip.api.rs.impl;


import com.cwg.cip.api.rs.ApiBaseController;
import com.cwg.cip.api.rs.AppMobileUserApiController;
import com.cwg.cip.service.dto.api.ApiResponse;
import com.cwg.cip.service.dto.service.ServiceResponse;
import com.cwg.cip.service.exception.CustomIllegalArgumentException;
import com.cwg.cip.service.exception.ModelNotFoundException;
import com.cwg.cip.service.util.ApiUtil;
import com.cwg.cip.service.util.ServiceConstant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.inject.Inject;
import javax.validation.constraints.Size;

import static org.springframework.http.HttpStatus.OK;*/

/**
 * author   : Clement Nosariemen Ojo
 * email    : clement.ojo@live.com, clement.ojo@cwlgroup.com
 * date     : September 24, 2016  7:17 PM
 * -------------------------------------------------------------
 */
/*@RestController
@Validated
@RequestMapping(ApiBaseController.API_PATH)
@PreAuthorize("hasAuthority('MOBILE_USER')")
public class AppMobileUserApiControllerImpl implements AppMobileUserApiController {

	private static final Logger LOGGER = LoggerFactory.getLogger(AppMobileUserApiControllerImpl.class);

	//@formatter:off
	@Inject private ServiceFacade serviceFacade;
	//@formatter:on

	@Inject
	private ApiUtil apiUtil;


	@Override
	public ApiResponse requestVerificationCode()
			throws CustomIllegalArgumentException, ModelNotFoundException {

		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(OK.value());
		*//**
		 * for the user to have a code, it means the user is already having an imei & phone number
		 *//*
		final XCurrentAppUserDto currentUserPrincipalFromOauth2 = apiUtil.getCurrentUserPrincipalFromOauth2();

		final ServiceResponse serviceResponse
				= serviceFacade.requestPhoneNosVerificationCode(currentUserPrincipalFromOauth2);

		return finalizeApiResponse(serviceResponse, apiResponse);

	}

	@Override
	public ApiResponse fetchUserDetails(@RequestParam(value = "userId", required = false) String userId)
			throws CustomIllegalArgumentException {

		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(OK.value());

		final XCurrentAppUserDto currentUserPrincipalFromOauth2 = apiUtil.getCurrentUserPrincipalFromOauth2();

		final ServiceResponse serviceResponse = serviceFacade.
				fetchUserDetails(userId, currentUserPrincipalFromOauth2);

		return finalizeApiResponse(serviceResponse, apiResponse);

	}

	@Override
	public ApiResponse linkUser2MobileDevice(
			@Size(min = 30, max = 40, message = "error.registerMobileDeviceRequestDto.mobileDeviceInfoPKey.size")
			@RequestParam(value = "mobileDeviceInfoPKey")
					String mobileDeviceInfoPKey)
			throws CustomIllegalArgumentException, ModelNotFoundException {

		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(OK.value());

		final XCurrentAppUserDto currentUserPrincipalFromOauth2 = apiUtil.getCurrentUserPrincipalFromOauth2();

		final ServiceResponse serviceResponse = serviceFacade.
				linkUser2MobileDevice(mobileDeviceInfoPKey, currentUserPrincipalFromOauth2);

		return finalizeApiResponse(serviceResponse, apiResponse);

	}


	//    @PreAuthorize("#oauth2.hasScope('read')")//changing this from readx to read from readx works well
//    @PreAuthorize("#oauth2.clientHasRole('API_CLIENT')")
//    @PreAuthorize("#oauth2.isUser()")
//    @PreAuthorize("#oauth2.isClient()")
//    @PreAuthorize("hasRole('API_CLIENT')")
//    @PreAuthorize("#oauth2.hasScope('read')")
	//@PreAuthorize("#oauth2.isClient()")
//    @PreAuthorize("#oauth2.clientHasRole('API_CLIENT')")
	@Override
	public ApiResponse confirmVerificationCode(@RequestBody CheckCodeRequestDto checkCodeRequestDto)
			throws CustomIllegalArgumentException, ModelNotFoundException {

		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(OK.value());

		final XCurrentAppUserDto currentUserPrincipalFromOauth2 = apiUtil.getCurrentUserPrincipalFromOauth2();

		final ServiceResponse serviceResponse = serviceFacade.
				confirmVerificationCode(checkCodeRequestDto,
						ServiceConstant.RequestCaller.FROM_MOBILE,
						currentUserPrincipalFromOauth2);

		return finalizeApiResponse(serviceResponse, apiResponse);
	}

	@Override
	public ApiResponse verifyUserByUniqueCode(@RequestParam(value = "userUniqueCode") String userUniqueCode)
			throws CustomIllegalArgumentException {
		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(OK.value());

		final XCurrentAppUserDto currentUserPrincipalFromOauth2 = apiUtil.getCurrentUserPrincipalFromOauth2();

		final ServiceResponse serviceResponse = serviceFacade.
				verifyUserByUniqueCode(userUniqueCode, currentUserPrincipalFromOauth2);

		return finalizeApiResponse(serviceResponse, apiResponse);

	}


	@Override
	public ApiResponse updateMobileUserDetails(@RequestBody UserProfileRequestDto requestDto)
			throws CustomIllegalArgumentException, ModelNotFoundException {

		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(OK.value());

		final XCurrentAppUserDto currentUserPrincipalFromOauth2 = apiUtil.getCurrentUserPrincipalFromOauth2();

		final ServiceResponse serviceResponse = serviceFacade.
				updateMobileUserDetails(requestDto, currentUserPrincipalFromOauth2);

		return finalizeApiResponse(serviceResponse, apiResponse);

	}


	@Override
	public ApiResponse createUserIdentificationImage(@RequestParam(value = "userId") String userId,
	                                                 @RequestParam("appIdentificationTypeId")
			                                                 String appIdentificationTypeId,
	                                                 @RequestParam("identificationNo") String identificationNo,
	                                                 @RequestParam("file") MultipartFile file) {

		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(OK.value());

		//TODO - comment the below lines and fix
//        apiResponse = apiFacade.sendUserIdentificationImage(userId, appIdentificationTypeId,
//                identificationNo, file, apiResponse);

		apiResponse = apiUtil.arrangeFinalResponse(apiResponse,
				apiUtil.getApiErrorsList(), apiUtil.getApiWarningsList());
		return apiResponse;
	}

	@Override
	public ApiResponse createAddress() {
		return null;
	}

	@Override
	public ApiResponse getAlreadyReleasedMovies(@RequestBody LatestMovieRequestDto dto, Pageable pageable) {
		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(OK.value());

		final XCurrentAppUserDto currentUserPrincipalFromOauth2 = apiUtil.getCurrentUserPrincipalFromOauth2();

		final ServiceResponse serviceResponse = serviceFacade.getAlreadyReleasedMovies(dto,pageable,
				currentUserPrincipalFromOauth2);

		return finalizeApiResponse(serviceResponse, apiResponse);
	}

	@Override
	public ApiResponse getUpComingMovies(@RequestBody UpComingMovieRequestDto dto, Pageable pageable) {
		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(OK.value());

		final XCurrentAppUserDto currentUserPrincipalFromOauth2 = apiUtil.getCurrentUserPrincipalFromOauth2();

		final ServiceResponse serviceResponse = serviceFacade.getUpComingMovies(dto,pageable,
				currentUserPrincipalFromOauth2);

		return finalizeApiResponse(serviceResponse, apiResponse);
	}

	private ApiResponse finalizeApiResponse(ServiceResponse serviceResponse, ApiResponse apiResponse) {

		ResponseEntity<?> responseEntity =
				new ResponseEntity<>(serviceResponse.getResponseData(),
						HttpStatus.valueOf(apiResponse.getStatusCode()));

		apiResponse = apiUtil.arrangeSuccessResponse(apiResponse, serviceResponse);

		apiResponse.setResponseEntity(responseEntity);

		apiResponse = apiUtil.prepareFinalResponse(apiResponse, serviceResponse);

		apiResponse = apiUtil.arrangeFinalResponse(apiResponse,
				apiUtil.getApiErrorsList(), apiUtil.getApiWarningsList());
		return apiResponse;
	}*/


//}
