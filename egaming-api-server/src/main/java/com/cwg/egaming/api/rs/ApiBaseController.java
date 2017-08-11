package com.cwg.egaming.api.rs;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author : Clement Nosariemen Ojo
 * @email : clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date : July 19, 2016  12:31 PM
 */
public abstract class ApiBaseController /*extends ApiUtil*/ {

	private static final Logger LOGGER = LoggerFactory.getLogger(ApiBaseController.class);

	public static final String API_PATH = "/api/v1/egaming";
	public static final String REGISTER_MOBILE_DEVICE = "/register-mobile-device";
	public static final String MOBILE_APP_INIT = "/mobile-app-init";
	public static final String APP_CORRESPONDENCE_LANGUAGE_TYPES = "/app-correspondence-language-types";
	public static final String APP_IDENTIFICATION_TYPES = "/app-identification-types";
	public static final String APP_PREFERRED_CURRENCY_TYPES = "/app-preferred-currency-types";
	public static final String APP_USER_TITLES = "/app-user-titles";
	public static final String PAYMENT_TYPES = "/payment-types";
	public static final String COUNTRIES = "/countries";

	public static final String USERS = "/users";
	public static final String USERS_PUT = USERS+"/{userId}";
	public static final String USERS_QUICK = "/users-quick";
	public static final String USERS_IDENTIFICATION_IMAGES = "/users-identification-images";


	public static final String USER_DETAILS = "/user-details";
	public static final String CONFIRM_VERIFICATION_CODE = "/confirm-verification-code";
	public static final String REQUEST_VERIFICATION_CODE = "/request-verification-code";
	public static final String VERIFY_USER_BY_UNIQUE_CODE = "/verify-user-by-unique-code";


	public static final String LINK_USER_TO_MOBILE_DEVICE = "/link-user-to-mobile-device";


	public static final String ALREADY_RELEASED_MOVIES = "/already-released-movies";
	public static final String UP_COMING_MOVIES = "/up-coming-movies";



}