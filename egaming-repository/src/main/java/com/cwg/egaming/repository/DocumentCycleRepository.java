package com.cwg.egaming.repository;


import com.cwg.egaming.domain.DocumentCycle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


/**
 *	DocumentCycleRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface DocumentCycleRepository extends JpaRepository<DocumentCycle, String> {
    @Query("select d from DocumentCycle d " +
            "where d.duration like concat('%',?1,'%')")
    List<DocumentCycle> searchForEntityList(final String queryValue);
}