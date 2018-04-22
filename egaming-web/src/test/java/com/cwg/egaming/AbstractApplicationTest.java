package com.cwg.egaming;

import com.cwg.egaming.service.custom.*;
import com.cwg.egaming.service.custom.impl.payment.PaydirectPaymentProcessorStrategy;
import com.cwg.egaming.service.custom.workflow.engine.Context;
import com.cwg.egaming.service.custom.workflow.engine.WorkflowActivity;
import com.cwg.egaming.service.gen.AgentRegStatusService;
import com.cwg.egaming.service.gen.ApplicationFormService;
import com.cwg.egaming.service.gen.PaymentInvoiceService;
import com.cwg.egaming.service.gen.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 10/19/17
 */

public abstract class AbstractApplicationTest {

    @Autowired AgentRegStatusService agentRegStatusService;
    @Autowired ApplicationFormService applicationFormService;
//    @Autowired Context context;
//    @Autowired  WorkflowActivity workflowActivity;
    @Autowired PaymentService paymentService;
    @Autowired PaymentInvoiceService paymentInvoiceService;
    @Autowired SettlementAndSplittingOperationService splittingOperationService;
    @Autowired NotificationService notificationService;
    @Autowired PaydirectPaymentProcessorStrategy paydirectPaymentProcessorStrategy;
    @Autowired UtilOperationService utilOperationService;
    @Autowired AgentOperationService agentOperationService;
    @Autowired TemplateOperationService templateOperationService;
    @Autowired DocumentOperationService documentOperationService;
    @Autowired WorkflowOperationService workflowOperationService;
    @Autowired PaymentOperationService paymentOperationService;
    @Autowired DashboardService dashboardService;

}
