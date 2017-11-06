package com.cwg.egaming.repository;


import com.cwg.egaming.domain.AppRole;
import com.cwg.egaming.domain.AppUser;
import com.cwg.egaming.domain.AppUserPermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;


/**
 *	AppUserPermissionRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface AppUserPermissionRepository extends JpaRepository<AppUserPermission, String> {

    Optional<List<AppUserPermission>> findByAppUser(AppUser appUser);

    Optional<List<AppUserPermission>> findByAppUser_Id(String id);

    @Query("select a.appRole from AppUserPermission a " +
            "where a.appUser.id = ?1 ")
    Optional<List<AppRole>> findAppRoleByAppUser_Id(String id);



}