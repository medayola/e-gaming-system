package com.cwg.egaming.repository;


import com.cwg.egaming.domain.FeeCalculatorStrategy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;


/**
 *	FeeCalculatorStrategyRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface FeeCalculatorStrategyRepository extends JpaRepository<FeeCalculatorStrategy, String> {

    @Query("select a from FeeCalculatorRule a " +
            "where a.ruleName LIKE concat('%',?1,'%') ")
    Optional<List<FeeCalculatorStrategy>> searchForEntityList(String searchValue);
} 