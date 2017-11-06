package com.cwg.egaming.api.rs;/*
package com.cwg.cip.api.rs;


import com.cwg.cip.service.dto.api.ApiResponse;
import com.cwg.cip.service.exception.CustomIllegalArgumentException;
import com.cwg.cip.service.exception.ModelNotFoundException;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import javax.validation.constraints.Size;

*/
/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: August 24, 2016  12:19 AM
 * -------------------------------------------------------------
 * This contains user related methods
 *//*

public interface AppMobileUserApiController {

	*/
/**
	 * Details to identify user will be picked from the login token...
	 *
	 * @return
	 *//*

	@RequestMapping(method = RequestMethod.GET, value = ApiBaseController.REQUEST_VERIFICATION_CODE)
	@ResponseStatus(HttpStatus.OK)
	ApiResponse requestVerificationCode() throws CustomIllegalArgumentException, ModelNotFoundException;


	@RequestMapping(method = RequestMethod.GET, value = ApiBaseController.USER_DETAILS)
	@ResponseStatus(HttpStatus.OK)
		//@PerformPhoneNumberVerification -- this is commented so that then the client
		//can show the confirm phone verification page to the user.
	ApiResponse fetchUserDetails(@Size(min = 30, max = 40, message = "error.userId.size")
                                 @RequestParam(value = "userId", required = false)
                                         String userId) throws CustomIllegalArgumentException;

	@RequestMapping(method = RequestMethod.POST, value = ApiBaseController.LINK_USER_TO_MOBILE_DEVICE)
	@ResponseStatus(HttpStatus.OK)
	ApiResponse linkUser2MobileDevice(
            @Size(min = 30, max = 40, message = "error.registerMobileDeviceRequestDto.mobileDeviceInfoPKey.size")
            @RequestParam(value = "mobileDeviceInfoPKey")
                    String mobileDeviceId)
			throws CustomIllegalArgumentException, ModelNotFoundException;

	*/
/**
	 * once this is successful, it means the phone number has been successfully verified
	 *
	 * @param loginRequestDto
	 * @return
	 *//*

	@RequestMapping(method = RequestMethod.POST, value = ApiBaseController.CONFIRM_VERIFICATION_CODE)
	@ResponseStatus(HttpStatus.OK)
	ApiResponse confirmVerificationCode(@Valid @RequestBody CheckCodeRequestDto loginRequestDto)
			throws CustomIllegalArgumentException, ModelNotFoundException;

	*/
/**
	 * users could be verified with their user-unique-code
	 *
	 * @return
	 *//*

	@RequestMapping(method = RequestMethod.GET, value = ApiBaseController.VERIFY_USER_BY_UNIQUE_CODE)
	@ResponseStatus(HttpStatus.OK)
	@PerformPhoneNumberVerification
	ApiResponse verifyUserByUniqueCode(@Size(min = 3, max = 10, message = "error.userUniqueCode.size")
                                       @RequestParam(value = "userUniqueCode")
                                               String userUniqueCode) throws CustomIllegalArgumentException;


	@RequestMapping(method = RequestMethod.PUT, value = ApiBaseController.USERS_PUT)
	@ResponseStatus(HttpStatus.OK)
	@PerformPhoneNumberVerification
	ApiResponse updateMobileUserDetails(@RequestBody UserProfileRequestDto requestDto)
			throws CustomIllegalArgumentException, ModelNotFoundException;


	@RequestMapping(method = RequestMethod.POST, value = ApiBaseController.USERS_IDENTIFICATION_IMAGES)
	@ResponseStatus(HttpStatus.CREATED)
	@PerformPhoneNumberVerification
	ApiResponse createUserIdentificationImage(@RequestParam(value = "userId") String userId,
                                              @RequestParam("appIdentificationTypeId") String appIdentificationTypeId,
                                              @RequestParam("identificationNo") String identificationNo,
                                              @RequestParam("file") MultipartFile file);


	*/
/**
	 * ******************************** ******************************** *******************************
	 * * ******************************** ******************************** *******************************
	 * * ******************************** ******************************** *******************************
	 * * ******************************** ******************************** *******************************
	 * * ******************************** ******************************** *******************************
	 * * ******************************** ******************************** *******************************
	 * * ******************************** ******************************** *******************************
	 * * ******************************** ******************************** *******************************
	 * * ******************************** ******************************** *******************************
	 * * ******************************** ******************************** *******************************
	 * * ******************************** ******************************** *******************************
	 * * ******************************** ******************************** *******************************
	 * * ******************************** ******************************** *******************************
	 * * ******************************** ******************************** *******************************
	 * * ******************************** ******************************** *******************************
	 * * ******************************** ******************************** *******************************
	 * * ******************************** ******************************** *******************************
	 * * ******************************** ******************************** *******************************
	 *
	 * @return
	 *//*

	ApiResponse createAddress();

	@RequestMapping(method = RequestMethod.POST, value = ApiBaseController.ALREADY_RELEASED_MOVIES)
	@ResponseStatus(HttpStatus.OK)
	@PerformPhoneNumberVerification
	ApiResponse getAlreadyReleasedMovies(@RequestBody LatestMovieRequestDto dto, Pageable pageable);

	@RequestMapping(method = RequestMethod.POST, value = ApiBaseController.UP_COMING_MOVIES)
	@ResponseStatus(HttpStatus.OK)
	@PerformPhoneNumberVerification
	ApiResponse getUpComingMovies(@RequestBody UpComingMovieRequestDto requestDto, Pageable pageable);

	*/
/**
	 * User Actions
	 *//*

	//get the user account from the api details
	default ApiResponse fundUserAccount() {
		return null;
	}

	;

	default ApiResponse cashOut() {
		return null;
	}

	;

	default ApiResponse doAccount2AccountTransfer() {
		return null;
	}

	;


}
*/
