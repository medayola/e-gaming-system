package com.cwg.egaming.service.custom.workflow;

import com.cwg.egaming.domain.dto.WorkflowTypeDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.custom.PaymentOperationService;
import com.cwg.egaming.service.custom.workflow.engine.ApplicationFormContext;
import com.cwg.egaming.service.custom.workflow.engine.Context;
import com.cwg.egaming.service.custom.workflow.engine.WorkflowActivity;
import com.cwg.egaming.service.dto.model.TaskResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 10/15/17
 */
@Slf4j
@Service("PaymentActivity")
public class PaymentActivity implements WorkflowActivity {

    private PaymentOperationService paymentOperationService;

    @Autowired
    public PaymentActivity(PaymentOperationService paymentOperationService) {
        this.paymentOperationService = paymentOperationService;
    }

    @Override
    public TaskResult executeTask(Context context, CurrentAppUserDto currentAppUser) throws Exception {

        TaskResult taskResult = TaskResult.builder().build();

        boolean isPaymentMade = paymentOperationService.checkPaymentExistenceByInvoiceId(
                context.getApplicationFormDto().getId(),
                AppConstant.PaymentStatus.PAID);

        if (isPaymentMade) throw new Exception("Double payment error");

        log.info("Payment Activity Workflow {}", context);
            WorkflowTypeDto workflowType
                    = ((ApplicationFormContext)context).getNewState(
                            context.getApplicationFormDto().getApplicationStateId());

            if(Optional.ofNullable(workflowType).isPresent()) {
                context.getApplicationFormDto().setApplicationStateId(workflowType.getId());
                context.getApplicationFormDto().setApplicationStateDescription(workflowType.getLabel());
                taskResult = new TaskResult(workflowType.getLabel(), true);
            }


        return taskResult;
    }
}
