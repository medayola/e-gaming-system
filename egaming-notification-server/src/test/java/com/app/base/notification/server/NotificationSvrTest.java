package com.app.base.notification.server;

import com.app.base.notification.server.dto.GenericMailDto;
import com.app.base.notification.server.dto.GenericSmsDto;
import com.cwg.egaming.domain.util.AppConstant;
import org.apache.camel.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static com.cwg.egaming.service.config.util.MessagingConstant.GENERIC_EMAIL_DIRECT_ENDPOINT;
import static com.cwg.egaming.service.config.util.MessagingConstant.GENERIC_SMS_DIRECT_ENDPOINT;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.comcip
 * @Created: 6/16/17
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = NotificationAppServer.class)
public class NotificationSvrTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationSvrTest.class);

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
                map.put("userName", "kabiru.musa");
                map.put("firstName", "Kabiru Musa "+ZonedDateTime.now());
//                map.put("policyHolder", "The Policy Holder Name");
                map.put("mainAppUrl", "http://localhost:8557");
                map.put("token", "The Policy Holder Name");
                map.put("schemeName", "The Policy Holder Name");
                map.put("regStatus", "The Policy Holder Name");
                map.put("reason", "The Policy Holder Name");
                map.put("evaluationOffice", "Kabiru");


                GenericMailDto genericMailDto = GenericMailDto.builder()
						.notificationTemplateType(AppConstant.NotificationTemplateType.ACCOUNT_ACTIVATION)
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
    public void testSendMailForEmailConfirmationTest() {

        Exchange exchange = sendGenericMailAlertProducerTemplate.send(new Processor() {
            public void process(Exchange exchange) throws Exception {
                exchange.setPattern(ExchangePattern.InOnly);
                Message inMessage = exchange.getIn();

                final Map<String, String> map = new HashMap<>();
                map.put("firstName", "Kabiru Musa "+ZonedDateTime.now());
//                map.put("policyHolder", "The Policy Holder Name");
                map.put("mainAppUrl", "http://localhost:8557");
                map.put("token", "1 2 4 3 5 0");


                GenericMailDto genericMailDto = GenericMailDto.builder()
						.notificationTemplateType(AppConstant.NotificationTemplateType.EMAIL_CONFIRMATION_CODE)
                        .emailBody("this is the email body")
                        .emailRecipients(Arrays.asList("josiah.adetayo@cwg-plc.com", "j.adetayo@bcs.org.uk", "francis.okechukwu@cwg-plc.com", "sherif.olaboye@cwg-plc.com"))
                        .emailSubject("Email Confirmation")
                        .extraObject(map)
                        .build();
                inMessage.setBody(genericMailDto);
            }
        });
    }

    @Test
    public void testSendMailForTenderDocumentWithAttachmentTest() {

        Exchange exchange = sendGenericMailAlertProducerTemplate.send(new Processor() {
            public void process(Exchange exchange) throws Exception {
                exchange.setPattern(ExchangePattern.InOnly);
                Message inMessage = exchange.getIn();

                final Map<String, String> map = new HashMap<>();
                map.put("firstName", "Kabiru Musa ");
                map.put("documentName", "Enugu State Lotto");
//                map.put("mainAppUrl", "http://localhost:8557");
                map.put("attachedFile", "Sample_Tender.pdf");
                map.put("attachedFileName", "KabiruMusa_Tender.pdf");


                GenericMailDto genericMailDto = GenericMailDto.builder()
						.notificationTemplateType(AppConstant.NotificationTemplateType.TENDER_DOCUMENT)
                        .emailBody("this is the email body")
                        .emailRecipients(Arrays.asList("josiah.adetayo@cwg-plc.com"))
                        .emailSubject("RFP - Enugu State Lotto")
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
                        .message("Hsappy Birthday Mummy  I love You from Olamide"+ ZonedDateTime.now())
                        .messageRecipientNo(Arrays.asList("08075511649","08039470497"))
                        .build();
                //, "08023408235","07062373435", "08097208339"
                inMessage.setBody(genericSmsDto);
             LOGGER.info("i delivered the message {} " ,exchange);
            }
        });
    }
}
