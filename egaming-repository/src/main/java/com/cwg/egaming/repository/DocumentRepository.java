package com.cwg.egaming.repository;


import com.cwg.egaming.domain.Document;
import com.cwg.egaming.domain.PolicyType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.ZonedDateTime;
import java.util.List;


/**
 *	DocumentRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface DocumentRepository extends JpaRepository<Document, String> {

    List<Document> findByDocumentHolder_Id(String holderId);

    List<Document> findByCreatedBy(String holderId);

    List<Document> findByPolicyType(PolicyType policyType);

    Document findByApplicationForm_Id(String appFormId);

    Document findByDocumentNumber(String number);


    @Query("SELECT count(c.policyType), c.policyType.name, c.policyType.logo from Document c " +
            "group by c.policyType.name, c.policyType.logo")
    List<Object[]> getPolicyTypeCount();

    List<Document> findDocumentByExpiryDateIsBefore(ZonedDateTime today);

} 