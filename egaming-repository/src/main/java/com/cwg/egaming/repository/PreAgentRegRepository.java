package com.cwg.egaming.repository;


import com.cwg.egaming.domain.AgentRegStatus;
import com.cwg.egaming.domain.PreAgentReg;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;


/**
 *	PreAgentRegRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface PreAgentRegRepository extends JpaRepository<PreAgentReg, String> {

    @Query("select a from PreAgentReg a " +
            "where (a.profileName like concat('%',?1,'%') or  a.rcNo like concat('%',?1,'%')) and " +
            "a.agentRegStatus.statusCode = ?2 ")
    Optional<List<PreAgentReg>> searchForEntityList(final String queryValue, final int statusCode);

    @Query("select p from PreAgentReg p " +
            "where p.profileName like concat('%',?1,'%') or p.rcNo like concat('%',?1,'%') ")
    Optional<List<PreAgentReg>> searchForEntityList(final String queryValue);

    @Query("select p from PreAgentReg p " +
            "where p.email = ?1 or p.phoneNumber = ?1")
    Optional<PreAgentReg> findPreAgentRegByEmailOrPhoneNumber(final String queryValue);

    Optional<List<PreAgentReg>>  findPreAgentRegByAgentRegStatus(AgentRegStatus agentRegStatus);

    Optional<PreAgentReg>  findPreAgentRegByEmail(String searchEntry);

    Optional<List<PreAgentReg>>  findPreAgentRegByCompanyTypeId(String companyType);




} 