package com.cwg.egaming.service.custom.workflow;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 10/17/17
 */
/*
@Service
public class ReviewActivity implements WorkflowActivity {

    private static final Logger LOGGER = LoggerFactory.getLogger(ReviewActivity.class);

    @Override
    public void doAction(Context context) throws Exception {
        boolean isReviewed = context.getApplicationFormDto()
                .getApplicationStatusId().equals(AppConstant.ActivityType.REVIEW);

        LOGGER.info("isReviewed {}", isReviewed);
        if(isReviewed) {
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
