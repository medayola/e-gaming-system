package com.app.base.notification.server.route.processor.notification;


/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 11 25,2016 7:23 AM
 */
/*
@Component
public class ProcessGenericNotificationJob implements Processor {

    private static Logger LOGGER = LoggerFactory.getLogger(ProcessGenericNotificationJob.class);

    @Autowired
    private XUserService xUserService;

    @Autowired
    private BillTransactionService billTransactionService;

    public static String HEADER_NOTIFICATION_TYPE = "header.notification.type";
    public static String HEADER_HAS_SMS_LOAD = "header.has.sms.load";
    public static String HEADER_HAS_EMAIL_LOAD = "header.has.email.load";
    public static String HEADER_SMS_PAYLOAD = "sms.payload";
    public static String HEADER_EMAIL_PAYLOAD = "email.payload";

    @Override
    public void process(Exchange exchange) throws Exception {

        GenericNotificationDto job =
                exchange.getIn().getBody(GenericNotificationDto.class);

        LOGGER.debug("about to process the following job {} ", job);

        //first check what kind of job it is
        Optional<AppUserDetail> appUserDetailOptional = xUserService.findByUserId(job.getRecipientUserId());

        LOGGER.debug("after finding the user b user id ");

        BillTransaction billTransaction = null;

        //get the transaction id if there was a transaction attached to it
        if(job.getNotificationJobDto().getBillTransactionId() != null){

            LOGGER.debug("getting the bill transaction from the database, since a non ull value was passed {} ",

                    job.getNotificationJobDto().getBillTransactionId());


            Optional<BillTransaction> billTransactionOptional =
                    billTransactionService.findByID(job.getNotificationJobDto().getBillTransactionId());

            if(!billTransactionOptional.isPresent()){
                LOGGER.debug("original bill transaction was not found for id {} ",
                        job.getNotificationJobDto().getBillTransactionId());
            }
            billTransaction = billTransactionOptional.get();

            LOGGER.debug("found the bill transaction {} ", billTransaction);
        }

        LOGGER.debug("setting the notification type header for the notification job");
        exchange.getIn().setHeader(HEADER_NOTIFICATION_TYPE,
                job.getNotificationJobDto().getNotificationTypeId());


        String email = appUserDetailOptional.get().getAppUser().getEmail();
        String phoneNumber = appUserDetailOptional.get().getPhoneNumber();


        //build the options
        Map<String, String> map = new HashMap<>();
        if(job.getToken() != null) map.put("token", job.getToken());
        map.put("firstName", appUserDetailOptional.get().getFirstName());
        map.put("lastName", appUserDetailOptional.get().getLastName());

        List<String> emailReciepientList = new ArrayList<>();
        emailReciepientList.add(email);
        */
/*emailReciepientList.add("chidum.ekwueme@cwg-plc.com");
        emailReciepientList.add("chidumekwueme@hotmail.co.uk");
        emailReciepientList.add("clement.ojo@live.com");
        emailReciepientList.add("clement.ojo@cwg-plc.com");
        emailReciepientList.add("josleke@gmail.com");*//*


        LOGGER.debug("after setting the header notification type");
        //check what type of message was called
        if(job.getNotificationJobDto().getNotificationTypeId()
                .equals(AppConstant.NotificationType.SYSTEM_NEW_CONSUMER)){

            //email pay load required for type new user
            exchange.getIn().setHeader(HEADER_HAS_EMAIL_LOAD, true);

            if(email == null){
                throw new InvalidNotificationJobException("can not send email, no email provided");
            }

            String subject = "Welcome to Billsnpay";

            GenericMailDto genericMailDto = GenericMailDto.builder()
                    .emailSubject(subject)
                    .extraObject(map)
                    .emailRecipients(emailReciepientList)
                    .notificationTemplateType(AppConstant.NotificationTemplateType.ACCOUNT_ACTIVATION)
                    .build();

            //add the email payload
            exchange.getIn().setHeader(HEADER_EMAIL_PAYLOAD, genericMailDto);

        }
        //check if it is a new bill alert
        else if(job.getNotificationJobDto().getNotificationTypeId()
                .equals(AppConstant.NotificationType.SYSTEM_NEW_BILL)){

            //email pay load required for type new user
            exchange.getIn().setHeader(HEADER_HAS_EMAIL_LOAD, true);
            exchange.getIn().setHeader(HEADER_HAS_SMS_LOAD, true);

            if(email == null){
                throw new InvalidNotificationJobException("can not send email, no email provided");
            }

            if(billTransaction != null){

                map.put("billRef", billTransaction.getBillReference());
                map.put("billerName", billTransaction.getBill().getBiller().getName());

            }

            String subject = "New Bill Notification";
            GenericMailDto genericMailDto = GenericMailDto.builder()
                    .emailSubject(subject)
                    .extraObject(map)
                    .emailRecipients(emailReciepientList)
                    .notificationTemplateType(AppConstant.NotificationTemplateType.BILL_NEW)
                    .build();

            //add the email payload
            exchange.getIn().setHeader(HEADER_EMAIL_PAYLOAD, genericMailDto);


            LOGGER.debug("set the sms payload");

            List<String> recipientList = new ArrayList<>();
            recipientList.add(phoneNumber);

            String message = " just added a new bill to your account, " +
                            "please go to www.billsnpay.com to view this bill and pay ";

            if(billTransaction != null ){

                message = billTransaction.getBill().getBiller().getName() + message;
            }

            GenericSmsDto smsDto = new GenericSmsDto();
            smsDto.setMessage(message);
            smsDto.setMessageRecipientNo(recipientList);
            smsDto.setMessageId(billTransaction.getBill().getBiller().getSenderId());
            //set the new message as the body
            exchange.getIn().setBody(smsDto);

            LOGGER.debug("sms about to send is {} ", smsDto);

            exchange.getIn().setHeader(HEADER_SMS_PAYLOAD, smsDto);

        }

    }
}
*/
