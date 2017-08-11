package com.cwg.egaming.api.rs.impl;/*
package com.cwg.cip.api.rs.impl;


import com.cwg.cip.api.rs.ApiBaseController;
import com.cwg.cip.api.rs.AppMobileClientApiController;
import com.cwg.cip.service.gen.AppGroupService;
import com.cwg.cip.service.gen.AppGroupUserService;
import com.cwg.cip.service.gen.AppUserDetailService;
import com.cwg.cip.service.gen.AppUserService;
import io.swagger.annotations.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.inject.Inject;
import java.util.List;

import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.OK;

*/
/**
 * author   : Clement Nosariemen Ojo
 * email    : clement.ojo@live.com, clement.ojo@cwlgroup.com
 * date     : September 24, 2016  7:10 PM
 * -------------------------------------------------------------
 *//*

@RestController
@PreAuthorize("#oauth2.hasScope('read')")//only called by a client
@RequestMapping(ApiBaseController.API_PATH)
public class AppMobileClientApiControllerImpl extends ApiBaseController
		implements AppMobileClientApiController {

	private static final Logger LOGGER = LoggerFactory.getLogger(AppMobileClientApiControllerImpl.class);

	//@formatter:off


	@Inject protected ServiceFacade serviceFacade;

	@Inject protected AlertNotificationService alertNotificationService;
	@Inject protected AppCorrespondenceLanguageTypeService appCorrespondenceLanguageTypeService;
	@Inject protected AppCountryService appCountryService;
	@Inject protected AppGroupService appGroupService;
	@Inject protected AppGroupUserService appGroupUserService;
	@Inject protected AppIdentificationTypeService appIdentificationTypeService;
	@Inject protected AppPreferredCurrencyTypeService appPreferredCurrencyTypeService;
	@Inject protected AppUserService appUserService;
	@Inject protected AppUserDetailService appUserDetailService;
	@Inject protected AppUserTitleService appUserTitleService;

	@Inject private ApiUtil apiUtil;
	@Inject private LoggerUtil loggerUtil;
	//@formatter:on

	@Override
	public ApiResponse registerMobileDevice(@RequestBody RegisterMobileDeviceRequestDto requestDto) {
		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(CREATED.value());

		final XCurrentAppUserDto currentUserPrincipalFromOauth2 = apiUtil.getCurrentUserPrincipalFromOauth2();

		final ServiceResponse serviceResponse = serviceFacade.
				registerMobileDevice(requestDto, currentUserPrincipalFromOauth2);

		ResponseEntity<?> responseEntity =
				new ResponseEntity<>(serviceResponse.getResponseData(),
						HttpStatus.valueOf(apiResponse.getStatusCode()));

		apiResponse = apiUtil.arrangeSuccessResponse(apiResponse, serviceResponse);

		apiResponse.setResponseEntity(responseEntity);

		apiResponse = apiUtil.prepareFinalResponse(apiResponse, serviceResponse);


		//apiResponse = apiMobileClientFacade.registerMobileDevice(requestDto, apiResponse);
		return apiResponse;
	}

	@Override
	public ApiResponse appInit() {
		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(OK.value());


		final XCurrentAppUserDto xCurrentAppUserDto = apiUtil.getCurrentUserPrincipalFromOauth2();

		final ServiceResponse serviceResponse = serviceFacade.mobileAppInit(xCurrentAppUserDto);

		ResponseEntity<?> responseEntity =
				new ResponseEntity<>(serviceResponse.getResponseData(),
						HttpStatus.valueOf(apiResponse.getStatusCode()));

		apiResponse = apiUtil.arrangeSuccessResponse(apiResponse, serviceResponse);

		apiResponse.setResponseEntity(responseEntity);

		apiResponse = apiUtil.prepareFinalResponse(apiResponse, serviceResponse);

		//apiResponse = apiMobileClientFacade.mobileAppInit(apiResponse);
		return apiResponse;
	}

	@Override
	public ApiResponse listCountries(Pageable pageable) {
		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(OK.value());
		try {
			final Page<ApiCountryDto> countryDtos = appCountryService.getRepository().findAllApiCountryDto(pageable);

			//Page<ApiCountryDto> countryDtos = apiMobileClientFacade.getApiCountriesDto(pageable);
			apiResponse = apiUtil.entityList(countryDtos, apiResponse);
		} catch (Exception e) {
			e.printStackTrace();
			LOGGER.error("Exception e {}", e);
			apiUtil.getApiErrorsList().add(new ApiError(null, e.getMessage()));
		}
		apiResponse = apiUtil.arrangeFinalResponse(apiResponse, apiUtil.getApiErrorsList(),
				apiUtil.getApiWarningsList());
		return apiResponse;
	}

	@Override
	public ApiResponse listAppPreferredCurrencyTypes(Pageable pageable) {
		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(OK.value());
		try {
			final Page<AppPreferredCurrencyType> appPreferredCurrencyTypes
					= appPreferredCurrencyTypeService.getRepository().findAll(pageable);

			final List<AppPreferredCurrencyTypeDto> appPreferredCurrencyTypeDtos
					= (List<AppPreferredCurrencyTypeDto>)
					appPreferredCurrencyTypeService.entities2DTOs(appPreferredCurrencyTypes.getContent());

			Page<AppPreferredCurrencyTypeDto> dtos =
					new PageImpl<>(appPreferredCurrencyTypeDtos,
							pageable, appPreferredCurrencyTypes.getTotalElements());

			//Page<AppPreferredCurrencyTypeDto> dtos = apiMobileClientFacade.getPreferredCurrencyTypes(pageable);
			apiResponse = apiUtil.entityList(dtos, apiResponse);
		} catch (Exception e) {
			e.printStackTrace();
			LOGGER.error("Exception e {}", e);
			apiUtil.getApiErrorsList().add(new ApiError(null, e.getMessage()));
		}
		apiResponse = apiUtil.arrangeFinalResponse(apiResponse, apiUtil.getApiErrorsList(),
				apiUtil.getApiWarningsList());
		return apiResponse;
	}

	@Override
	public ApiResponse listAppCorrespondenceLanguageType(Pageable pageable) {
		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(OK.value());
		try {
			*/
/*Page<AppCorrespondenceLanguageTypeDto> dtos
					= apiMobileClientFacade.getAppCorrespondenceLanguageTypes(pageable);*//*


			final Page<AppCorrespondenceLanguageType> appCorrespondenceLanguageTypes
					= appCorrespondenceLanguageTypeService.getRepository().findAll(pageable);

			final List<AppCorrespondenceLanguageTypeDto> appCorrespondenceLanguageTypeDtos
					= (List<AppCorrespondenceLanguageTypeDto>)
					appCorrespondenceLanguageTypeService.entities2DTOs(appCorrespondenceLanguageTypes.getContent());

			Page<AppCorrespondenceLanguageTypeDto> dtos =
					new PageImpl<>(appCorrespondenceLanguageTypeDtos,
							pageable, appCorrespondenceLanguageTypes.getTotalElements());


			apiResponse = apiUtil.entityList(dtos, apiResponse);
		} catch (Exception e) {
			e.printStackTrace();
			LOGGER.error("Exception e {}", e);
			apiUtil.getApiErrorsList().add(new ApiError(null, e.getMessage()));
		}
		apiResponse = apiUtil.arrangeFinalResponse(apiResponse, apiUtil.getApiErrorsList(),
				apiUtil.getApiWarningsList());
		return apiResponse;
	}

	@Override
	public ApiResponse listAppIdentificationTypes(Pageable pageable) {
		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(OK.value());
		try {
			*/
/*Page<AppIdentificationTypeDto> dtos = apiMobileClientFacade.getAppIdentificationTypes(pageable);*//*

			final Page<AppIdentificationType> appIdentificationTypes
					= appIdentificationTypeService.getRepository().findAll(pageable);

			final List<AppIdentificationTypeDto> appIdentificationTypeDtos
					= (List<AppIdentificationTypeDto>)
					appIdentificationTypeService.entities2DTOs(appIdentificationTypes.getContent());

			Page<AppIdentificationTypeDto> dtos =
					new PageImpl<>(appIdentificationTypeDtos, pageable, appIdentificationTypes.getTotalElements());

			apiResponse = apiUtil.entityList(dtos, apiResponse);
		} catch (Exception e) {
			e.printStackTrace();
			LOGGER.error("Exception e {}", e);
			apiUtil.getApiErrorsList().add(new ApiError(null, e.getMessage()));
		}
		return apiResponse;
	}


	@Override
	public ApiResponse listAppUserTitles(Pageable pageable) {
		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(OK.value());
		try {
			*/
/*Page<AppUserTitleDto> dtos = apiMobileClientFacade.getAppUserTitles(pageable);*//*

			final Page<AppUserTitle> appUserTitles = appUserTitleService.getRepository().findAll(pageable);

			final List<AppUserTitleDto> appUserTitleDtos
					= (List<AppUserTitleDto>) appUserTitleService.entities2DTOs(appUserTitles.getContent());

			Page<AppUserTitleDto> dtos =
					new PageImpl<>(appUserTitleDtos, pageable, appUserTitles.getTotalElements());

			apiResponse = apiUtil.entityList(dtos, apiResponse);
		} catch (Exception e) {
			e.printStackTrace();
			LOGGER.error("Exception e {}", e);
			apiUtil.getApiErrorsList().add(new ApiError(null, e.getMessage()));
		}
		return apiResponse;
	}

	@Override
	public ApiResponse createUserProfile(@RequestBody UserProfileRequestDto requestDto)
			throws CustomIllegalArgumentException, ModelNotFoundException {
		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(CREATED.value());

		*/
/*apiResponse = apiMobileClientFacade.createUser(requestDto, apiResponse);*//*



		final XCurrentAppUserDto currentUserPrincipalFromOauth2 = apiUtil.getCurrentUserPrincipalFromOauth2();

		final ServiceResponse serviceResponse = serviceFacade.
				createUser(requestDto, currentUserPrincipalFromOauth2);

		ResponseEntity<?> responseEntity =
				new ResponseEntity<>(serviceResponse.getResponseData(),
						HttpStatus.valueOf(apiResponse.getStatusCode()));

		apiResponse = apiUtil.arrangeSuccessResponse(apiResponse, serviceResponse);

		apiResponse.setResponseEntity(responseEntity);

		apiResponse = apiUtil.prepareFinalResponse(apiResponse, serviceResponse);


		return apiResponse;
	}

	@Override
	public ApiResponse quickCreateUserProfile(@RequestBody QuickCreateAppUserDetailRequestDto requestDto)
			throws ModelNotFoundException, ModelAlreadyExistException {
		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(CREATED.value());

		final XCurrentAppUserDto currentUserPrincipalFromOauth2 = apiUtil.getCurrentUserPrincipalFromOauth2();

		final ServiceResponse serviceResponse = serviceFacade.
				quickCreateUserProfile(requestDto, currentUserPrincipalFromOauth2);

		ResponseEntity<?> responseEntity =
				new ResponseEntity<>(serviceResponse.getResponseData(),
						HttpStatus.valueOf(apiResponse.getStatusCode()));

		apiResponse = apiUtil.arrangeSuccessResponse(apiResponse, serviceResponse);

		apiResponse.setResponseEntity(responseEntity);

		apiResponse = apiUtil.prepareFinalResponse(apiResponse, serviceResponse);


		LOGGER.debug("in here xx - apiResponse");
		loggerUtil.logData(apiResponse);


		return apiResponse;
	}
}
*/
