package com.cwg.egaming.service.custom;

import com.cwg.egaming.service.dto.service.GenericMailDto;
import com.cwg.egaming.service.dto.service.GenericSmsDto;

import java.util.ArrayList;
import java.util.Map;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 6/19/17
 */
public interface NotificationService {

    void sendNotification(String notificationType, String userId, Map<String, String> optionalData) ;

    void sendMail(GenericMailDto genericMailDto) throws InterruptedException;
    void sendMail(ArrayList<GenericMailDto> genericMailDto) throws InterruptedException;

    void sendSms(GenericSmsDto genericSmsDto) throws InterruptedException;
}
