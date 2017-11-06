package com.cwg.egaming.repository;


import com.cwg.egaming.domain.Workflow;
import org.springframework.data.jpa.repository.JpaRepository;


/**
 *	WorkflowRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface WorkflowRepository extends JpaRepository<Workflow, String> {

    Workflow findByPolicyType_Id(String policyId);
} 