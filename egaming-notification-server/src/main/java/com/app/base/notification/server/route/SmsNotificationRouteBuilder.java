package com.app.base.notification.server.route;


import com.app.base.notification.server.route.processor.AbstractRouteBuilder;
import com.app.base.notification.server.route.processor.sms.SmsProcessor;
import org.apache.camel.LoggingLevel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.inject.Inject;

import static com.app.base.notification.server.util.MessagingConstant.GENERIC_SMS_DIRECT_ENDPOINT;


/**
 * author   : Clement Nosariemen Ojo
 * email    : clement.ojo@live.com, clement.ojo@cwlgroup.com
 * date     : February 23, 2016  2:35 PM
 */
@Component
public class SmsNotificationRouteBuilder extends AbstractRouteBuilder {

	private static final Logger LOGGER = LoggerFactory.getLogger(SmsNotificationRouteBuilder.class);

	@Inject
	private SmsProcessor transformationBean;



	/**
	 * invoice - an invoice is sent to users once a bill is uploaded
	 * receipt notification -  is sent to the user once the bill is paid and confirmed
	 *
	 * passwrd reset - when the user resets his password
	 * account activation email-
	 * user creation email-
	 *
	 * bill notification - before expiry
	 * bill notification - after expiry
	 *
	 *
	 * settlement report...
	 * send that by excel
	 * name number acct paid
	 */


	//@formatter:off
    @Override
    public void configure() throws Exception {
        //try to resend email
        onException(Exception.class).routeId("SmsNotificationRouteBuilder-Exception")
                .log(LoggingLevel.ERROR, "The system could not send " +
                        "sms as it encountered SmsNotificationRouteBuilder-Exception error : " + simple("${exception.stacktrace}") +
                        "\n${exception.message}\n\n sending message to queue")
                .maximumRedeliveries(10)
                .redeliveryDelay(5000)
                .handled(true)
                .to(GENERIC_SMS_DELIVERY_FAILURE_QUEUE)
                .transform()
                .simple("${exception.message}")
                .log(LoggingLevel.ERROR, "${body}")
                .log(LoggingLevel.ERROR, "\n########## MESSAGE COULD NOT BE DELIVERED #################\n")
                .end();


        //##################### ######## GENERIC_SMS_DIRECT_ENDPOINT STARTED ##################### ########
        from(GENERIC_SMS_DIRECT_ENDPOINT)
                .routeId(GENERIC_SMS_DIRECT_ENDPOINT + "-sms-sender-route")
                .log(LoggingLevel.INFO, "\n ABOUT SENDING SMS TO GENERIC_SMS_DELIVERY_QUEUE \n ${body} \n\n")
                //needed to wire tap incase the connection to the queue is slow
                .wireTap(GENERIC_SMS_DELIVERY_QUEUE)
                .log(LoggingLevel.INFO, "\n########## THIS IS AFTER THE WIRETAP TO THE QUEUE #################\n")
                //this is needed to respond to the person who initiated the request
                .log(LoggingLevel.INFO, "\n########## MESSAGE LEAVING AND RETURNING TO API CALLER #################\n")
                .end();
        //##################### ######## GENERIC_SMS_DIRECT_ENDPOINT ENDED ##################### ########




        //##################### ######## GENERIC_SMS_DELIVERY_QUEUE STARTED ##################### ########
        from(GENERIC_SMS_DELIVERY_QUEUE)
                .routeId(GENERIC_SMS_DELIVERY_QUEUE+"-send-sms-route2").autoStartup(true)
                .log(LoggingLevel.INFO, "\n########## GENERIC_SMS_DELIVERY_QUEUE STARTED #################\n")
                .to("log:output")
                .bean(transformationBean, "processSms")
                .log("Finished sending new message -- ")
                .log(LoggingLevel.INFO, "\n########## GENERIC_SMS_DELIVERY_QUEUE ENDED #################\n")
                .end();
        //##################### ######## GENERIC_SMS_DELIVERY_QUEUE ENDED ##################### ########




        //##################### ######## GENERIC_SMS_DELIVERY_FAILURE_QUEUE STARTED ##################### ########
        from(GENERIC_SMS_DELIVERY_FAILURE_QUEUE).routeId("GENERIC_SMS_DELIVERY_FAILURE_QUEUE")
                .log(LoggingLevel.INFO,
                        "\n STARTED GENERIC_SMS_DELIVERY_FAILURE_QUEUE " +
                                " TO GENERIC_SMS_DELIVERY_QUEUE SENDER \n")
                .delay(1000)
                .to(GENERIC_SMS_DELIVERY_QUEUE)
                .log(LoggingLevel.INFO,
                        "\n FINISHED SENDING GENERIC_SMS_DELIVERY_FAILURE_QUEUE" +
                                " TO GENERIC_SMS_DELIVERY_QUEUE MAIL SENDER \n")
                .end();
        //##################### ######## GENERIC_SMS_DELIVERY_FAILURE_QUEUE ENDED ##################### ########

    }
    //@formatter:on

}
