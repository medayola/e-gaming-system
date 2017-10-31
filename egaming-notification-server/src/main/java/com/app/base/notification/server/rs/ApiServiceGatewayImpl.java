package com.app.base.notification.server.rs;

import com.app.base.notification.server.dto.GenericMailDto;
import com.app.base.notification.server.dto.GenericSmsDto;
import com.cwg.egaming.service.util.ApiUtil;
import org.apache.camel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.inject.Inject;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.Produces;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;

import static com.cwg.egaming.service.config.util.MessagingConstant.*;
import static javax.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.springframework.http.HttpStatus.OK;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 20, 2016  1:55 AM
 * -------------------------------------------------------------
 */
@RestController
@Produces(APPLICATION_JSON)
@Consumes(APPLICATION_JSON)
@RequestMapping(ApiBaseController.API_PATH)
public class ApiServiceGatewayImpl extends ApiBaseController implements ApiServiceGateway {

	private static final Logger LOGGER = LoggerFactory.getLogger(ApiServiceGatewayImpl.class);

	@Produce(uri = GENERIC_SMS_DIRECT_ENDPOINT)
	ProducerTemplate sendGenericSmsProducerTemplate;

	@Produce(uri = GENERIC_MULTI_EMAIL_DIRECT_ENDPOINT)
	ProducerTemplate sendMultiGenericMailProducerTemplate;

	@Produce(uri = GENERIC_EMAIL_DIRECT_ENDPOINT)
	ProducerTemplate sendGenericMailAlertProducerTemplate;

	@Produce(uri = GENERIC_NOTIFICATON_DIRECT_ENDPOINT)
	ProducerTemplate sendGenericNotificationProducerTemplate;

	@Produce(uri = GENERIC_SMS_DIRECT_ENDPOINT)
	ProducerTemplate sendGenericSmsAlertProducerTemplate;


	@Inject
	private ApiUtil apiUtil;

	@Value("${cip.app.url}")
	private String mainAppUrl;


	@RequestMapping("/greet")
	public String sayHello(@RequestParam("name") String name) {
		if (name == null || name.isEmpty()) {
			throw new IllegalArgumentException("The 'name' parameter must not be null or empty");
		}
		return String.format("Hello %s!", name);
	}

	@RequestMapping("/greet2")
	public String sayHello2() {

		return String.format("Hello %s!", "" +
				"jos");
	}


	@Override
	public boolean sendGenericSmsAlert(@Valid @RequestBody @NotNull final GenericSmsDto genericSmsDto)
			throws InterruptedException {

		// Artificial delay of 5s for demonstration purposes
		Thread.sleep(5000L);

		try {

			if (genericSmsDto != null) {

				Exchange exchange = sendGenericSmsProducerTemplate.send(new Processor() {
					public void process(Exchange exchange) throws Exception {
						exchange.setPattern(ExchangePattern.InOnly);
						Message inMessage = exchange.getIn();
						inMessage.setBody(genericSmsDto);
					}
				});
				return true;
			} else {
				LOGGER.error("genericSmsDto can not be null or empty");
				return false;
			}
		} catch (Exception e) {
			e.printStackTrace();
			LOGGER.error("Exception e {}", e);
			return false;
		}
	}


	/*@RequestMapping(method =  RequestMethod.POST , value = "/sendGenericNotification")
	public String sendGenericNotification(@Valid @RequestBody final GenericNotificationDto genericNotificationDto){

		LOGGER.debug("about to send the following notification to the queue {} ",
				genericNotificationDto);

		sendGenericNotificationProducerTemplate.send(exchange -> {

			LOGGER.debug("sending on his way");
			exchange.setPattern(ExchangePattern.InOnly);
			exchange.getIn().setBody(genericNotificationDto);

		});

		return "Ok";
	}*/


	/**
	 * added by chidum to expand email sending to support multi email address, like a blind copy
	 * @param genericMailDtos
	 * @return
     */
	@RequestMapping(method = RequestMethod.POST, value = "/sendMultiGenericMailAlert")
	public String sendGenericMailAlert
			(@Valid @RequestBody final ArrayList<GenericMailDto> genericMailDtos) {

		LOGGER.info("request {} ", genericMailDtos);


		sendMultiGenericMailProducerTemplate.send(exchange -> {
			exchange.setPattern(ExchangePattern.InOnly);
			Message inMessage = exchange.getIn();
			LOGGER.debug("sending multi email messages");

			inMessage.setBody(genericMailDtos);
		});

		return "Ok";

	}



	@RequestMapping(method = RequestMethod.POST, value = "/sendGenericMailAlert")
	public String sendGenericMailAlert
			(@Valid @RequestBody final GenericMailDto genericMailDto) {

		LOGGER.info("to:{}, body:{}, subject:{}, "
				, genericMailDto.getEmailRecipients()
				, genericMailDto.getEmailBody()
				, genericMailDto.getEmailSubject());


		genericMailDto.getEmailRecipients().forEach(
				email ->
						sendGenericMailAlertProducerTemplate.send(new Processor() {
							public void process(Exchange exchange) throws Exception {
								exchange.setPattern(ExchangePattern.InOnly);
								Message inMessage = exchange.getIn();

//				                inMessage.setHeader("to", genericMailDto.getEmailRecipients());
								inMessage.setHeader("to", email);
								inMessage.setHeader("body", genericMailDto.getEmailBody());
								inMessage.setHeader("subject", genericMailDto.getEmailSubject());

								inMessage.setBody(genericMailDto);
							}
						})
		);

//		sendGenericMailAlertProducerTemplate.send(new Processor() {
//			public void process(Exchange exchange) throws Exception {
//				exchange.setPattern(ExchangePattern.InOnly);
//				Message inMessage = exchange.getIn();
//
////				inMessage.setHeader("to", genericMailDto.getEmailRecipients());
//				inMessage.setHeader("to", "clement.ojo@cwg-plc.com");
//				inMessage.setHeader("body", genericMailDto.getEmailBody());
//				inMessage.setHeader("subject", genericMailDto.getEmailSubject());
//
//				inMessage.setBody(genericMailDto);
//			}
//		});
		return "Ok";

	}

//	@RequestMapping(method = RequestMethod.POST, value = SEND_GENERIC_MAIL_ENDPOINT)
//	@ResponseStatus(OK)
//	public ApiResponse sendGenericMailAlert(@Valid @RequestBody @NotNull final GenericMailDto genericMailDto) {
//
//		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(OK.value());
//
//		try {
//
//			if (genericMailDto != null) {
//
//				LOGGER.info("genericMailDto != null");
//
//				final List<String> emailRecipients = genericMailDto.getEmailRecipients();
//
//				System.out.println(emailRecipients);
//				String ss = "";
//				for (String emailRecipient : emailRecipients) {
//					ss += emailRecipient + " , ";
//				}
//				String substring = ss.substring(0, ss.length() - 2);
//				System.out.println(substring);
//
//				LOGGER.info("before pushing message to template {}", genericMailDto);
//
//				Exchange exchange = sendGenericMailAlertProducerTemplate.send(new Processor() {
//					public void process(Exchange exchange) throws Exception {
//						exchange.setPattern(ExchangePattern.InOnly);
//						Message inMessage = exchange.getIn();
//						inMessage.setBody(genericMailDto);
//
//						inMessage.setHeader("to", substring.trim());
//						inMessage.setHeader("body", genericMailDto.getEmailBody());
//						inMessage.setHeader("subject", genericMailDto.getEmailSubject());
//					}
//				});
//				LOGGER.info("after pushing message to template");
//
//
//				apiResponse = apiUtil.arrangeSuccessResponse(apiResponse);
//
//
//			} else {
//				LOGGER.info("genericMailDto == null");
//				apiResponse.setRequestSuccessful(false);
//
//				ResponseEntity<?> responseEntity =
//						new ResponseEntity<>(null,
//								HttpStatus.valueOf(apiResponse.getStatusCode()));
//
//				apiResponse.setResponseEntity(responseEntity);
//
//				final List<ApiError> apiErrorsList = apiUtil.getApiErrorsList();
//
//				apiErrorsList.add(new ApiError(null, "genericMailDto can not be null or empty"));
//				apiResponse = apiUtil.prepareFinalResponse(apiResponse, apiErrorsList, apiUtil.getApiWarningsList());
//
//			}
//		} catch (Exception e) {
//			e.printStackTrace();
//			LOGGER.error("Exception e {}", e);
//			final List<ApiError> apiErrorsList = apiUtil.getApiErrorsList();
//			apiErrorsList.add(new ApiError(null, e.getMessage()));
//
//		}
//
//		apiResponse = apiUtil.arrangeFinalResponse(apiResponse, apiUtil.getApiErrorsList(), apiUtil.getApiWarningsList());
//
//		LOGGER.info("***********************  SEND_GENERIC_MAIL_ENDPOINT REQUEST ENDED ********************************");
//		LOGGER.info("****************************************************************************************************\n\n");
//
//		return apiResponse;
//	}

	@RequestMapping(method = RequestMethod.GET, value = "/genericSmsDto")
	@ResponseStatus(OK)
	public GenericSmsDto genericSmsDto() {
		GenericSmsDto genericSmsDto = new GenericSmsDto();
		genericSmsDto.setMessage("the message");
		genericSmsDto.setMessageId("message-id");

		genericSmsDto.setMessageRecipientNo(Arrays.asList("07039827264, 07039827264"));

		genericSmsDto.setCountryId("countryId");

		LOGGER.info("messageId:{}, sendTo:{},  countryId:{},  message:{}"
				, genericSmsDto.getMessageId()
				, genericSmsDto.getMessageRecipientNo()
				, genericSmsDto.getCountryId()
				, genericSmsDto.getMessage());

		return genericSmsDto;
	}

	@RequestMapping(method = RequestMethod.POST, value = "/sendGenericSmsDto")
	@ResponseStatus(OK)
	public String sendGenericSmsDto(@Valid @RequestBody final GenericSmsDto genericSmsDto) {

		LOGGER.info("messageId:{}, sendTo:{},  countryId:{},  message:{}"
				, genericSmsDto.getMessageId()
				, genericSmsDto.getMessageRecipientNo()
				, genericSmsDto.getCountryId()
				, genericSmsDto.getMessage());

		Map<String, Object> extraDetails = (Map<String, Object>) genericSmsDto.getExtraObject();
		String message = "Dear " + genericSmsDto.getMessage() + ", A user account has been created for you. " +
				"Please follow the link to activate your account " + mainAppUrl + "/ss/complete-registration?token=" +
				extraDetails.get("token") + " Thank You!";

		genericSmsDto.setMessageId("EGMS");
		genericSmsDto.setMessage(message);

		sendGenericSmsAlertProducerTemplate.send(new Processor() {
							public void process(Exchange exchange) throws Exception {
								exchange.setPattern(ExchangePattern.InOnly);
								Message inMessage = exchange.getIn();

								inMessage.setBody(genericSmsDto);
								LOGGER.debug("### I have finished sending the msg ###");
							}
						});

		return "ok";
	}



	@RequestMapping(method = RequestMethod.GET, value = "/genericMailDto")
	@ResponseStatus(OK)
	public GenericMailDto genericMailDto() {
		GenericMailDto genericMailDto = GenericMailDto.builder().build();

		genericMailDto.setEmailBody("setEmailBody");
		genericMailDto.setEmailSubject("setEmailSubject");
		genericMailDto.setMessageId("message-id");

		genericMailDto.setEmailRecipients(Arrays.asList("07039827264, 07039827264"));

		genericMailDto.setCountryId("countryId");

		LOGGER.info("genericMailDto {}", genericMailDto);

		return genericMailDto;
	}


}
