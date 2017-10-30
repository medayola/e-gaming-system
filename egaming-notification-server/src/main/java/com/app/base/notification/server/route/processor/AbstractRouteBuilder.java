package com.app.base.notification.server.route.processor;


import com.cwg.egaming.domain.util.AppConstant;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.beans.factory.annotation.Value;

/**
 * Base class for routes. Contains global exception handler.
 *
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: December 03, 2016  8:13 PM
 * -------------------------------------------------------------
 */
public abstract class AbstractRouteBuilder extends RouteBuilder {

	@Value("${camel.env}")
	private String camelEnv;

	@Value("${camel.alert.email}")
	private String camelAlertEmail;

	@Value("${email.host}")
	private String mailHost;

	@Value("${email.from}")
	private String mailFrom;

	@Value("${rabbitmq.port}")
	protected int rabbitPort;

	@Value("${rabbitmq.host}")
	protected String rabbitmqHost;

	protected String SEDA_SEND_MULTIPLE_GENERIC_EMAILS = "seda:send.multiple.emails";

	protected String QUEUE_APPENDER = "?connectionFactory=#rabbitMqConnectionFactory";

	protected String GENERIC_SMS_DELIVERY_QUEUE = "rabbitmq://" + rabbitmqHost + ":" +
			rabbitPort + "/generic.sms.delivery.queue" + QUEUE_APPENDER;

	protected String GENERIC_SMS_DELIVERY_FAILURE_QUEUE = "rabbitmq://" + rabbitmqHost +
			":" + rabbitPort + "/generic.sms.delivery.failure.queue" + QUEUE_APPENDER;

	protected String GENERIC_EMAIL_DELIVERY_QUEUE = "rabbitmq://" + rabbitmqHost + ":" + rabbitPort +
			"/generic.email.delivery.queue" + QUEUE_APPENDER;

	protected String GENERIC_EMAIL_DELIVERY_FAILURE_QUEUE = "rabbitmq://" + rabbitmqHost + ":" +
			rabbitPort + "/generic.email.delivery.failure.queue" + QUEUE_APPENDER;

	public String GENERIC_NOTIFICATION_SEND_QUEUE = "rabbitmq://" + rabbitmqHost + ":" +
			rabbitPort + "/" + AppConstant.NotificationRoute.IMMEDIATE + QUEUE_APPENDER;


}