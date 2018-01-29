package com.cwg.egaming.service.exception;

import lombok.Data;

import java.util.List;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 10/9/17
 */

@Data
public class DataUploadException extends Exception {

    private List<String> errorMessages;

    public DataUploadException(String message) {
        super(message);
    }

    public DataUploadException(String message, List<String> errorMessages) {
        super(message);
        this.errorMessages = errorMessages;
    }
}
