package com.cwg.egaming.repository;


import com.cwg.egaming.domain.ApplicationForm;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


/**
 *	ApplicationFormRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface ApplicationFormRepository extends JpaRepository<ApplicationForm, String> {


    Optional<ApplicationForm> findByReferenceCode(String refCode);

    Optional<ApplicationForm> findByDocumentTypeName(String docName);
    List<ApplicationForm> findByReferenceCodeAndApplicationStatusId(String refCode, String statusId);

    List<ApplicationForm> findByApplicationStatusId(String statusId);

    List<ApplicationForm> findByApplicationStateId(String statusId);

    List<ApplicationForm> findByDocumentHolder_Id(String applicantId);
}