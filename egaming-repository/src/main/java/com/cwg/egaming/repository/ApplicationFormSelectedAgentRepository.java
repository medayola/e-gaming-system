package com.cwg.egaming.repository;


import com.cwg.egaming.domain.ApplicationForm;
import com.cwg.egaming.domain.ApplicationFormSelectedAgent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


/**
 *	ApplicationFormSelectedAgentRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface ApplicationFormSelectedAgentRepository extends JpaRepository<ApplicationFormSelectedAgent, String> {

    Optional<ApplicationFormSelectedAgent> findByApplicationForm(ApplicationForm applicationForm);

} 