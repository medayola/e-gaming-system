package com.cwg.egaming.service.custom.workflow.engine;

import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.dto.model.TaskResult;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 10/16/17
 */
public interface WorkflowActivity {

    TaskResult executeTask(Context context, CurrentAppUserDto currentAppUser) throws Exception;
}
