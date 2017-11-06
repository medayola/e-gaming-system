package com.cwg.egaming.service.exception;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 7/13/17
 */

public class InvalidCartContentException extends Exception {
    public InvalidCartContentException(String message) {
        super(message);
    }
}
