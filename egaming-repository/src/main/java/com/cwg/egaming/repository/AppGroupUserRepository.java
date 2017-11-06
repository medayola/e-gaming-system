package com.cwg.egaming.repository;


import com.cwg.egaming.domain.AppGroup;
import com.cwg.egaming.domain.AppGroupUser;
import com.cwg.egaming.domain.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;


/**
 *	AppGroupUserRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface AppGroupUserRepository extends JpaRepository<AppGroupUser, String> {

    Optional<List<AppGroupUser>> findByAppUser(AppUser appUser);

    @Query("select u.appGroup from AppGroupUser u where u.appUser.id = ?1")
    List<AppGroup> findUserAssignedGroups(String userId);

    @Query("select u from AppGroupUser u where u.appUser.id = ?1 AND  u.appGroup.id = ?2")
    List<AppGroupUser> findAppGroupUserByAppGroupUser(String userId, String groupId);
} 