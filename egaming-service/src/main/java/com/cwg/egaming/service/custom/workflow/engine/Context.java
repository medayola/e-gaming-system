package com.cwg.egaming.service.custom.workflow.engine;

import com.cwg.egaming.domain.dto.ApplicationFormDto;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 10/16/17
 */
public interface Context {

    void setApplicationFormDto(ApplicationFormDto applicationFormDto);

    ApplicationFormDto getApplicationFormDto();
}
