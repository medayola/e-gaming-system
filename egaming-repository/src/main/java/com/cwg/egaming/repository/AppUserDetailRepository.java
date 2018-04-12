package com.cwg.egaming.repository;


import com.cwg.egaming.domain.AppUserDetail;
import com.cwg.egaming.domain.AppUserType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;


/**
 *	AppUserDetailRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface AppUserDetailRepository extends JpaRepository<AppUserDetail, String> {

    @Query("select a from AppUserDetail a where a.appUser.id = ?1")
    Optional<AppUserDetail> findByUserId(String id);

    Optional<List<AppUserDetail>> findByAppUserType(AppUserType appUser);

    @Query("select a from AppUserDetail  a where a.firstName = ?1 and a.lastName = ?2 and a.phoneNumber = ?3")
    List<AppUserDetail> findByUserDetails(String firstName, String lastName, String phoneNumber);
} 