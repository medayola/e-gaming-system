package com.cwg.egaming.service.custom;

import com.cwg.egaming.domain.dto.ApplicationFormDto;
import com.cwg.egaming.domain.dto.WorkflowDto;
import com.cwg.egaming.domain.dto.WorkflowTypeDto;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.dto.model.TaskResult;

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

    Optional<List<WorkflowTypeDto>> getWorkFlowTypeByDocumentTypeId(String policyId);

    Optional<WorkflowTypeDto> createWorkFlowType(Optional<WorkflowTypeDto> workflowTypeDto,
                                                 CurrentAppUserDto currentAppUserDto) throws Exception;

    Optional<WorkflowTypeDto> editWorkFlowType(Optional<WorkflowTypeDto> workflowTypeDto,
                                                 CurrentAppUserDto currentAppUserDto) throws Exception;



    Optional<WorkflowDto> getWorkFlowByDocumentTypeId(String policyId);

    Optional<WorkflowDto> createWorkFlow(Optional<WorkflowDto> workflowDto,
                                             Optional<List<WorkflowTypeDto>> workflowTypeDtos,
                                             CurrentAppUserDto currentAppUserDto) throws Exception;

    Optional<WorkflowDto> modifyWorkFlow(Optional<WorkflowDto> workflowDto,
                                             Optional<List<WorkflowTypeDto>> workflowTypeDtos,
                                             CurrentAppUserDto currentAppUserDto) throws Exception;


    Optional<TaskResult> runWorkflow(Optional<ApplicationFormDto> applicationFormDto,
                                     CurrentAppUserDto currentAppUserDto) throws Exception;


}
