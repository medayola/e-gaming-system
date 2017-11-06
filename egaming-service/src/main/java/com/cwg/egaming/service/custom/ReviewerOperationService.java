package com.cwg.egaming.service.custom;

import com.cwg.egaming.domain.dto.ApplicationFormDto;
import com.cwg.egaming.domain.dto.PreAgentRegDto;
import com.cwg.egaming.service.config.CurrentAppUserDto;

import java.util.Optional;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 6/6/17
 */
public interface ReviewerOperationService {

    Optional<PreAgentRegDto> saveAgentRegistrationReview(PreAgentRegDto preAgentRegDto, int reviewCode
            , String reviewerComment, String filePath
            , CurrentAppUserDto currentAppUserDto) throws Exception;

    Optional<ApplicationFormDto> saveApplicationFormReview(ApplicationFormDto applicationFormDto, int reviewCode
            , String reviewerComment, String filePath, CurrentAppUserDto currentAppUserDto) throws Exception;

    Optional<PreAgentRegDto> autoCreateAgent(PreAgentRegDto preAgentRegDto, int reviewCode
            , String reviewerComment, String filePath, CurrentAppUserDto currentAppUserDto) throws Exception;


}
