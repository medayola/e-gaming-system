package com.app.base.notification.server.route.processor.notification;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 11 23,2016 12:01 PM
 */

/*
@Component
public class SuccessfulNotificationProcessor implements Processor{

    private static Logger LOGGER = LoggerFactory.getLogger(SuccessfulNotificationProcessor.class);

    @Autowired
    private NotificationHistoryService notificationHistoryService;

    @Autowired
    private NotificationJobService notificationJobService;

    @Autowired
    private XUserService xUserService;

    @Inject
    public BillTransactionService billTransactionService;

    @Inject
    public NotificationTypeService notificationTypeService;
    @Override
    public void process(Exchange exchange) throws Exception {

        NotificationJobDto originalNotificationJob = (NotificationJobDto) exchange.getIn()
                .getHeader(ReminderNotificationProcessor.HEADER_ORIGINAL_NOTIFICATION_OBJECT);

        LOGGER.debug("about to get the original notification job from the header {} ",
                originalNotificationJob);

        LOGGER.debug("find formal notification job and delete");

        Optional<NotificationJob> previous
                        = notificationJobService.findByID(originalNotificationJob.getId());

        LOGGER.debug("about deleting previous job");
        notificationJobService.getRepository().delete(previous.get());
        LOGGER.debug("finished deleting previous job");

        //get the system user
        LOGGER.debug("about getting the default system user");
        //save notification job as new


        BillTransaction billTransaction = billTransactionService.getRepository().findOne(originalNotificationJob.getBillTransactionId());

        NotificationType notificationType = notificationTypeService.getRepository()
                .findOne(originalNotificationJob.getNotificationTypeId());

            NotificationHistory notificationHistory = NotificationHistory.builder()
                    .billTransaction(billTransaction)
                    .notificationDate(originalNotificationJob.getNotificationDate())
                    .notificationType(notificationType)
                    .status(AppConstant.NEW_ENTITY)
                    .build();

            LOGGER.debug("about to save the notification history object");
            notificationHistoryService.saveNew(notificationHistory,
                    xUserService.getSystemAsCurrentLoggedInUser());
            //check for job next schedule

            LOGGER.debug("calculating time for next job");
        //:TODO dont know why i did this here, changing this to come from db now
            int frequency = 2;

            frequency =
                   billTransaction.getBill().getBillNotificationFrequency();

            ZonedDateTime nextNotificationDate = ZonedDateTime.now().plusDays(frequency);

            //build and create the next job to be sent
            LOGGER.debug("building next notification job to be sent");

            NotificationJob nextJob = NotificationJob.builder()
                    .billTransaction(billTransaction)
                    .notificationDate(nextNotificationDate)
                    .notificationType(notificationType)
                    .status(AppConstant.NEW_ENTITY)
                    .build();


        LOGGER.debug("about to save the next alert job");
        notificationJobService.saveNew(nextJob, xUserService.getSystemAsCurrentLoggedInUser());

        //originalNotificationJob.getBillTransaction().getBill().getBillNotificationFrequency();



    }
}
*/
