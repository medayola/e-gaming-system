package com.app.base.notification.server.route.processor.notification;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 11 23,2016 10:14 AM
 */

/*
@Component
public class ValidateNotificationProcessor implements Processor {

    private static Logger LOGGER = LoggerFactory.getLogger(ValidateNotificationProcessor.class);

    public static String HEADER_BILL_ALREADY_PAID = "header.bill.already.paid.for";

    @Inject
    public BillTransactionService billTransactionService;

    @Override
    public void process(Exchange exchange) throws Exception {

        NotificationJobDto notificationJobDto = exchange.getIn().getBody(NotificationJobDto.class);
        LOGGER.debug("about to send the following notification {} ", notificationJobDto);

        BillTransaction billTransaction =
                billTransactionService.getRepository().findOne(notificationJobDto.getBillTransactionId());

       // BillTransaction billTransaction = notificationJob.getBillTransaction();
        LOGGER.debug("found bill transaction {} ", billTransaction);
        LOGGER.debug("{} -  notification job to be sent is {} ",billTransaction.getBillReference(),
                notificationJobDto);


        exchange.getIn().setHeader(HEADER_BILL_ALREADY_PAID, false);
        exchange.getOut().setHeader(HEADER_BILL_ALREADY_PAID, false);

        LOGGER.debug("payment status {} ", billTransaction.getPaymentStatus().getType());

        //first check if the user has paid the bill or if he paid online or if the transaction has been canceled
        if(billTransaction.getPaymentStatus().getId().equals(AppConstant.PaymentStatus.PAID) ||
                billTransaction.getPaymentStatus().getId().equals(AppConstant.PaymentStatus.PAID_OFFLINE) ||
                billTransaction.getStatus().equals(AppConstant.DELETE_ENTITY)){

            exchange.getIn().setHeader(HEADER_BILL_ALREADY_PAID, true);
            exchange.getOut().setHeader(HEADER_BILL_ALREADY_PAID, true);
            LOGGER.debug(" {} - bill transaction has already been paid before", billTransaction.getBillReference());
        }else{
            LOGGER.debug("valid notification will send a notification to user");
        }

        exchange.getOut().setBody(notificationJobDto);
        exchange.getIn().setBody(notificationJobDto);

    }
}
*/
