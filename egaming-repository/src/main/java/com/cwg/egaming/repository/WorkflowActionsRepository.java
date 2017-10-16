package com.cwg.egaming.repository;


import com.cwg.egaming.domain.WorkflowActions;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


/**
 *	WorkflowActionsRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface WorkflowActionsRepository extends JpaRepository<WorkflowActions, String> {

    List<WorkflowActions> findByWorkflow_Id(String workflowId);

    List<WorkflowActions> findByWorkflow_PolicyType_IdOrderByStepValue(String policyId);


} 