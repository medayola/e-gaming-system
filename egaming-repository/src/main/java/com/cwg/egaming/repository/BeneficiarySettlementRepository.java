package com.cwg.egaming.repository;


import com.cwg.egaming.domain.BeneficiarySettlement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.ZonedDateTime;
import java.util.Date;
import java.util.List;


/**
 *	BeneficiarySettlementRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface BeneficiarySettlementRepository extends JpaRepository<BeneficiarySettlement, String> {

    @Query("select bs.beneficiary.name, sum(bs.settlementAmount) from BeneficiarySettlement bs " +
            "group by bs.beneficiary.name")
    List<Object[]> getTotalRevenueGroupByBeneficiaryName();

    @Query("select bs.beneficiary.name, sum(bs.settlementAmount), MONTH(bs.settlementDate) " +
            "from BeneficiarySettlement bs " +
            "where DATE(bs.settlementDate) between ?1 and ?2 " +
            "group by bs.beneficiary.name, MONTH(bs.settlementDate) ")
    List<Object[]> getRevenueByMonth(Date startDate, Date endDate);

    @Query("select bs.beneficiary.name, sum(bs.settlementAmount), bs.settlementDate, count(bs.settlementDate) " +
            "from BeneficiarySettlement bs " +
            "where DATE(bs.settlementDate) between ?1 and ?2 " +
            "group by bs.beneficiary.name, bs.settlementDate " +
            "order by bs.settlementDate")
    List<Object[]> getRevenueByWeek(Date startDate, Date endDate);


} 