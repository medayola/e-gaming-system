package com.cwg.egaming.service.dto.service;

import com.cwg.egaming.domain.util.AppUtil;
import lombok.Data;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 22, 2016  22:10 PM
 * -------------------------------------------------------------
 */
@Data
public class ServiceError {

    /**
     * "userMessage": "Sorry, the requested resource does not exist",
     * 05
     * "developerMessage": "No car found in the database",
     * 06
     * "code": 34,
     * 07
     * "more info": "http://dev.mwaysolutions.com/blog/api/v1/errors/12345"
     * <p>
     * https://stormpath.com/blog/spring-mvc-rest-exception-handling-best-practices-part-1
     * https://stormpath.com/blog/spring-mvc-rest-exception-handling-best-practices-part-2
     * <p>
     * https://www.twilio.com/docs/api/errors/reference
     * <p>
     * The userMessage property is a nice human readable error message that can potentially be shown directly to an application end user (not a developer).
     * The developerMessage property conveys any and all technical information that a developer calling your REST API might find useful.
     * The errorCode property is an error code specific to your particular REST API. It is usually something that conveys information very specific to your problem domain.
     * The moreInfo property specifies a URL that anyone seeing the error message can click (or copy and paste) in a browser.
     */

    private String userMessage = ""; //
    private String developerMessage = "";//or internalMessage
    private String errorCode = "";
    private String moreInfo = "";

    public ServiceError() {
    }

    public ServiceError(String errorCode, String developerMessage) {
        if (AppUtil.INSTANCE.stringIsNullOrEmpty(errorCode)) errorCode = "1000";
        this.errorCode = errorCode;
        this.developerMessage = developerMessage;
        if (userMessage == "") userMessage = developerMessage;
    }

}