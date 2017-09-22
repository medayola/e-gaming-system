package com.cwg.egaming.repository;


import com.cwg.egaming.domain.ApplicationForm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


/**
 *	ApplicationFormRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface ApplicationFormRepository extends JpaRepository<ApplicationForm, String> {

    List<ApplicationForm> findByReferenceCodeAndApplicationStatusId(String refCode, String statusId);

    List<ApplicationForm> findByApplicationStatusId(String statusId);
}