package com.cwg.egaming.repository;


import com.cwg.egaming.domain.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;


/**
 *	AppUserRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface AppUserRepository extends JpaRepository<AppUser, String> {

    @Query("select a from AppUser a where a.email = ?1")
    AppUser findByUserName(String userName);

    @Query("select a from AppUser a " +
            "where a.email like concat('%',?1,'%') or " +
            "a.appUserDetail.firstName like concat('%',?1,'%') or " +
            "a.appUserDetail.lastName like concat('%',?1,'%')")
    Optional<List<AppUser>> searchForEntityList(final String queryValue);

    @Query("select a from AppUser a " +
            "where (a.email like concat('%',?1,'%') or " +
            "a.appUserDetail.firstName like concat('%',?1,'%') or " +
            "a.appUserDetail.lastName like concat('%',?1,'%')) and " +
            "a.managedBy = ?2")
    Optional<List<AppUser>> searchForEntityList(final String queryValue, final String managerId);



    @Query("select a from AppUser a where a.id = ?1")
    Optional<AppUser> findByIdWithRef(String id);

    @Query("select a from AppUser a where a.managedBy = ?1")
    Optional<List<AppUser>> findByManagerUserId(String id);

    @Query("select a2 from AppUser a1, AppUser a2" +
            " where a1.id = a2.managedBy " +
            " order by a1.createdDate ")
    Optional<List<AppUser>> findByAllManagerUser();

    @Query("select a from AppUser a " +
            " where a.appUserDetail.appUserType.id = ?1 " +
            " order by a.createdDate ")
    Optional<List<AppUser>> findByUserTypeAgent(final String id);

    @Query("select a from AppUser a " +
            " WHERE a.appUserDetail.tokenValue = ?1")
    Optional<AppUser> findByTokenValue(String token);

    @Query("select a from AppUser a where a.email = ?1")
    Optional<AppUser> findByEmail(String email);

    @Query("select a from AppUser a where a.appUserDetail.phoneNumber = ?1")
    Optional<AppUser> findByPhoneNumber(String phoneNumber);

    @Query("select a from AppUser a where a.email = ?1 or a.appUserDetail.phoneNumber = ?1")
    Optional<AppUser> findByEmailOrPhoneNumber(String emailOrPhone);

    @Query("select a from AppUser a where a.email = ?1 or a.appUserDetail.phoneNumber = ?2")
    Optional<AppUser> findByEmailOrPhoneNumber(String email, String phone);



} 