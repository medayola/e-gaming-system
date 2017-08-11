package com.app.base.notification.server.exception;

/**
 * @author .: Clement Nosariemen Ojo
 * @email ..: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @created : Oct 25, 2015 6:56 PM
 */
public class UnsupportedNotificationType extends Exception {

    public UnsupportedNotificationType() {
        super();
    }

    public UnsupportedNotificationType(String message) {
        super(message);
    }

    public UnsupportedNotificationType(String message, Throwable cause) {
        super(message, cause);
    }

    public UnsupportedNotificationType(Throwable cause) {
        super(cause);
    }

    protected UnsupportedNotificationType(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
