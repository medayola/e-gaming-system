package com.app.base.notification.server.exception;

/**
 * @author .: Clement Nosariemen Ojo
 * @email ..: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @created : Oct 25, 2015 6:56 PM
 */
public class PasswordResetEmailUndeliveredException extends Exception {

    public PasswordResetEmailUndeliveredException() {
        super();
    }

    public PasswordResetEmailUndeliveredException(String message) {
        super(message);
    }

    public PasswordResetEmailUndeliveredException(String message, Throwable cause) {
        super(message, cause);
    }

    public PasswordResetEmailUndeliveredException(Throwable cause) {
        super(cause);
    }

    protected PasswordResetEmailUndeliveredException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
