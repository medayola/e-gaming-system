package com.cwg.egaming.service.custom;

import com.cwg.egaming.domain.dto.WorkflowTypeDto;
import com.cwg.egaming.service.config.CurrentAppUserDto;

import java.util.List;
import java.util.Optional;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 7/5/17
 */
public interface WorkflowOperationService {

    Optional<List<WorkflowTypeDto>> getAllWorkFlowType();

    Optional<List<WorkflowTypeDto>> getAllWorkFlowTypeById(String Id);

    Optional<WorkflowTypeDto> createWorkFlowType(Optional<WorkflowTypeDto> workflowTypeDto,
                                                 CurrentAppUserDto currentAppUserDto) throws Exception;

    Optional<WorkflowTypeDto> editWorkFlowType(Optional<WorkflowTypeDto> workflowTypeDto,
                                                 CurrentAppUserDto currentAppUserDto) throws Exception;



}
