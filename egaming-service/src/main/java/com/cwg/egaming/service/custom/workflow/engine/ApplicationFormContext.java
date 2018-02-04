package com.cwg.egaming.service.custom.workflow.engine;

import com.cwg.egaming.domain.dto.ApplicationFormDto;
import com.cwg.egaming.domain.dto.WorkflowTypeDto;
import com.cwg.egaming.service.custom.WorkflowOperationService;
import com.cwg.egaming.service.gen.WorkflowActionsService;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 10/16/17
 */
@Slf4j
@Service
public class ApplicationFormContext implements Context {

    private WorkflowActionsService workflowActionsService;
    private WorkflowOperationService workflowOperationService;

    @Autowired
    public ApplicationFormContext(WorkflowActionsService workflowActionsService,
                                  WorkflowOperationService workflowOperationService) {
        this.workflowActionsService = workflowActionsService;
        this.workflowOperationService = workflowOperationService;
    }

    @Getter@Setter private ApplicationFormDto applicationFormDto;
    private int applicationStateValue, counter;

    /**
     *  getNewState: Get the new states for the application and returns the appropriate WorkFlowType
     * @param currentState
     * @return
     */
    public WorkflowTypeDto getNewState(String currentState) {
        if(!Optional.ofNullable(applicationFormDto).isPresent()) return null;

        Optional<List<WorkflowTypeDto>> workflowTypeDto
                = workflowOperationService
                .getWorkFlowTypeByDocumentTypeId(
                        applicationFormDto.getPolicyTypeId());

        applicationStateValue = counter = 0;

        //Check if workflow was defined for the given process/document type
        if(!workflowTypeDto.isPresent() || workflowTypeDto.get().isEmpty()) return null;
        workflowTypeDto.get().forEach(wft -> {
            counter++;
            if(wft.getId().equals(currentState)) applicationStateValue = counter;
        });

        if(applicationStateValue == 0) return workflowTypeDto.get().get(0);

        // Return same workflow id if it's the last in activity list
        if(applicationStateValue >= (workflowTypeDto.get().size() - 1))
            return workflowTypeDto.get().get(workflowTypeDto.get().size() - 1);

        WorkflowTypeDto workflowType = workflowTypeDto.get().get(applicationStateValue);

        // Next Workflow
        return workflowType;
    }

}
