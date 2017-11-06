package com.cwg.egaming.service.custom.workflow.engine;

import com.cwg.egaming.domain.dto.ApplicationFormDto;
import com.cwg.egaming.domain.dto.WorkflowTypeDto;
import com.cwg.egaming.service.custom.WorkflowOperationService;
import com.cwg.egaming.service.gen.WorkflowActionsService;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 10/16/17
 */
@Service
public class ApplicationFormContext implements Context {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApplicationFormContext.class);

    @Autowired private WorkflowActionsService workflowActionsService;
    @Autowired private WorkflowOperationService workflowOperationService;

    @Getter@Setter private ApplicationFormDto applicationFormDto;
    private int applicationStateValue, counter;

    public WorkflowTypeDto getNewState(String currentState) {
        if(!Optional.ofNullable(applicationFormDto).isPresent()) return null;

        Optional<List<WorkflowTypeDto>> workflowTypeDto
                = workflowOperationService.getWorkFlowTypeByDocumentTypeId(applicationFormDto.getPolicyTypeId());
        applicationStateValue = counter = 0;

        if(!workflowTypeDto.isPresent() && workflowTypeDto.get().isEmpty()) return null;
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
