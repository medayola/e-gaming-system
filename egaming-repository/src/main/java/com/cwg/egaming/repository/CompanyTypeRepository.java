 package com.cwg.egaming.repository;


import com.cwg.egaming.domain.CompanyType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


/**
 *	CompanyTypeRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface CompanyTypeRepository extends JpaRepository<CompanyType, String> {

    @Query("select c from CompanyType c " +
            "where c.name like concat('%',?1,'%')")
    List<CompanyType> searchForEntityList(final String queryValue);
    List<CompanyType> findByNameContaining(final String queryValue);

    List<CompanyType> findByAgentType_Id(String agentTypeId);

    List<CompanyType> findByCreatedByNotAndAgentType_IdNot(String createdBy, String agentTypeId);
    List<CompanyType> findByCreatedByNot(String createdBy);
    List<CompanyType> findByCreatedBy(String createdBy);

} 