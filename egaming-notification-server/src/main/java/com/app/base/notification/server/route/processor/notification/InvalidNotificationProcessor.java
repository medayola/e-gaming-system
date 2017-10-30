package com.app.base.notificationmanager.route.processor.notification;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * @author .: Chukwudum Ekwueme
 * @email ..: chidumekwueme@gmail.com, chukwudum.ekwueme@cwlgroup.com
 * @created : 11 23,2016 12:01 PM
 */

@Component
public class InvalidNotificationProcessor implements Processor{

    private static Logger LOGGER = LoggerFactory.getLogger(InvalidNotificationProcessor.class);
    @Override
    public void process(Exchange exchange) throws Exception {

        LOGGER.error("this is an invalid error that happened");
    }
}
