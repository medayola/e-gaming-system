package com.cwg.egaming.web.controller;

import com.cwg.egaming.web.dto.NotificationDto;
import com.cwg.egaming.web.util.BaseBackingBean;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.io.Serializable;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 6/3/17
 */
@Component
@Scope("view")
public class NotificationsMB extends BaseBackingBean implements Serializable {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(NotificationsMB.class);

    @Getter@Setter private NotificationDto notificationDto;

    public void initTasks() {
        LOGGER.info("*** Notifications for ***");
        notificationDto = NotificationDto.builder()
                .pendingTask(1)
                .pendingTask(1)
                .pendingMessages(1)
                .build();
    }

}
