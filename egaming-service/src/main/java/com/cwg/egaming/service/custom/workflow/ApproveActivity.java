package com.cwg.egaming.service.custom.workflow;

import com.cwg.egaming.domain.dto.ApplicationFormDto;
import com.cwg.egaming.domain.dto.WorkflowTypeDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.custom.DocumentOperationService;
import com.cwg.egaming.service.custom.workflow.engine.ApplicationFormContext;
import com.cwg.egaming.service.custom.workflow.engine.Context;
import com.cwg.egaming.service.custom.workflow.engine.WorkflowActivity;
import com.cwg.egaming.service.dto.model.TaskResult;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 10/17/17
 */
@Slf4j
@Service("ApproveActivity")
public class ApproveActivity implements WorkflowActivity {

    private DocumentOperationService documentOperationService;

    @Autowired
    public ApproveActivity(DocumentOperationService documentOperationService) {
        this.documentOperationService = documentOperationService;
    }

    @Override
    public TaskResult executeTask(Context context, CurrentAppUserDto currentAppUser) throws Exception {

        boolean isApproved = context.getApplicationFormDto()
                .getApplicationStatusId().equals(AppConstant.ActivityType.APPROVE);

        log.info("was the Document Approved? {}", isApproved);
        checkAndSendDocument(context.getApplicationFormDto());

            WorkflowTypeDto workflowType
                    = ((ApplicationFormContext)context)
                    .getNewState(context.getApplicationFormDto().getApplicationStateId());

            if(Optional.ofNullable(workflowType).isPresent()) {
                context.getApplicationFormDto().setApplicationStateDescription(workflowType.getLabel());
                context.getApplicationFormDto().setApplicationStateId(workflowType.getId());
            }

        return TaskResult.builder().taskName(workflowType.getLabel()).build();
    }

    @Async
    protected void checkAndSendDocument(ApplicationFormDto applicationFormDto) {

        log.info("Validating and Document as Background Service...");
        documentOperationService.sendDocumentAsAttachment(Optional.of(applicationFormDto));
        log.info("Finished Validating and Document as Background Service...");


    }


}
