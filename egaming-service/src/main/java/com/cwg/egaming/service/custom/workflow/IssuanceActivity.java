package com.cwg.egaming.service.custom.workflow;

import com.cwg.egaming.domain.dto.WorkflowTypeDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.custom.workflow.engine.ApplicationFormContext;
import com.cwg.egaming.service.custom.workflow.engine.Context;
import com.cwg.egaming.service.custom.workflow.engine.WorkflowActivity;
import com.cwg.egaming.service.dto.model.TaskResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 10/17/17
 */
@Service("IssuanceActivity")
public class IssuanceActivity implements WorkflowActivity {

    private static final Logger LOGGER = LoggerFactory.getLogger(IssuanceActivity.class);

    @Override
    public TaskResult executeTask(Context context) throws Exception {

        boolean isDocumentIssued = context.getApplicationFormDto()
                .getApplicationStatusId().equals(AppConstant.ActivityType.ISSUANCE);

        LOGGER.info("isApproved {}", isDocumentIssued);
        if(isDocumentIssued) throw new Exception("This Application has a generated document (License/Permit/Certificate");

            WorkflowTypeDto workflowType
                    = ((ApplicationFormContext)context)
                    .getNewState(context.getApplicationFormDto().getApplicationStateId());

            if(Optional.ofNullable(workflowType).isPresent()) {
                context.getApplicationFormDto().setApplicationStateId(workflowType.getId());
                context.getApplicationFormDto().setApplicationStateDescription(workflowType.getLabel());
            }


        return TaskResult.builder().taskName(workflowType.getLabel()).build();
    }
}
