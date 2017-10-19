package com.cwg.egaming.repository;


import com.cwg.egaming.domain.SettlementSchemeRevenueType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;


/**
 *	SettlementSchemeRevenueTypeRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface SettlementSchemeRevenueTypeRepository extends JpaRepository<SettlementSchemeRevenueType, String> {

    @Query("select a from SettlementSchemeRevenueType a " +
            "where a.revenueId like concat('%',?1,'%') or " +
            "a.revenueSourceName like concat('%',?1,'%') ")
    List<SettlementSchemeRevenueType> searchForEntityList(final String queryValue);

    Optional<SettlementSchemeRevenueType> findByRevenueId(String revenueSourceId);
} 