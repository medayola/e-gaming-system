package com.app.base.notification.server.route.processor.notification;/*
package com.app.base.notification.server.route.processor.notification;


import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.inject.Inject;
import java.util.List;

*/
/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 01 26,2017 1:40 AM
 *//*

@Component
public class GetNotificationJobsProcessor implements Processor {

    private static Logger LOGGER = LoggerFactory.getLogger(GetNotificationJobsProcessor.class);

    @Inject private NotificationJobService notificationJobService;

    @Override
    public void process(Exchange exchange) throws Exception {

        LOGGER.debug("about to get the notification jobs to be sent");
        List<NotificationJob> jobs = notificationJobService
                                .getRepository().findPendingNotificationJobs();
        LOGGER.debug("size of found notifications is {} ", jobs.size());

        exchange.getOut().setBody(jobs);
    }
}
*/
