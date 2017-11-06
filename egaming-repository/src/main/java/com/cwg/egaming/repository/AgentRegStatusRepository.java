package com.cwg.egaming.repository;


import com.cwg.egaming.domain.AgentRegStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;


/**
 *	AgentRegStatusRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface AgentRegStatusRepository extends JpaRepository<AgentRegStatus, String> {

    Optional<AgentRegStatus> findAgentRegStatusByStatusCodeEquals(final int code);

    @Query("select a from AgentRegStatus a where a.statusCode=:statusCode")
    List<AgentRegStatus>  findAgentRegStatusByStatusCode(@Param("statusCode") int statusCode);
} 