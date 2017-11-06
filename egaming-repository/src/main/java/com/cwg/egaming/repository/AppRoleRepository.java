package com.cwg.egaming.repository;


import com.cwg.egaming.domain.AppRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


/**
 *	AppRoleRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface AppRoleRepository extends JpaRepository<AppRole, String> {

    @Query("select a from AppRole a " +
            "where a.name like concat('%',?1,'%')")
    List<AppRole> searchForEntityList(final String queryValue);
} 