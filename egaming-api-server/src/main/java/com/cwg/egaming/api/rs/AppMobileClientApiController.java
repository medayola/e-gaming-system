package com.cwg.egaming.api.rs;


import io.swagger.annotations.ApiResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: August 24, 2016  12:19 AM
 * -------------------------------------------------------------
 * This contains oauth client related methods
 */
public interface AppMobileClientApiController {

	/**
	 * JUST TO REMIND ME - THAT THIS IS WHAT RESTFul ENDPOINTS SHOULD LOOK LIKE
	 GET /tickets - Retrieves a list of tickets
	 GET /tickets/12 - Retrieves a specific ticket
	 POST /tickets - Creates a new ticket
	 PUT /tickets/12 - Updates ticket #12
	 PATCH /tickets/12 - Partially updates ticket #12
	 DELETE /tickets/12 - Deletes ticket #12
	 */
	/**
	 * TODO
	 * Check when a tasker has been engaged he should not be able to perform other tasks
	 */
	/*@RequestMapping(method = RequestMethod.POST, value = ApiBaseController.REGISTER_MOBILE_DEVICE)
	@ResponseStatus(HttpStatus.OK)
	ApiResponse registerMobileDevice(RegisterMobileDeviceRequestDto mobileDeviceRequestDto);
*/

	@RequestMapping(method = RequestMethod.GET, value = ApiBaseController.MOBILE_APP_INIT)
	@ResponseStatus(HttpStatus.OK)
	ApiResponse appInit();

	@RequestMapping(method = RequestMethod.GET, value = ApiBaseController.COUNTRIES)
	@ResponseStatus(HttpStatus.OK)
	ApiResponse listCountries(Pageable pageable);


	@RequestMapping(method = RequestMethod.GET, value = ApiBaseController.APP_PREFERRED_CURRENCY_TYPES)
	@ResponseStatus(HttpStatus.OK)
	ApiResponse listAppPreferredCurrencyTypes(Pageable pageable);


	@RequestMapping(method = RequestMethod.GET, value = ApiBaseController.APP_CORRESPONDENCE_LANGUAGE_TYPES)
	@ResponseStatus(HttpStatus.OK)
	ApiResponse listAppCorrespondenceLanguageType(Pageable pageable);

	@RequestMapping(method = RequestMethod.GET, value = ApiBaseController.APP_IDENTIFICATION_TYPES)
	@ResponseStatus(HttpStatus.OK)
	ApiResponse listAppIdentificationTypes(Pageable pageable);

	@RequestMapping(method = RequestMethod.GET, value = ApiBaseController.APP_USER_TITLES)
	@ResponseStatus(HttpStatus.OK)
	ApiResponse listAppUserTitles(Pageable pageable);

	/*@RequestMapping(method = RequestMethod.POST, value = ApiBaseController.USERS)
	@ResponseStatus(HttpStatus.CREATED)
	ApiResponse createUserProfile(UserProfileRequestDto requestDto)
			throws CustomIllegalArgumentException, ModelNotFoundException;

	@RequestMapping(method = RequestMethod.POST, value = ApiBaseController.USERS_QUICK)
	@ResponseStatus(HttpStatus.CREATED)
	ApiResponse quickCreateUserProfile(QuickCreateAppUserDetailRequestDto requestDto)
			throws ModelNotFoundException, ModelAlreadyExistException;*/


}
