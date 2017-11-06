package com.cwg.egaming.service.exception;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 7/14/17
 */

public class PaymentException extends Exception {
    public PaymentException(String message) {
        super(message);
    }
}
