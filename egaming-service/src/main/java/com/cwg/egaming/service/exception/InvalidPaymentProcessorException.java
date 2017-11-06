package com.cwg.egaming.service.exception;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 7/12/17
 */

public class InvalidPaymentProcessorException extends Exception {

    public InvalidPaymentProcessorException(String message) {
        super(message);
    }
}
