package com.app.base.notification.server.service.sms.provider;


import com.app.base.notification.server.dto.GenericSmsDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.util.ServiceUtil;
import com.cwg.egaming.service.util.WebServiceResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.inject.Inject;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URLEncoder;
import java.text.MessageFormat;
import java.util.HashMap;
import java.util.Map;


/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 20, 2016  1:55 AM
 * -------------------------------------------------------------
 */
@Component
public class DeliverSmsBySmsLive247StrategyImpl implements DeliverSmsStrategy {

	private static final Logger LOGGER = LoggerFactory.getLogger(DeliverSmsBySmsLive247StrategyImpl.class);

	@Value("${smslive247.login.command}")
	private String smsLoginCommandUrl;

	@Value("${smslive247.sendMsg.uri}")
	private String smsSendMsgUrl;

	@Inject
	private ServiceUtil serviceUtil;


	@Override
	public boolean sendSms(GenericSmsDto genericSmsDto) {

		//get the session-id and place in the cache
//        String sessionId = "744f6712-8a03-4f86-8943-a74de7cfc2af";//Cwg
//		String sessionId = "0c15ad55-d593-4c2d-a332-dcb05184c7e4";//SmsLive
		String sessionId = "e98de0f9-0bf3-454e-a388-e7e133ab331f";//SmsLive

		boolean isSuccessful = false;


		int i = 0;

		while (i < genericSmsDto.getMessageRecipientNo().size()) {

			try {

				String sender;

				if (genericSmsDto.getMessageId() != null) {
					LOGGER.debug("genericSmsDto.getMessageId() != null");
					final int length = genericSmsDto.getMessageId().length();
					if (length > 10) {
						sender = genericSmsDto.getMessageId().substring(0, 10);
					} else {
						sender = genericSmsDto.getMessageId();
					}
				} else {
					LOGGER.debug("genericSmsDto.getMessageId() == null");
					sender = "BillsNPay";
				}
//				LOGGER.debug("genericSmsDto.getMessageId() == null");
//				sender = "BillsNPay";


				String smsSendMsgUrl2 = MessageFormat.format(smsSendMsgUrl,
						URLEncoder.encode(sessionId, "UTF-8"),
						URLEncoder.encode(genericSmsDto.getMessage(), "UTF-8"),
						genericSmsDto.getMessageRecipientNo().get(i),
						sender
				);
				LOGGER.info("smsSendMsgUrl2 " + smsSendMsgUrl2);

				WebServiceResponse webServiceResponse =
						serviceUtil.sendHttpRequest(AppConstant.GET_REQUEST, "", smsSendMsgUrl2);

				if (webServiceResponse != null) {
					LOGGER.info("Webservice response " + webServiceResponse.getResponseMessage());
					//String mm = "OK: 41154219";//response sample
					if (webServiceResponse.getResponseMessage().contains("OK: ")) {
						LOGGER.info("it contains Ok");
						isSuccessful = true;
					} else {
						isSuccessful = false;
						LOGGER.error("ws response doesn't contain Ok hence not successful");
					}
				} else {
					String errorDesc = "an unknown error occurred as webservice response from SMS API returned null";
					LOGGER.error(errorDesc);
				}
			} catch (MalformedURLException e) {
				LOGGER.error("MalformedURLException occurred while initiating commx to SMS api {0}", e);

				e.printStackTrace();
			} catch (IOException e) {
				LOGGER.error("IOException occurred while reaching SMS api {0}", e);
				e.printStackTrace();
			}

			i++;
		}
		return isSuccessful;

	}


	/**
	 * THIS IS GOING TO GET THE CURRENT SESSION ID. - BUT IT IS NOT BEEN USED
	 *
	 * @return
	 */
	public WebServiceResponse getCurrentSessionId() {
		LOGGER.info("ABOUT GETTING THE CURRENT SESSION-ID");

		boolean isSuccessful = false;
		String sessionId = "";
		Map extraAttrMap = new HashMap();
		WebServiceResponse webServiceResponse = WebServiceResponse.builder().build();

		try {
			webServiceResponse =
					serviceUtil.sendHttpRequest(AppConstant.GET_REQUEST, "",
							smsLoginCommandUrl);

			if (webServiceResponse != null) {

				if (webServiceResponse.getResponseMessage() != null && !webServiceResponse.getResponseMessage().isEmpty()) {
					LOGGER.info("Webservice response  is {} ", webServiceResponse.getResponseMessage());
					//lets get the message
					LOGGER.info("about checking if the ws response contains Ok and Session Id");

					if (webServiceResponse.getResponseMessage().contains("OK: ")) {
						LOGGER.info("it contains Ok and Session Id");
						sessionId = webServiceResponse.getResponseMessage().substring(4);
						System.out.println(sessionId);

						if (sessionId != null) {
							isSuccessful = true;
							LOGGER.info("the current session-id is {} ", sessionId);
							extraAttrMap.put("sessionId", sessionId);

						} else {
							isSuccessful = false;
							LOGGER.error("ws response doesn't contain the right response as session id is null");
						}
					} else {
						isSuccessful = false;
						LOGGER.error("ws response doesn't contain Ok");
					}
				} else {
					LOGGER.error("Webservice response message is null or empty ");
					isSuccessful = false;
				}

			} else {
				isSuccessful = false;
				String errorDesc = "an unknown error occurred as webservice response from sms247's url returned null";
				LOGGER.error(errorDesc);

			}

		} catch (MalformedURLException e) {
			LOGGER.error("MalformedURLException occurred while initiating commx to sms247's api {0}", e);
			isSuccessful = false;
			e.printStackTrace();
		} catch (IOException e) {
			isSuccessful = false;
			LOGGER.error("IOException occurred while reaching fcmb's api {0}", e);
			e.printStackTrace();
		}
		LOGGER.info("FINISHED GETTING THE CURRENT SESSION-ID");
		extraAttrMap.put("isSuccessful", isSuccessful);
		webServiceResponse.setExtraAttributesMap(extraAttrMap);

		return webServiceResponse;

	}
}
