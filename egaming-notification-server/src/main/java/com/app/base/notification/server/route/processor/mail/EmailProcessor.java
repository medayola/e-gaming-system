package com.app.base.notification.server.route.processor.mail;


import com.app.base.notification.server.dto.GenericMailDto;
import com.app.base.notification.server.service.mail.EmailSender;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.activation.DataHandler;
import javax.activation.FileDataSource;
import javax.inject.Inject;
import java.util.Map;

import static com.cwg.egaming.domain.util.AppConstant.NotificationTemplateType.*;


/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 21, 2016  7:23 AM
 * -------------------------------------------------------------
 */
@Component
public class EmailProcessor implements Processor {

	private static final Logger LOGGER = LoggerFactory.getLogger(EmailProcessor.class);

	@Value("${email.username}")
	private String contactUsEmailRecipient;

	@Value("${cip.app.url}")
	private String mainAppUrl;

	@Value("${receipt.file.download.path}")
	String receiptFileDownloadPath;

	@Inject
	private EmailSender emailSender;

	@Override
	public void process(Exchange exchange) throws Exception {

		GenericMailDto dto = exchange.getIn().getBody(GenericMailDto.class);
		LOGGER.debug(" requestDto toString\n {} ", dto);
		String to = "";

		for (String email : dto.getEmailRecipients()) {
			to += email + ",";
		}
		LOGGER.debug("to final {}", to);

		exchange.getOut().setHeader("subject", dto.getEmailSubject());
		exchange.getOut().setHeader("mainAppUrl", mainAppUrl);

		final Map<String, Object> map;


		if (dto.getNotificationTemplateType() == null) {
			//TODO
			//check if
			/**
			 * Please notify the caller that the message is bad...
			 */
			LOGGER.error("NotificationTemplateType cannot be null, dropping entire message");
			throw new IllegalArgumentException("NotificationTemplateType cannot be null");
		}
		switch (dto.getNotificationTemplateType()) {

			case CONTACT_US:
				LOGGER.debug("Case CONTACT_US");
				exchange.getOut().setHeader(CONTACT_US.name(), CONTACT_US.name());
				exchange.getOut().setHeader("subject", "BillsNPay - Request from Contact Us Form");
				to = contactUsEmailRecipient;

				map = (Map<String, Object>) dto.getExtraObject();

				if (map.containsKey("requesterName"))
					exchange.getOut().setHeader("requesterName", map.get("requesterName").toString());
				if (map.containsKey("requesterEmail"))
					exchange.getOut().setHeader("requesterEmail", map.get("requesterEmail").toString());

				if (map.containsKey("requesterPhoneNumber"))
					exchange.getOut().setHeader("requesterPhoneNumber", map.get("requesterPhoneNumber").toString());

				if (map.containsKey("requesterSubject"))
					exchange.getOut().setHeader("requesterSubject", map.get("requesterSubject").toString());

				if (map.containsKey("requesterMessage"))
					exchange.getOut().setHeader("requesterMessage", map.get("requesterMessage").toString());

				break;

			case INVOICE:
				LOGGER.debug("Case INVOICE");
				exchange.getOut().setHeader(INVOICE.name(), INVOICE.name());
				break;

			case PAYMENT_RECEIPT:
				LOGGER.debug("yes --- PAYMENT_RECEIPT");

				exchange.getOut().setHeader(PAYMENT_RECEIPT.name(), PAYMENT_RECEIPT.name());
				map = (Map<String, Object>) dto.getExtraObject();

				String attachedFile = (String) map.get("attachedFile");
				final DataHandler dataHandler
						= new DataHandler(new FileDataSource(
						receiptFileDownloadPath + attachedFile));

//				final DataHandler dataHandler = new DataHandler(new FileDataSource(attachedFile));

				exchange.getOut().addAttachment("bill-receipt.pdf", dataHandler);
				if (map.containsKey("firstName"))
					exchange.getOut().setHeader("firstName", map.get("firstName").toString());
				if (map.containsKey("billerName"))
					exchange.getOut().setHeader("billerName", map.get("billerName").toString());

				break;
			case SETTLEMENT_RECEIPT:

				LOGGER.debug("Case SETTLEMENT_RECEIPT, used to send settlement reports to users in account group");

				exchange.getOut().setHeader(SETTLEMENT_RECEIPT.name(), SETTLEMENT_RECEIPT.name());
				map = (Map<String, Object>) dto.getExtraObject();

				if (map.containsKey("firstName"))
					exchange.getOut().setHeader("firstName", map.get("firstName").toString());


				if (map.containsKey("transactionDetails"))
					exchange.getOut().setHeader("transactionDetails", map.get("transactionDetails"));

				if (map.containsKey("settlementDate"))
					exchange.getOut().setHeader("settlementDate", map.get("settlementDate").toString());

				break;

			case SYSTEM_EMPTY_SETTLEMENT_REPORT:

				LOGGER.debug("Case SYSTEM_EMPTY_SETTLEMENT_REPORT, used to send settlement reports to users in account group");

				exchange.getOut().setHeader(SYSTEM_EMPTY_SETTLEMENT_REPORT.name(), SYSTEM_EMPTY_SETTLEMENT_REPORT.name());
				map = (Map<String, Object>) dto.getExtraObject();

				if (map.containsKey("firstName"))
					exchange.getOut().setHeader("firstName", map.get("firstName").toString());

				if (map.containsKey("settlementDate"))
					exchange.getOut().setHeader("settlementDate", map.get("settlementDate").toString());

				break;
			//added by chidum for settlement reports sent to account department

			case SYSTEM_SETTLEMENT_REPORT:

				LOGGER.debug("Case SYSTEM_SETTLEMENT_REPORT, used to send settlement reports to users in account group");

				exchange.getOut().setHeader(SYSTEM_SETTLEMENT_REPORT.name(), SYSTEM_SETTLEMENT_REPORT.name());
				map = (Map<String, Object>) dto.getExtraObject();

				if (map.containsKey("firstName"))
					exchange.getOut().setHeader("firstName", map.get("firstName").toString());


				if (map.containsKey("summary"))
					exchange.getOut().setHeader("summary", map.get("summary"));

				if (map.containsKey("transactionDetails"))
					exchange.getOut().setHeader("transactionDetails", map.get("transactionDetails"));

				if (map.containsKey("settlementDate"))
					exchange.getOut().setHeader("settlementDate", map.get("settlementDate").toString());

				break;
			//added by chidum for user paid alert
			/*case CONSUMER_PAID:
				LOGGER.debug("Case CONSUMER_PAID");
				exchange.getOut().setHeader(CONSUMER_PAID.name(), CONSUMER_PAID.name());
				map = (Map<String, Object>) dto.getExtraObject();

				if (map.containsKey("firstName"))
					exchange.getOut().setHeader("firstName", map.get("firstName").toString());

				if (map.containsKey("consumerName"))
					exchange.getOut().setHeader("consumerName", map.get("consumerName").toString());

				if (map.containsKey("paidAmount"))
					exchange.getOut().setHeader("paidAmount", map.get("paidAmount").toString());

				if (map.containsKey("billName"))
					exchange.getOut().setHeader("billName", map.get("billName").toString());

				break;*/

			case TRANSACTION_ALERT:
				LOGGER.debug("Case TRANSACTION_ALERT");
				exchange.getOut().setHeader(TRANSACTION_ALERT.name(), TRANSACTION_ALERT.name());
				map = (Map<String, Object>) dto.getExtraObject();

				if (map.containsKey("firstName"))
					exchange.getOut().setHeader("firstName", map.get("firstName").toString());

				if (map.containsKey("consumerName"))
					exchange.getOut().setHeader("consumerName", map.get("consumerName").toString());

				if (map.containsKey("paidAmount"))
					exchange.getOut().setHeader("paidAmount", map.get("paidAmount").toString());

				if (map.containsKey("billName"))
					exchange.getOut().setHeader("billName", map.get("billName").toString());

				break;


			case EMAIL_CONFIRMATION_CODE:
				LOGGER.debug("Case EMAIL_CONFIRMATION_CODE");
				exchange.getOut().setHeader(EMAIL_CONFIRMATION_CODE.name(), EMAIL_CONFIRMATION_CODE.name());
				map = (Map<String, Object>) dto.getExtraObject();

				if (map.containsKey("firstName"))
					exchange.getOut().setHeader("firstName", map.get("firstName").toString());

				if (map.containsKey("token"))
					exchange.getOut().setHeader("token", map.get("token").toString());

				break;

			case TENDER_DOCUMENT:
				LOGGER.debug("yes --- TENDER_DOCUMENT");

				exchange.getOut().setHeader(TENDER_DOCUMENT.name(), TENDER_DOCUMENT.name());
				map = (Map<String, Object>) dto.getExtraObject();

				attachedFile = (String) map.get("attachedFile");
				String attachedFileName = (String) map.get("attachedFileName");
				final DataHandler dataHandler1
						= new DataHandler(new FileDataSource(
						receiptFileDownloadPath + attachedFile));

//				final DataHandler dataHandler = new DataHandler(new FileDataSource(attachedFile));

				exchange.getOut().addAttachment(attachedFileName, dataHandler1);
				if (map.containsKey("firstName"))
					exchange.getOut().setHeader("firstName", map.get("firstName").toString());
				if (map.containsKey("documentName"))
					exchange.getOut().setHeader("documentName", map.get("documentName").toString());

				break;

			case PASSWORD_RESET:
				LOGGER.debug("Case PASSWORD_RESET");
				exchange.getOut().setHeader(PASSWORD_RESET.name(), PASSWORD_RESET.name());
				map = (Map<String, Object>) dto.getExtraObject();
				if (map.containsKey("passwordResetCode"))
					exchange.getOut().setHeader("passwordResetCode", map.get("passwordResetCode").toString());

				if (map.containsKey("requesterFirstName"))
					exchange.getOut().setHeader("requesterFirstName", map.get("requesterFirstName").toString());

				if (map.containsKey("requesterLastName"))
					exchange.getOut().setHeader("requesterLastName", map.get("requesterLastName").toString());

				if (map.containsKey("requesterEncUserId"))
					exchange.getOut().setHeader("requesterEncUserId", map.get("requesterEncUserId").toString());


				break;

			case ACCOUNT_ACTIVATION:
				LOGGER.debug("yes --- ACCOUNT_ACTIVATION");//localhost:9996/complete-registration.srf?token=UG5QPVZ
				exchange.getOut().setHeader(ACCOUNT_ACTIVATION.name(), ACCOUNT_ACTIVATION.name());

				map = (Map<String, Object>) dto.getExtraObject();
				if (map.containsKey("token")) exchange.getOut().setHeader("token", map.get("token").toString());
				if (map.containsKey("firstName"))
					exchange.getOut().setHeader("firstName", map.get("firstName").toString());
				if (map.containsKey("lastName"))
					exchange.getOut().setHeader("lastName", map.get("lastName").toString());
				if (map.containsKey("userName"))
					exchange.getOut().setHeader("userName", map.get("userName").toString());

				break;
			case USER_CREATION:
				LOGGER.debug("Case USER_CREATION");
				break;

			case STAKEHOLDER_REGISTRATION:
				LOGGER.debug("yes --- STAKEHOLDER_REGISTRATION");
				exchange.getOut().setHeader(STAKEHOLDER_REGISTRATION.name(), STAKEHOLDER_REGISTRATION.name());

				map = (Map<String, Object>) dto.getExtraObject();
				if (map.containsKey("firstName"))
					exchange.getOut().setHeader("firstName", map.get("firstName").toString());
				if (map.containsKey("schemeName"))
					exchange.getOut().setHeader("schemeName", map.get("schemeName").toString());
				if (map.containsKey("regStatus"))
					exchange.getOut().setHeader("regStatus", map.get("regStatus").toString());
				if (map.containsKey("reason"))
					exchange.getOut().setHeader("reason", map.get("reason").toString());
				if (map.containsKey("evaluationOffice"))
					exchange.getOut().setHeader("evaluationOffice", map.get("evaluationOffice").toString());

				break;

			case APPROVED_POLICY_PAYMENT:
				LOGGER.debug("yes --- APPROVED_POLICY_PAYMENT");
				exchange.getOut().setHeader(APPROVED_POLICY_PAYMENT.name(), APPROVED_POLICY_PAYMENT.name());

				map = (Map<String, Object>) dto.getExtraObject();
				if (map.containsKey("firstName"))
					exchange.getOut().setHeader("firstName", map.get("firstName").toString());
				if (map.containsKey("schemeName"))
					exchange.getOut().setHeader("schemeName", map.get("schemeName").toString());
				if (map.containsKey("regStatus"))
					exchange.getOut().setHeader("regStatus", map.get("regStatus").toString());
				if (map.containsKey("amount"))
					exchange.getOut().setHeader("amount", map.get("amount").toString());
				if (map.containsKey("status"))
					exchange.getOut().setHeader("status", map.get("status").toString());
				if (map.containsKey("appRef"))
					exchange.getOut().setHeader("appRef", map.get("appRef").toString());
				if (map.containsKey("formRef"))
					exchange.getOut().setHeader("formRef", map.get("formRef").toString());
				if (map.containsKey("evaluationOffice"))
					exchange.getOut().setHeader("evaluationOffice", map.get("evaluationOffice").toString());

				break;
			/*case BILL_NEW:
				LOGGER.debug("yes --- BILL_NEW");
				exchange.getOut().setHeader(BILL_NEW.name(), BILL_NEW.name());

				map = (Map<String, Object>) dto.getExtraObject();
				if (map.containsKey("billRef")) exchange.getOut().setHeader("billRef", map.get("billRef").toString());
				if (map.containsKey("billRef"))
					exchange.getOut().setHeader("billerName", map.get("billerName").toString());
				if (map.containsKey("firstName"))
					exchange.getOut().setHeader("firstName", map.get("firstName").toString());
				if (map.containsKey("lastName"))
					exchange.getOut().setHeader("lastName", map.get("lastName").toString());

				break;
			case BILL_NOTIFICATION_BEFORE_EXPIRY:
				LOGGER.debug("yes --- BILL_NOTIFICATION_BEFORE_EXPIRY");
				exchange.getOut().setHeader(BILL_NOTIFICATION_BEFORE_EXPIRY.name(),
						BILL_NOTIFICATION_BEFORE_EXPIRY.name());
				break;
			case BILL_NOTIFICATION_AFTER_EXPIRY:
				LOGGER.debug("yes --- BILL_NOTIFICATION_AFTER_EXPIRY");
				exchange.getOut().setHeader(BILL_NOTIFICATION_AFTER_EXPIRY.name(),
						BILL_NOTIFICATION_AFTER_EXPIRY.name());
				break;*/
		}

		LOGGER.debug("requestDto toString{}", dto);
		exchange.getOut().setHeader("to", to);
		exchange.getOut().setBody(dto.getEmailBody());


//		emailSender.processEmail(dto);

//		String baseUrl = request.getScheme() + // "http"
//				"://" +                                // "://"
//				request.getServerName() +              // "myhost"
//				":" +                                  // ":"
//				request.getServerPort() +              // "80"
//				request.getContextPath();              // "/myContextPath" or "" if deployed in root context

//		String baseUrl = "http://www.billsnpay.com/supersun";
//		XNotificationUser xNotificationUser = XNotificationUser.builder()
//				.activationKey("activationKey")
//				.email("email")
//				.langKey("en")
//				.login("login")
//				.build();
//		emailSender.sendActivationEmail(xNotificationUser, baseUrl);

	}
}
