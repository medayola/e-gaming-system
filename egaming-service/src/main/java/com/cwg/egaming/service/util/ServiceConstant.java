package com.cwg.egaming.service.util;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 23, 2016  5:32 PM
 * -------------------------------------------------------------
 */
public interface ServiceConstant {

	interface GroupConstant {
		String MOBILE_USER = "0DF29E970FE7444F8D365E7D64028EDD";
	}

	enum RequestCaller {
		FROM_WEB,
		FROM_MOBILE
	}

	String PHONE_NUMBER_VERIFICATION_CODE = "PHONE_NUMBER_VERIFICATION_CODE";
//	String CONFIRMATION_CODE_WITH_NEW_IMEI_FOR_MOBILE_USER = "CONFIRMATION_CODE_WITH_NEW_IMEI_FOR_MOBILE_USER";
//	String CONFIRMATION_CODE_WITH_PHONE_NUM_FOR_WEB_USER = "CONFIRMATION_CODE_WITH_PHONE_NUM_FOR_WEB_USER";

	class ValidationErrorConstant{
		public static final String dateOfBirthLessThan18yearsErrorMsgCode = "date.of.birth.less.than.18.years.error.msg.code";
		public static final String failedImeiAndVerificationCodeErrorMsgCode = "failed.imei.and.verification.code.error.msg.code";
	}

}
