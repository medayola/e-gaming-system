package com.cwg.egaming.service.custom;

import com.cwg.egaming.service.dto.CustomAgentDto;
import com.cwg.egaming.service.dto.CustomApplicationDto;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Date: 4/1/18
 */
public interface ReportOperationService {

    Map<String, Integer> getStakeholderRegistrationCount();

    Map<String, Integer> getIssuedLicenseCount();

    Map<String, Integer> getApplicationsCount();

    Optional<List<CustomAgentDto>> getAllAgents();

    List<CustomAgentDto> getAllAgentsByCategory(List<CustomAgentDto> agentDtoList, String category);

    List<CustomAgentDto> getAllAgentsByCategory(List<CustomAgentDto> agentDtoList, String category, String agentName);

    Optional<List<CustomApplicationDto>> getAllApplicationWithPaymentStatus(String status);

    Optional<List<CustomApplicationDto>> getAllApplicationByAgent(String agentId);

}
