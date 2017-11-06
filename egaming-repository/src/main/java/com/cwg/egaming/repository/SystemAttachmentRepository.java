package com.cwg.egaming.repository;


import com.cwg.egaming.domain.SystemAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


/**
 *	SystemAttachmentRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface SystemAttachmentRepository extends JpaRepository<SystemAttachment, String> {

    @Query("select s from SystemAttachment s " +
            "where s.name like concat('%',?1,'%')")
    List<SystemAttachment> searchForEntityList(final String queryValue);

    SystemAttachment findByAgentType_Id(String agentTypeId);
} 