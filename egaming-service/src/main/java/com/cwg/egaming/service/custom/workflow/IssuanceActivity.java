package com.cwg.egaming.service.custom.workflow;

import com.cwg.egaming.domain.dto.DocumentDto;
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
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 10/17/17
 */
@Slf4j
@Service("IssuanceActivity")
public class IssuanceActivity implements WorkflowActivity {

    private DocumentOperationService documentOperationService;

    @Autowired
    public IssuanceActivity(DocumentOperationService documentOperationService) {
        this.documentOperationService = documentOperationService;
    }

    @Override
    public TaskResult executeTask(Context context, CurrentAppUserDto currentAppUser) throws Exception {

        boolean isDocumentIssued = context.getApplicationFormDto()
                .getApplicationStatusId().equals(AppConstant.ActivityType.ISSUANCE);

        log.info("has been Issued? {}", isDocumentIssued);
        if(isDocumentIssued) throw new Exception("This Application has a generated document (License/Permit/Certificate");

            WorkflowTypeDto workflowType
                    = ((ApplicationFormContext)context)
                    .getNewState(context.getApplicationFormDto().getApplicationStateId());

            if(Optional.ofNullable(workflowType).isPresent()) {
                context.getApplicationFormDto().setApplicationStateId(workflowType.getId());
                context.getApplicationFormDto().setApplicationStateDescription(workflowType.getLabel());

                Optional<DocumentDto> documentDto
                        = documentOperationService.createDocument(
                                Optional.of(context.getApplicationFormDto()), currentAppUser);

                log.info("Document for the Application with reference code {}, {} Created",
                        context.getApplicationFormDto().getReferenceCode(),
                        documentDto.isPresent()?"was Successfully":"Could not be");
            }


        return TaskResult.builder().taskName(workflowType.getLabel()).build();
    }
}
