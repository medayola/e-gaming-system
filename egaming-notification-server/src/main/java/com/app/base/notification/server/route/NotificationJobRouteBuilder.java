package com.app.base.notification.server.route;


/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 11 23,2016 6:13 AM
 */

/*
@Component
public class NotificationJobRouteBuilder extends AbstractRouteBuilder {

	private static final Logger LOGGER = LoggerFactory.getLogger(NotificationJobRouteBuilder.class);

	@Autowired
	private ReminderNotificationProcessor reminderNotificationProcessor;
	@Autowired
	private com.app.base.notificationmanager.route.processor.notification.FailedNotificationProcessor failedNotificationProcessor;
//	@Autowired
//	private com.app.base.notificationmanager.route.processor.notification.InvalidNotificationProcessor invalidNotificationProcessor;
	@Autowired
	private SuccessfulNotificationProcessor successfulNotificationProcessor;
	@Autowired
	private ValidateNotificationProcessor validateNotificationProcessor;
	@Autowired
	private ProcessGenericNotificationJob processGenericNotificationJob;

	@Inject
	private NotificationJobCleanUpProcessor notificationJobCleanUpProcessor;

	@Inject
	private GetNotificationJobsProcessor getNotificationJobsProcessor;

	@Autowired
	private com.app.base.notificationmanager.route.processor.notification.CreateNotificationFixProcessor createNotificationFixProcessor;



	@Value("${cron.notification.clean.up}")
	private String notificationCleanUpCronJob;

	@Value("${cron.notification.reminder}")
	private String reminderNotificationCronJob;


	private static final String DIRECT_START_REMINDER_NOTIFICATIONS = "direct:start.reminder.notification.processors";


	private static String getDueNotificationJobs = "select n from NotificationJob n where " +
			"n.notificationDate <= CURRENT_DATE ";

	private Predicate hasEmailPayLoad =
			header(ProcessGenericNotificationJob.HEADER_HAS_EMAIL_LOAD)
					.isEqualTo(true);

	private Predicate hasSmsPayLoad =
			header(ProcessGenericNotificationJob.HEADER_HAS_SMS_LOAD)
					.isEqualTo(true);

	private Predicate isBillAlreadyPaid =
			header(ValidateNotificationProcessor.HEADER_BILL_ALREADY_PAID).isEqualTo(true);

	private Predicate isSmsNotification = header(ReminderNotificationProcessor.HEADER_NOTIFICATION_TYPE)
			.isEqualTo(AppConstant.NotificationType.SMS);

	private Predicate isEmailNotification = header(ReminderNotificationProcessor.HEADER_NOTIFICATION_TYPE)
			.isEqualTo(AppConstant.NotificationType.EMAIL);


	private static String SEDA_SEND_NOTIFICATION = "seda:send.reminder.notification";

	private static String SEDA_SUCCESS_SENT_NOTIFICATION = "seda:send.reminder.notification.success";

	protected String SUCCESS_SENT_NOTIFICATION_QUEUE = "rabbitmq://" + rabbitmqHost + ":" + rabbitPort +
			"/send.reminder.notification.success" + QUEUE_APPENDER;

	protected String SEND_NOTIFICATION_QUEUE = "rabbitmq://" + rabbitmqHost + ":" + rabbitPort +
			"/send.reminder.notification" + QUEUE_APPENDER;

	protected String NOTIFICATION_JOB_QUEUE = "rabbitmq://" + rabbitmqHost + ":" + rabbitPort +
			"/notification.job.queue" + QUEUE_APPENDER;

	@Override
	public void configure() throws Exception {

		onException(UnsupportedNotificationType.class).handled(true)
				.maximumRedeliveries(0)
				.transform()
				.simple("${exception.message}")
				.log(LoggingLevel.ERROR, "${body}");


		onException(InvalidNotificationJobException.class).handled(true)
				.maximumRedeliveries(0)
				.transform()
				.simple("${exception.message}")
				.log(LoggingLevel.ERROR, "${body}")
				.process(invalidNotificationProcessor);

		onException(Exception.class)
				.maximumRedeliveries(3).handled(true)
				//.transform()
				.log(LoggingLevel.ERROR, "${exception}")
				//.simple("${exception.message}")
				.log(LoggingLevel.ERROR, "${body}")
				.process(failedNotificationProcessor);

		//came in from the api
		from(GENERIC_NOTIFICATON_DIRECT_ENDPOINT)
				.to(GENERIC_NOTIFICATION_SEND_QUEUE).end();

		from(GENERIC_NOTIFICATION_SEND_QUEUE)
				.routeId("GENERIC_NOTIFICATION_SEND_QUEUE_ROUTE")
				.process(processGenericNotificationJob)
				.multicast().to("seda:generic.sms.processor",
				"seda:generic.email.processor");


		from("netty4:tcp://localhost:9595?textline=true")
				.routeId("notification.job.tidy.route")
					.process(createNotificationFixProcessor);


		from("seda:generic.email.processor")
				.choice()
				.when(hasEmailPayLoad)
				.process(exchange -> {
					LOGGER.debug("email pay load route active");
					GenericMailDto dto = (GenericMailDto) exchange.getIn()
							.getHeader(ProcessGenericNotificationJob.HEADER_EMAIL_PAYLOAD);

					LOGGER.debug("this is the email load {} ", dto);
					exchange.getOut().setBody(dto);

				}).to(GENERIC_EMAIL_DELIVERY_QUEUE)
				.endChoice().end();


		from("seda:generic.sms.processor")
				.choice()
				.when(hasSmsPayLoad)
				.process(exchange -> {
					LOGGER.debug("sms pay load route active");
					exchange.getOut().setBody(exchange.getIn()
							.getHeader(ProcessGenericNotificationJob.HEADER_SMS_PAYLOAD));
				}).to(GENERIC_SMS_DELIVERY_QUEUE)
				.endChoice().end();


		from("quartz2://billsnpay/notificationProcessCleaner?cron=" + notificationCleanUpCronJob)
				.process(notificationJobCleanUpProcessor);


		from("quartz2://billsnpay/reminderTimer?cron=" + reminderNotificationCronJob)
		//from("quartz2://billsnpay/reminderTimer?cron=0/30+*+*+*+*+?")
				.routeId("reminder-notification-start-route")
				.to(DIRECT_START_REMINDER_NOTIFICATIONS)
					.end();


		//route that starts the notification route proper
		from(DIRECT_START_REMINDER_NOTIFICATIONS)
				.process(getNotificationJobsProcessor)
				.split(body())
				.log(LoggingLevel.INFO, "${body}")
				//put it in a queue in order not to loose it when server is restarted
				.to("bean:preNotificationConsumeBean?method=getJob")
				.to(NOTIFICATION_JOB_QUEUE)
				.end();


		//breaking down route for persistence
		from(NOTIFICATION_JOB_QUEUE)
				.to("seda:start.notification");

				from("seda:start.notification")
						.process(validateNotificationProcessor)
				.choice()
					.when(isBillAlreadyPaid)
				.log(LoggingLevel.INFO, "user already paid, end of life")
					.endChoice()
				.otherwise()
				.to(SEDA_SEND_NOTIFICATION)
				.endChoice().end();


		from(SEDA_SEND_NOTIFICATION)
				.routeId("SEND_NOTIFICATION_QUEUE-route")
				.process(reminderNotificationProcessor)
				.choice()
				.when(isSmsNotification)
					.to(GENERIC_SMS_DELIVERY_QUEUE)
				.wireTap(SEDA_SUCCESS_SENT_NOTIFICATION).endChoice()
					.when(isEmailNotification)
				.to(GENERIC_EMAIL_DELIVERY_QUEUE)
				.wireTap(SEDA_SUCCESS_SENT_NOTIFICATION).endChoice().end();

		*/
/**
		 * sent message successfully
		 *//*


		from(SEDA_SUCCESS_SENT_NOTIFICATION)
				.routeId("SEDA_SUCCESS_SENT_NOTIFICATION-route")
				.process(successfulNotificationProcessor);

	}
}
*/
