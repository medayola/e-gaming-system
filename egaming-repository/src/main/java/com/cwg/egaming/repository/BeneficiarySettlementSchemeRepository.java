package com.cwg.egaming.repository;


import com.cwg.egaming.domain.BeneficiarySettlementScheme;
import com.cwg.egaming.domain.BeneficiarySettlementSchemeStatus;
import com.cwg.egaming.domain.BeneficiaryType;
import com.cwg.egaming.domain.SettlementScheme;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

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

    Optional<List<BeneficiarySettlementScheme>> findBySettlementScheme(SettlementScheme settlementServiceId);

    Optional<List<BeneficiarySettlementScheme>> findByBeneficiaryType(BeneficiaryType beneficiaryType);

    Optional<List<BeneficiarySettlementScheme>> findByBeneficiarySettlementSchemeStatus(
            BeneficiarySettlementSchemeStatus status);

    @Query("select a from BeneficiarySettlementScheme a " +
            "where a.settlementScheme.id = ?1 and " +
            "a.beneficiarySettlementSchemeStatus.id = ?2")
    Optional<List<BeneficiarySettlementScheme>> findBySettlementServiceAndBeneficiaryStatus(
            String settlementServiceId, String statusId );
} 