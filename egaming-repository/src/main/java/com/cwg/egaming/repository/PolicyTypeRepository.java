package com.cwg.egaming.repository;


import com.cwg.egaming.domain.PolicyType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


/**
 *	PolicyTypeRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface PolicyTypeRepository extends JpaRepository<PolicyType, String> {
    @Query("select a from PolicyType a " +
            "where a.name like concat('%',?1,'%')")
    List<PolicyType> searchForEntityList(final String queryValue);

    List<PolicyType> findByPublicVisibility(boolean isVisible);

    List<PolicyType> findByDocumentCategory_IdAndPublicVisibility(String documentCategoryId, boolean isVisible);


} 