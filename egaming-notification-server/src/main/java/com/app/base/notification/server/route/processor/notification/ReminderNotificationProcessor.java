package com.app.base.notification.server.route.processor.notification;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 11 23,2016 10:54 AM
 */
/*
@Component
public class ReminderNotificationProcessor implements Processor {

	private static Logger LOGGER = LoggerFactory.getLogger(ReminderNotificationProcessor.class);

	public static String HEADER_NOTIFICATION_TYPE = "header.notification.type";
	public static String HEADER_ORIGINAL_NOTIFICATION_OBJECT = "header.notification.original.object";

	@Inject
	public BillTransactionService billTransactionService;

	@Override
	public void process(Exchange exchange) throws Exception {
		LOGGER.debug("begin proper notification job");

		NotificationJobDto notificationJobDto = exchange.getIn().getBody(NotificationJobDto.class);
		LOGGER.debug("about to process the following notification job {} ", notificationJobDto);

		LOGGER.debug("notificationJob.getNotificationType().getId() {} ", notificationJobDto.getNotificationTypeId());
		exchange.getIn().setHeader(HEADER_ORIGINAL_NOTIFICATION_OBJECT, notificationJobDto);
		exchange.getIn().setHeader(HEADER_NOTIFICATION_TYPE, notificationJobDto.getNotificationTypeId());


		BillTransaction billTransaction =
				billTransactionService.getRepository().findOne(notificationJobDto.getBillTransactionId());


		String billerName = billTransaction.getBill().getBiller().getName();
		String billName = billTransaction.getBill().getName();

		LOGGER.debug("billerName {} -- ", billerName);
		LOGGER.debug("billName {} -- ", billName);
		
		String uniqueId = billTransaction.getMemberUniqueNumber();

		//this is the sms notification
		if (notificationJobDto.getNotificationTypeId().equals(AppConstant.NotificationType.SMS)) {

			LOGGER.debug("sms job found bout to send sms");
			//first get the user number
			String phoneNumber =
					billTransaction
							.getAppUser()
							.getAppUserDetail().getPhoneNumber();

			String message;

			if (phoneNumber == null) {

				throw new InvalidNotificationJobException("can not send sms, no phone number provided");
			}

			//if the bill has already expired
			if (billTransaction.getExpiredDate().isAfter(ZonedDateTime.now())) {
				message = "Reminder from " + billerName + ",  ( " + billName + " ) " +
						"is due for payment. please go to www.billsnpay.com/quickpay.srf?billRef=" + billTransaction.getBillReference() +
						"  to pay this bill.";
				//if the bill is yet to expire
			} else {

				message = "Reminder from " + billerName + ", ( " + billName + " )  " +
						"will soon be due for payment. please go to www.billsnpay.com/quickpay.srf?billRef=" + billTransaction.getBillReference() +
						"  to pay this bill.";
			}

			List<String> recipientList = new ArrayList<>();
			recipientList.add(phoneNumber);

			GenericSmsDto smsDto = new GenericSmsDto();
			smsDto.setMessage(message);
			smsDto.setMessageRecipientNo(recipientList);
			smsDto.setMessageId(billTransaction.getBill().getBiller().getSenderId());
			//set the new message as the body
			LOGGER.debug("sms message is {} ", smsDto);
			exchange.getIn().setBody(smsDto);

		} else if ((notificationJobDto.getNotificationTypeId().equals(AppConstant.NotificationType.EMAIL))) {

			String email = billTransaction.getAppUser().getEmail();

			if (email == null) {
				throw new InvalidNotificationJobException("can not send email, no email provided");
			}

			String message;

			LOGGER.debug("notificationJob.getBillTransaction().getExpiredDate() {}",
					billTransaction.getExpiredDate());
			//if the bill has already expired
				if (billTransaction.getExpiredDate().isAfter(ZonedDateTime.now())) {
				message = "Reminder from " + billerName + ",( " + billName + ") is due for payment. please go to www.billsnpay.com/quickpay.srf?billRef="
						+ billTransaction.getBillReference() +
						"  to pay this bill.";
				//if the bill is yet to expire
			} else {

				message = "Reminder from " + billerName + ",( " + billName + ") will soon be due for payment. please go to www.billsnpay.com/quickpay.srf?billRef="
						+billTransaction.getBillReference() +
						"  to pay this bill.";
			}

			List<String> emailReciepientList = new ArrayList<>();

			emailReciepientList.add(email);

			//subject changed to include biller name
			String subject = billerName +  " Bill Reminder";


			LOGGER.debug("before exchange");
			//set the message as the body
			exchange.getIn().setBody(GenericMailDto.builder()
					.emailBody(message)
					.emailRecipients(emailReciepientList)
					.notificationTemplateType(AppConstant.NotificationTemplateType.BILL_NOTIFICATION_BEFORE_EXPIRY)
					.emailSubject(subject).build());

		} else {

			LOGGER.error("unknown notification");
			throw new UnsupportedNotificationType("Sorry, we do not currently support this notification type");
		}
	}
}


*/
