package com.app.base.notification.server;

import com.app.base.notification.server.dto.GenericMailDto;
import com.app.base.notification.server.dto.GenericSmsDto;
import com.cwg.cip.domain.util.AppConstant;
import org.apache.camel.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static com.cwg.cip.service.config.util.MessagingConstant.GENERIC_EMAIL_DIRECT_ENDPOINT;
import static com.cwg.cip.service.config.util.MessagingConstant.GENERIC_SMS_DIRECT_ENDPOINT;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 6/16/17
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = NotificationAppServer.class)
public class NotificationSvrTest {

    @Produce(uri = GENERIC_EMAIL_DIRECT_ENDPOINT)
    ProducerTemplate sendGenericMailAlertProducerTemplate;

    @Produce(uri = GENERIC_SMS_DIRECT_ENDPOINT)
    ProducerTemplate sendGenericSmsAlertProducerTemplate;

    @Test
    public void contextLoads() {

    }

    @Test
    public void testSendMailForAccountActivation() {

        Exchange exchange = sendGenericMailAlertProducerTemplate.send(new Processor() {
            public void process(Exchange exchange) throws Exception {
                exchange.setPattern(ExchangePattern.InOnly);
                Message inMessage = exchange.getIn();

                final Map<String, String> map = new HashMap<>();
//                map.put("userName", "kabiru.musa");
                map.put("firstName", "Kabiru Musa "+ZonedDateTime.now());
//                map.put("policyHolder", "The Policy Holder Name");
//                map.put("token", "The Policy Holder Name");
                map.put("schemeName", "The Policy Holder Name");
                map.put("regStatus", "The Policy Holder Name");
                map.put("reason", "The Policy Holder Name");
                map.put("evaluationOffice", "Kabiru");


                GenericMailDto genericMailDto = GenericMailDto.builder()
						.notificationTemplateType(AppConstant.NotificationTemplateType.APPROVED_POLICY_PAYMENT)
//						.notificationTemplateType(AppConstant.NotificationTemplateType.ACCOUNT_ACTIVATION)
//                        .notificationTemplateType(AppConstant.NotificationTemplateType.INVOICE)
                        .emailBody("this is the email body")
//						.emailRecipients(Arrays.asList("clement.ojo@icloud.com","josiah.adetayo@cwg-plc.com"))
                        .emailRecipients(Arrays.asList("josiah.adetayo@cwg-plc.com"))
                        .emailSubject("New User Creation Notification")
                        .extraObject(map)
                        .build();
                inMessage.setBody(genericMailDto);
            }
        });
    }

    @Test
    public void testSendSms() {

        Exchange exchange = sendGenericSmsAlertProducerTemplate.send(new Processor() {
            public void process(Exchange exchange) throws Exception {
                exchange.setPattern(ExchangePattern.InOnly);
                Message inMessage = exchange.getIn();

                GenericSmsDto genericSmsDto
                        = GenericSmsDto.builder()
                        .messageId("Hakunatata0123")
                        .message("THIS IS THE MESSAGE @ "+ ZonedDateTime.now())
                        .messageRecipientNo(Arrays.asList("08075511649","08140778866","08053266755",
                                "08091871598"))
                        .build();

                inMessage.setBody(genericSmsDto);
            }
        });
    }
}
