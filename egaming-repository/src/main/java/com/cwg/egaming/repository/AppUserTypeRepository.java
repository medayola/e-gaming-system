package com.cwg.egaming.repository;


import com.cwg.egaming.domain.AppUserType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


/**
 *	AppUserTypeRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface AppUserTypeRepository extends JpaRepository<AppUserType, String> {

    @Query("select a from AppUserType a " +
            "where a.id = ?1 ")
    List<AppUserType> findByAppUserId(final String id);

    @Query("select a from AppUserType a " +
            "where a.name like concat('%',?1,'%')")
    List<AppUserType> searchForEntityList(final String queryValue);
} 