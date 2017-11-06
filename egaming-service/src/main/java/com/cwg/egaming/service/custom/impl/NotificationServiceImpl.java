package com.cwg.egaming.service.custom.impl;

import com.cwg.egaming.service.custom.NotificationService;
import com.cwg.egaming.service.dto.service.GenericMailDto;
import com.cwg.egaming.service.dto.service.GenericSmsDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Map;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 6/19/17
 */
@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private static Logger LOGGER = LoggerFactory.getLogger(NotificationServiceImpl.class);

    @Value("${notification.server.url}")
    private String notificationServiceUrl;

    public static String OPTIONAL_DATA_KEY_TOKEN = "token";
    public static String OPTIONAL_DATA_KEY_BILL_TRANSACTION_ID = "transactionId";


    private RestTemplate restTemplate;

    public NotificationServiceImpl(RestTemplateBuilder restTemplateBuilder) {
        this.restTemplate = restTemplateBuilder.build();
    }

    @Override
    public void sendNotification(String notificationType, String userId, Map<String, String> optionalData) {

    }

    @Async
    @Override
    public void sendMail(GenericMailDto genericMailDto) throws InterruptedException {
        LOGGER.info("About Sending Mail {}", genericMailDto);

        String url = String.format(notificationServiceUrl + "/api/v1/route-manager/sendGenericMailAlert");

        sendMail(url, genericMailDto);

        return;
    }

    private void sendMail(String url, Object request) {
        try {
            LOGGER.debug("About Sending Mail to URL {}", url);
            String status = restTemplate.postForObject(url, request, String.class);
            LOGGER.debug("Status of sent message is {} ", status);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Async
    @Override
    public void sendMail(ArrayList<GenericMailDto> genericMailDto) throws InterruptedException {
        LOGGER.info("about sending message {}", genericMailDto);

        String url = String.format(notificationServiceUrl + "/api/v1/route-manager/sendMultiGenericMailAlert");

        sendMail(url, genericMailDto);

        return;
    }

    @Async
    @Override
    public void sendSms(GenericSmsDto genericSmsDto) throws InterruptedException {
        LOGGER.info("About Sending SMS {}", genericSmsDto);
        LOGGER.info("Notification Sevice Url {}", notificationServiceUrl);

        String url = String.format(notificationServiceUrl + "/api/v1/route-manager/sendGenericSmsDto");

        sendSms(url, genericSmsDto);

        return;
    }

    private void sendSms(String url, Object request) {
        try {
            LOGGER.debug("About Sending SMS to URL {}", url);
            String status = restTemplate.postForObject(url, request, String.class);
            LOGGER.debug("Status of sending sms message is {} ", status);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
