package com.app.base.notification.server.route.processor.notification;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 16,2017 6:11 PM
 * this component is used only as a fix for when notifications where not created
 * automaticaly on transaction creation
 */
/*
@Component
public class CreateNotificationFixProcessor implements Processor {

    private static Logger LOGGER = LoggerFactory.getLogger(CreateNotificationFixProcessor.class);

    @Autowired
    private XNotificationService xNotificationService;

    @Autowired
    private XUserService xUserService;

    @Autowired
    private BillTransactionService billTransactionService;

    @Autowired
    private XBillTransactionService xBillTransactionService;

    @Override
    public void process(Exchange exchange) throws Exception {

        String mode = exchange.getIn().getBody(String.class);

        LOGGER.debug("this is the mode {} ", mode);

        if(mode.equals("fix-notifications")){

            fixNotifications();

        }else if(mode.equals("resend-user-emails")){

            resendUserCreationEmails();
        }

    }

    private void resendUserCreationEmails(){

        LOGGER.debug("about to resend activation emails");


        xBillTransactionService.resendUserActivationEmails();
    }

    private void fixNotifications(){

        //first get all unpaid bill transactions in the system
        LOGGER.debug("finding all bill transactions that are unpaid from the system");

        try{

            Optional<List<BillTransaction>> billTransactionList =
                    billTransactionService.getRepository()
                            .findAllBillTransactionByStatus(AppConstant.PaymentStatus.NOT_PAID);


            if(billTransactionList.isPresent()){

                LOGGER.debug("looping thru all the transactions to create the notification record if exists");

                for(BillTransaction billTransaction : billTransactionList.get()){

                    LOGGER.debug("attempting to create bill transaction for the following bill transaction " +
                            " {} " , billTransaction.getId());

                    xNotificationService.createBillTransactionNotification(billTransaction,
                            xUserService.getSystemAsCurrentLoggedInUser(), false);
                }
            }
        }catch (Exception e){

            e.printStackTrace();
            LOGGER.error(e.getMessage());
        }
    }
}
*/
