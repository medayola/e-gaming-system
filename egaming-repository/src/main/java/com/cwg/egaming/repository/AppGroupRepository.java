package com.cwg.egaming.repository;


import com.cwg.egaming.domain.AppGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;


/**
 *	AppGroupRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface AppGroupRepository extends JpaRepository<AppGroup, String> {

    @Query("select a from AppGroup a " +
            "where a.id = ?1")
    Optional<AppGroup> findByAppGroupId(final String id);

    @Query("select a from AppGroup a " +
            "where a.id != ?1")
    List<AppGroup> findByAppGroupIdWithNonSystemUser(final String id);

    @Query("select a from AppGroup a " +
            "where a.name like concat('%',?1,'%')")
    List<AppGroup> searchForEntityList(final String queryValue);

    @Query("select a from AppGroup a " +
            "where a.name = ?1")
    AppGroup findByName(final String name);
} 