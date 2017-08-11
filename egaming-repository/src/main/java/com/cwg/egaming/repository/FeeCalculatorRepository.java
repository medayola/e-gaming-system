package com.cwg.egaming.repository;


import com.cwg.egaming.domain.FeeCalculator;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


/**
 *	FeeCalculatorRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface FeeCalculatorRepository extends JpaRepository<FeeCalculator, String> {

    Optional<List<FeeCalculator>> findByFeeCalculatorRule_Id(String ruleId);
} 