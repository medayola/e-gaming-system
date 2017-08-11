package com.cwg.egaming.repository;


import com.cwg.egaming.domain.BeneficiarySettlementScheme;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


/**
 *	BeneficiarySettlementSchemeRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface BeneficiarySettlementSchemeRepository extends JpaRepository<BeneficiarySettlementScheme, String> {

    Optional<List<BeneficiarySettlementScheme>> findBySettlementScheme_Id(String schemeId);
} 