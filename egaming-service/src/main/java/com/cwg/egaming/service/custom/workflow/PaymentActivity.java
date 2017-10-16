package com.cwg.egaming.service.custom.workflow;

import com.cwg.egaming.domain.ApplicationForm;
import com.cwg.egaming.domain.WorkflowType;
import com.cwg.egaming.domain.dto.ApplicationFormDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.gen.ApplicationFormService;
import com.cwg.egaming.service.gen.WorkflowTypeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.util.Optional;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 10/15/17
 */
@Service
public class PaymentActivity implements Serializable {

    private static final Logger LOGGER = LoggerFactory.getLogger(PaymentActivity.class);

    @Autowired private ApplicationFormService applicationFormService;
    @Autowired private WorkflowTypeService workflowTypeService;

    public void sendPaymentAdvice() {

    }

    public boolean makePayment(ApplicationFormDto applicationFormDto, CurrentAppUserDto currentAppUserDto) {
        LOGGER.info("*** STARTED PAYMENT ACTIVITY ***");
        if(!Optional.ofNullable(applicationFormDto).isPresent()) return false;

        try {
            ApplicationForm applicationForm = applicationFormService.dto2Entity(applicationFormDto);
            WorkflowType workflowType = workflowTypeService.findByID(AppConstant.ActivityType.PAYMENT);

            // Update the Application Form's State
            applicationForm.setApplicationStateId(workflowType.getId());
            applicationForm.setApplicationStateDescription(workflowType.getLabel());

            applicationForm = applicationFormService.saveUpdate(applicationForm, currentAppUserDto);
            return Optional.ofNullable(applicationForm).isPresent();
        }catch (Exception ex) {
            LOGGER.error("Error Processing: {}", ex.getLocalizedMessage());
        }
        return false;
    }
}
