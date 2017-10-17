package com.cwg.egaming;

import com.cwg.egaming.domain.ApplicationForm;
import com.cwg.egaming.domain.WorkflowType;
import com.cwg.egaming.domain.dto.ApplicationFormDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.custom.workflow.engine.Context;
import com.cwg.egaming.service.custom.workflow.engine.WorkflowActivity;
import com.cwg.egaming.service.gen.AgentRegStatusService;
import com.cwg.egaming.service.gen.ApplicationFormService;
import com.cwg.egaming.web.WebAppServer;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.util.Assert;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 6/5/17
 */

@RunWith(SpringRunner.class)
@SpringBootTest(classes = WebAppServer.class)
public class ApplicationTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApplicationTest.class);

    @Autowired AgentRegStatusService agentRegStatusService;
    @Autowired ApplicationFormService applicationFormService;
    @Autowired Context context;
    @Autowired WorkflowActivity workflowActivity;


    @Test
    public void loadContext() {
        System.err.println("***This is a test ***");
    }

    @Test
    public void test_AgentRegUploadedDocs() {
        ApplicationForm applicationForm = applicationFormService.findByID("24127017C14D43D2B4940FF4DBF264A3");
        ApplicationFormDto applicationFormDto = applicationFormService.entity2DTO(applicationForm);
        context.setApplicationFormDto(applicationFormDto);

        // Perform the workflow Activity here
        try {
            LOGGER.info("**** Before Context {} ***",context.getApplicationFormDto());
            workflowActivity.doAction(context);
            LOGGER.info("**** After Context {} ***",context.getApplicationFormDto());

            ApplicationForm applicationForm1 = applicationFormService.dto2Entity(context.getApplicationFormDto());
            applicationForm1.setApplicationStateId(context.getApplicationFormDto().getApplicationStateId());
            applicationForm1.setApplicationStateDescription(context.getApplicationFormDto().getApplicationStateDescription());
            applicationForm1 = applicationFormService.saveUpdate(applicationForm1, null);
        } catch (Exception e) {
            e.printStackTrace();
        }
        Assert.notNull(context, "***State not Found  ***");
    }


}
