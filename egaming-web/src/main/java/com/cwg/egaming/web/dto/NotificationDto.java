package com.cwg.egaming.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 6/3/17
 */
@Data
@Builder
@AllArgsConstructor
public class NotificationDto implements Serializable {

    private static long serialVersion = 9280789289792l;

    private int totalNotification;
    private int pendingTask;
    private int pendingMessages;

    public NotificationDto() {
    }

    @Override
    public String toString() {
        return "NotificationDto{" +
                "totalNotification=" + totalNotification +
                ", pendingTask=" + pendingTask +
                ", pendingMessages=" + pendingMessages +
                '}';
    }
}
