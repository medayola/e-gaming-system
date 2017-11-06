package com.cwg.egaming.repository;


import com.cwg.egaming.domain.AppGroup;
import com.cwg.egaming.domain.AppGroupRole;
import com.cwg.egaming.domain.AppRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;


/**
 *	AppGroupRoleRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface AppGroupRoleRepository extends JpaRepository<AppGroupRole, String> {

    @Query("select u.appRole from AppGroupRole u where u.appGroup.id = ?1")
    List<AppRole> findGroupAssignedRoles(String groupId);

    @Query("select u.appRole from AppGroupRole u where u.appGroup = ?1")
    Optional<List<AppRole>> findGroupAssignedRoles(AppGroup groupId);

    Optional<List<AppGroupRole>> findByAppGroup(AppGroup appGroup);
} 