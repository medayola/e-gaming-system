package com.cwg.egaming.repository;


import com.cwg.egaming.domain.AppUser;
import com.cwg.egaming.domain.AppUserLoginHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


/**
 *	AppUserLoginHistoryRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface AppUserLoginHistoryRepository extends JpaRepository<AppUserLoginHistory, String> {

    @Query("select a from AppUserLoginHistory a where a.loginSuccessful = true " +
            "AND a.appUser = ?1 order by a.loginTime desc")
    List<AppUserLoginHistory> findAppUserLoginHistoryByUserId(String userId);

    @Query("select a from AppUserLoginHistory a where a.loginSuccessful = false " +
            "AND a.appUser = ?1")
    List<AppUserLoginHistory> findAppUserLoginHistoryByFailedLogin(AppUser appUser);

    @Query("select a from AppUserLoginHistory a where a.loginSuccessful = true " +
            "AND a.appUser = ?1")
    List<AppUserLoginHistory> findAppUserLoginHistoryBySuccessfulLogin(AppUser appUser);
} 