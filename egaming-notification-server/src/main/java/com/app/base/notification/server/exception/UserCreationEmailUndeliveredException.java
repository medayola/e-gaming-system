package com.app.base.notification.server.exception;

/**
 * @author .: Clement Nosariemen Ojo
 * @email ..: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @created : Oct 25, 2015 6:56 PM
 */
public class UserCreationEmailUndeliveredException extends Exception {

    public UserCreationEmailUndeliveredException() {
        super();
    }

    public UserCreationEmailUndeliveredException(String message) {
        super(message);
    }

    public UserCreationEmailUndeliveredException(String message, Throwable cause) {
        super(message, cause);
    }

    public UserCreationEmailUndeliveredException(Throwable cause) {
        super(cause);
    }

    protected UserCreationEmailUndeliveredException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
