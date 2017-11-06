package com.app.base.notification.server.exception;

/**
 * @author .: Clement Nosariemen Ojo
 * @email ..: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @created : Oct 25, 2015 6:56 PM
 */
public class InvalidNotificationJobException extends Exception {

    public InvalidNotificationJobException() {
        super();
    }

    public InvalidNotificationJobException(String message) {
        super(message);
    }

    public InvalidNotificationJobException(String message, Throwable cause) {
        super(message, cause);
    }

    public InvalidNotificationJobException(Throwable cause) {
        super(cause);
    }

    protected InvalidNotificationJobException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
