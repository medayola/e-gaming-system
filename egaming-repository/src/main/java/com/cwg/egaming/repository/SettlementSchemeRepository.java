package com.cwg.egaming.repository;


import com.cwg.egaming.domain.SettlementScheme;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;


/**
 *	SettlementSchemeRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface SettlementSchemeRepository extends JpaRepository<SettlementScheme, String> {

    @Query("select a from SettlementScheme a " +
            "where a.name like concat('%',?1,'%') or " +
            "a.poolAccountName like concat('%',?1,'%') ")
    List<SettlementScheme> searchForEntityList(final String queryValue);

    Optional<SettlementScheme> findBySettlementSchemeRevenueType_Id(String schemeRevenueId);
} 