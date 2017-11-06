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
public class ServiceWarning {

    /**
     * "userMessage": "Sorry, the requested resource does not exist",
     * 05
     * "developerMessage": "No car found in the database",
     * 06
     * "code": 34,
     * 07
     * "more info": "http://dev.mwaysolutions.com/blog/api/v1/errors/12345"
     */
    private String userMessage = "";
    private String internalMessage = "";
    private String code = "";
    private String moreInfo = "";

    public ServiceWarning() {
    }

    public ServiceWarning(String code, String internalMessage) {
        if (AppUtil.INSTANCE.stringIsNullOrEmpty(code)) code = "2000";
        this.code = code;
        this.internalMessage = internalMessage;
    }

}