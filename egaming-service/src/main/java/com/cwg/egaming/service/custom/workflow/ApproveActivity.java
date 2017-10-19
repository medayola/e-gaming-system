package com.cwg.egaming.service.custom.workflow;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 10/17/17
 */
/*
@Service
public class ApproveActivity implements WorkflowActivity {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApproveActivity.class);

    @Override
    public void doAction(Context context) throws Exception {
        boolean isApproved = context.getApplicationFormDto()
                .getApplicationStatusId().equals(AppConstant.ActivityType.APPROVE);

        LOGGER.info("isApproved {}", isApproved);
        if(isApproved) {
            WorkflowTypeDto workflowType
                    = ((ApplicationFormContext)context)
                    .getNewState(context.getApplicationFormDto().getApplicationStateId());

            if(Optional.ofNullable(workflowType).isPresent()) {
                context.getApplicationFormDto().setApplicationStateDescription(workflowType.getLabel());
                context.getApplicationFormDto().setApplicationStateId(workflowType.getId());
            }
        }
    }
}
*/
