package com.cwg.egaming.service.custom.workflow.factory;

import com.cwg.egaming.service.custom.impl.payment.InterswitchPaymentProcessorStrategy;
import com.cwg.egaming.service.custom.impl.payment.PaydirectPaymentProcessorStrategy;
import com.cwg.egaming.service.custom.impl.payment.QuickTellerPaymentProcessorStrategy;
import com.cwg.egaming.service.custom.impl.payment.RemitaPaymentProcessorStrategy;
import com.cwg.egaming.service.custom.payment.PaymentProcessorStrategy;
import com.cwg.egaming.service.custom.workflow.IssuanceActivity;
import com.cwg.egaming.service.custom.workflow.PaymentActivity;
import com.cwg.egaming.service.custom.workflow.engine.WorkflowActivity;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 2/3/18
 */
@Service
public class WorkflowActivityFactory {


    private BeanFactory bf;

    @Autowired
    public WorkflowActivityFactory(BeanFactory bf) {
        this.bf = bf;
    }

    public WorkflowActivity getWorkflowActivity(final String type) {
        switch(type.toLowerCase()) {
            case "payment": return bf.getBean(PaymentActivity.class);
//            case "review": return bf.getBean("ReviewActivity", ReviewActivity.class);
//            case "approval": return bf.getBean("ApproveActivity", ApproveActivity.class);
            case "issuance": return bf.getBean(IssuanceActivity.class);
        }
        return null; //"PaymentActivity",
    }
}
