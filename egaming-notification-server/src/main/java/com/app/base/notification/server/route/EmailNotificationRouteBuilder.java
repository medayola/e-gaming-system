package com.app.base.notification.server.route;


import com.app.base.notification.server.route.processor.AbstractRouteBuilder;
import com.app.base.notification.server.route.processor.mail.EmailProcessor;
import com.app.base.notification.server.util.MessagingConstant;
import com.cwg.egaming.domain.util.AppConstant;
import org.apache.camel.LoggingLevel;
import org.apache.camel.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.inject.Inject;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 20, 2016  1:55 AM
 * -------------------------------------------------------------
 */
@Component
public class EmailNotificationRouteBuilder extends AbstractRouteBuilder {

	private static final Logger LOGGER = LoggerFactory.getLogger(EmailNotificationRouteBuilder.class);
	@Inject EmailProcessor emailProcessor;

	private Predicate isAccountActivation = header(AppConstant.NotificationTemplateType.ACCOUNT_ACTIVATION.name())
			.isEqualTo(AppConstant.NotificationTemplateType.ACCOUNT_ACTIVATION.name());

	private Predicate isStakeholderRegistration = header(AppConstant.NotificationTemplateType.STAKEHOLDER_REGISTRATION.name())
			.isEqualTo(AppConstant.NotificationTemplateType.STAKEHOLDER_REGISTRATION.name());

	private Predicate isApprovedPolicyPayment = header(AppConstant.NotificationTemplateType.APPROVED_POLICY_PAYMENT.name())
			.isEqualTo(AppConstant.NotificationTemplateType.APPROVED_POLICY_PAYMENT.name());

	private Predicate isEmailValid = header(AppConstant.NotificationTemplateType.EMAIL_CONFIRMATION_CODE.name())
			.isEqualTo(AppConstant.NotificationTemplateType.EMAIL_CONFIRMATION_CODE.name());


	private Predicate isTenderDocument = header(AppConstant.NotificationTemplateType.TENDER_DOCUMENT.name())
			.isEqualTo(AppConstant.NotificationTemplateType.TENDER_DOCUMENT.name());


	/*private Predicate isConsumerPaid = header(AppConstant.NotificationTemplateType.CONSUMER_PAID.name())
			.isEqualTo(AppConstant.NotificationTemplateType.CONSUMER_PAID.name());


	private Predicate isNewBill = header(AppConstant.NotificationTemplateType.BILL_NEW.name())
			.isEqualTo(AppConstant.NotificationTemplateType.BILL_NEW.name());

	private Predicate isNotificationBeforeExpiry
			= header(AppConstant.NotificationTemplateType.BILL_NOTIFICATION_BEFORE_EXPIRY.name())
			.isEqualTo(AppConstant.NotificationTemplateType.BILL_NOTIFICATION_BEFORE_EXPIRY.name());

	private Predicate isNotificationAfterExpiry
			= header(AppConstant.NotificationTemplateType.BILL_NOTIFICATION_AFTER_EXPIRY.name())
			.isEqualTo(AppConstant.NotificationTemplateType.BILL_NOTIFICATION_AFTER_EXPIRY.name());*/

	private Predicate isPaymentReceipt = header(AppConstant.NotificationTemplateType.PAYMENT_RECEIPT.name())
			.isEqualTo(AppConstant.NotificationTemplateType.PAYMENT_RECEIPT.name());

	private Predicate isInvoice = header(AppConstant.NotificationTemplateType.INVOICE.name())
			.isEqualTo(AppConstant.NotificationTemplateType.INVOICE.name());

	private Predicate isContactUs = header(AppConstant.NotificationTemplateType.CONTACT_US.name())
			.isEqualTo(AppConstant.NotificationTemplateType.CONTACT_US.name());

	private Predicate isPasswordReset = header(AppConstant.NotificationTemplateType.PASSWORD_RESET.name())
			.isEqualTo(AppConstant.NotificationTemplateType.PASSWORD_RESET.name());

	private Predicate isSettlementReport = header(AppConstant.NotificationTemplateType.SYSTEM_SETTLEMENT_REPORT.name())
			.isEqualTo(AppConstant.NotificationTemplateType.SYSTEM_SETTLEMENT_REPORT.name());

	private Predicate isEmptySettlementReport = header(AppConstant.NotificationTemplateType.SYSTEM_EMPTY_SETTLEMENT_REPORT.name())
			.isEqualTo(AppConstant.NotificationTemplateType.SYSTEM_EMPTY_SETTLEMENT_REPORT.name());


	private Predicate isSettlementReceipt = header(AppConstant.NotificationTemplateType.SETTLEMENT_RECEIPT.name())
			.isEqualTo(AppConstant.NotificationTemplateType.SETTLEMENT_RECEIPT.name());

	private Predicate isTranasactionAlert = header(AppConstant.NotificationTemplateType.TRANSACTION_ALERT.name())
			.isEqualTo(AppConstant.NotificationTemplateType.TRANSACTION_ALERT.name());


	//@formatter:off
    @Override
    public void configure() throws Exception {
        //try to resend email
        onException(Exception.class).routeId("EmailNotificationRouteBuilder-Exception")
                .log(LoggingLevel.ERROR, "The system could not send " +
                        "mail as it encountered EmailNotificationRouteBuilder-Exception error : \n " + simple("${exception.stacktrace}") +
                        "\n ${exception.message} \n\nsending email to queue")
                .maximumRedeliveries(2)
                .redeliveryDelay(5000)
                .handled(true)
                .to(GENERIC_EMAIL_DELIVERY_FAILURE_QUEUE)
                .transform()
                .simple("${exception.message}")
                .log(LoggingLevel.ERROR, "${body}")
                .log(LoggingLevel.ERROR, "\n########## EMAIL COULD NOT BE DELIVERED #################\n")
                .end();



		from(MessagingConstant.GENERIC_MULTI_EMAIL_DIRECT_ENDPOINT)
				.routeId(MessagingConstant.GENERIC_MULTI_EMAIL_DIRECT_ENDPOINT + "-mail-sender-route")
				.log(LoggingLevel.INFO, "\n ABOUT SENDING MESSAGES TO THE GENERIC MAIL ENDPOINT \n ${body} \n\n")
					.wireTap(SEDA_SEND_MULTIPLE_GENERIC_EMAILS)
						.log(LoggingLevel.INFO, "\n########## THIS IS AFTER THE WIRETAP TO THE QUEUE #################\n")
						//this is needed to respond to the person who initiated the request
						.log(LoggingLevel.INFO, "\n########## MESSAGE LEAVING AND RETURNING TO API CALLER #################\n")
				.end();

		from(SEDA_SEND_MULTIPLE_GENERIC_EMAILS)
				.split(body())
					.to(GENERIC_EMAIL_DELIVERY_QUEUE);


        from(MessagingConstant.GENERIC_EMAIL_DIRECT_ENDPOINT)
		        .routeId(MessagingConstant.GENERIC_EMAIL_DIRECT_ENDPOINT + "-mail-sender-route")
                .log(LoggingLevel.INFO, "\n ABOUT SENDING MESSAGE TO THE GENERIC MAIL QUEUE \n ${body} \n\n")
                        //needed to wire tap incase if the connection to the queue is slow
//                .wireTap(MessagingConstant.GENERIC_EMAIL_DELIVERY_QUEUE)
		        .wireTap(GENERIC_EMAIL_DELIVERY_QUEUE)
                .log(LoggingLevel.INFO, "\n########## THIS IS AFTER THE WIRETAP TO THE QUEUE #################\n")
                        //this is needed to respond to the person who initiated the request
                .log(LoggingLevel.INFO, "\n########## MESSAGE LEAVING AND RETURNING TO API CALLER #################\n")
                .end();

	    /**
         * this picks from the queue and sends to the email processor
         */
        from(GENERIC_EMAIL_DELIVERY_QUEUE)
                .autoStartup(true).routeId("generic.email.delivery.queue_start_route")
                  .log(LoggingLevel.INFO, "########## PICKING FROM THE QUEUE AND SENDING TO EmailProcessor #################")

		        .process(emailProcessor)
                .to("log:output")
		        .choice()
		            .when(isPasswordReset)
		                .log(LoggingLevel.INFO, "this is -isPasswordReset")
						.to("freemarker:/template/mail/_password_reset.ftl").endChoice()

		            .when(isContactUs)
		                .log(LoggingLevel.INFO, "this is -isContactUs")
						.to("freemarker:/template/mail/_contact_us.ftl").endChoice()

		            .when(isInvoice)
		                .log(LoggingLevel.INFO, "this is -isInvoice")
						.to("freemarker:/template/mail/test.ftl").endChoice()

		            .when(isAccountActivation)
		                .log(LoggingLevel.INFO, "this is -isAccountActivation")
						.to("freemarker:/template/mail/_account_activation.ftl").endChoice()

					.when(isSettlementReport)
						.log(LoggingLevel.INFO, "this is -isSettlementReport")
						.to("freemarker:/template/mail/_settlement_report.ftl").endChoice()

					.when(isEmptySettlementReport)
						.log(LoggingLevel.INFO, "this is -isEmptySettlementReport")
						.to("freemarker:/template/mail/_empty_settlement_report.ftl").endChoice()

					.when(isSettlementReceipt)
						.log(LoggingLevel.INFO, "this is -isSettlementReceipt")
						.to("freemarker:/template/mail/_beneficiary_settlement_receipt.ftl").endChoice()

					.when(isStakeholderRegistration)
						.log(LoggingLevel.INFO, "this is -isStakeholderRegistration")
						.to("freemarker:/template/mail/_registration_review_alert.ftl").endChoice()

					.when(isApprovedPolicyPayment)
						.log(LoggingLevel.INFO, "this is -isApprovedPolicyPayment")
						.to("freemarker:/template/mail/_application_review_alert.ftl").endChoice()


		            /*.when(isNewBill)
		                .log(LoggingLevel.INFO, "this is - new_bill")
						.to("freemarker:/template/mail/_new_bill.ftl").endChoice()

					.when(isConsumerPaid)
					.log(LoggingLevel.INFO, "this is an alert to the biller of bill payment")
					.to("freemarker:/template/mail/_consumer_paid_alert.ftl").endChoice()*/

				.when(isTranasactionAlert)
					.log(LoggingLevel.INFO, "this is an alert to the biller of bill payment")
					.to("freemarker:/template/mail/_transaction_alert.ftl").endChoice()

				.when(isEmailValid)
					.log(LoggingLevel.INFO, "this is an alert to the biller of bill payment")
					.to("freemarker:/template/mail/_email_confirmation_code.ftl").endChoice()

				.when(isTenderDocument)
					.log(LoggingLevel.INFO, "this is an alert to the bidder of tender document")
					.to("freemarker:/template/mail/_tender_document.ftl").endChoice()



				//isConsumerPaid
		            /*.when(isNotificationBeforeExpiry)
		                .log(LoggingLevel.INFO, "this is -isNotificationBeforeExpiry")
						.to("freemarker:/template/mail/_notification_before_expiry.ftl").endChoice()
					.when(isNotificationAfterExpiry)
		                .log(LoggingLevel.INFO, "this is -isNotificationAfterExpiry")
                        .to("freemarker:/template/mail/notification-after-expiry.ftl").endChoice()*/

					.when(isPaymentReceipt)
		                .log(LoggingLevel.INFO, "this is -isPaymentReceipt")
                        .to("freemarker:/template/mail/_payment_receipt.ftl").endChoice()

		            .otherwise()
		                .log(LoggingLevel.INFO, "this is -otherwise")
		                .to("freemarker:/template/mail/generic-mail-no-content.ftl").endChoice()
		        .end()

                //.to("log:This is the body -- ${body}")
                .to("smtp://{{email.host}}:{{email.port}}?password={{email.password}}" +
                        "&username={{email.username}}" +
		                "&contentType=text/html" +
                        "&from={{email.from}}" +
		                "&mail.smtp.ssl.trust={{email.host}}" +
		                //"&subject=BillsNPay account activation" +
                        "&debugMode=true" +
		                "&mail.smtp.starttls.enable=true" +
		                "&mail.smtp.auth=true")

		        .log("Finished sending email -- ")
		        .log(LoggingLevel.INFO, "########## THIS IS AFTER THE EmailProcessor #################\n")
				.end();
        //##################### ######## GENERIC_EMAIL_NO_DEFAULT_CONTENT_DIRECT_ENDPOINT STARTED ##################### ########
    }
    //@formatter:on

}
