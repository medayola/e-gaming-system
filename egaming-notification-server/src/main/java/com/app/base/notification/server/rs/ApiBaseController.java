package com.app.base.notification.server.rs;


import com.cwg.egaming.service.util.ApiUtil;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 20, 2016  1:55 AM
 * -------------------------------------------------------------
 */
public abstract class ApiBaseController extends ApiUtil {

	public static final String AUTOCONFIG_ENDPOINT = "/autoconfig";

	protected static final String API_PATH = "/api/v1/route-manager/";

	protected static final String SEND_GENERIC_SMS_ENDPOINT = "/sendGenericSms";
	protected static final String SEND_GENERIC_MAIL_ENDPOINT = "/sendGenericMail";


}
