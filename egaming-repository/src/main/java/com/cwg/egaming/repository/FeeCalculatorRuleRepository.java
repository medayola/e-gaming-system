package com.cwg.egaming.repository;


import com.cwg.egaming.domain.FeeCalculatorRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;


/**
 *	FeeCalculatorRuleRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface FeeCalculatorRuleRepository extends JpaRepository<FeeCalculatorRule, String> {

    Optional<List<FeeCalculatorRule>> findByPolicyType_Id(String policyTypeId);

    @Query("select a from FeeCalculatorRule a " +
                  "where a.ruleName LIKE concat('%',?1,'%') ")
    Optional<List<FeeCalculatorRule>> searchForEntityList(String searchValue);
} 