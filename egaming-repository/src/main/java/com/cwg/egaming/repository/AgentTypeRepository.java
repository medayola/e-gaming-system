package com.cwg.egaming.repository;


import com.cwg.egaming.domain.AgentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


/**
 *	AgentTypeRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface AgentTypeRepository extends JpaRepository<AgentType, String> {

    @Query("select c from AgentType c " +
            "where c.name like concat('%',?1,'%') and c.status != 'D'")
    List<AgentType> searchForEntityList(final String queryValue);

    @Query("select c from AgentType c " +
            "where c.id <> ?1")
    List<AgentType> findByAgentTypeWithoutId(final String id);


} 