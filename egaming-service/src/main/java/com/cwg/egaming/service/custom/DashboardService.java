package com.cwg.egaming.service.custom;

import com.cwg.egaming.domain.AppUser;
import com.cwg.egaming.domain.dto.*;
import com.cwg.egaming.service.dto.CustomAgentDto;
import com.cwg.egaming.service.dto.CustomUserDto;
import com.cwg.egaming.service.dto.DashboardDto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 6/21/17
 */
public interface DashboardService {

    Optional<DashboardDto> createDashboard(String userType);

    Optional<List<AppGroupRoleDto>> getAppGroupRoleByAppGroup(String name);

    Optional<List<AppUserDetailDto>> retrieveAppUserDetailByUserType(AppUserTypeDto appUserTypeDto);

    Optional<List<PreAgentRegDto>> retrieveAgentByCompanyType(String companyType);

    Optional<List<AppUserLoginHistoryDto>> retrieveLoginDetailsByFailedLogin(AppUser appUser);

    Optional<List<AppUserLoginHistoryDto>> retrieveLoginDetailsBySuccessfulLogin(AppUser appUser);

    Optional<List<PreAgentRegDto>> retrieveAllAgentRegistration();

    Optional<List<PreAgentRegDto>> retrieveAllAgentRegistrationByStatus(int statusCode);

    Optional<List<AppUserTypeDto>> retrieveAllAppUserType();

    Optional<List<CustomUserDto>> retrieveAllAppUser();

    Optional<List<CompanyTypeDto>> retrieveAllCompanyType();

    Optional<CompanyTypeDto> retrieveCompanyTypeById(String companyTypeId);

    Optional<AppGroupDto> getAppGroupByName(String name);

    Optional<List<CustomAgentDto>> retrieveAllStakeholder();

    List<CustomAgentDto> retrieveStakeholderByCategory(List<CustomAgentDto> customAgentDtoList, String category);

    List<CustomAgentDto> retrieveStakeholderByCategory(List<CustomAgentDto> customAgentDtoList,
                                                       String category, String agentName);

    Map<String, Integer> retrieveStakeholderRegistrationCount();

    Map<String, List<Object[]>> retrieveTotalRevenue();

    Map<String, List<Object[]>> retrieveRevenueByMonthRange(LocalDate startDate, LocalDate endDate);

    Map<String, List<Object[]>> retrieveRevenueByWeekRange(LocalDate startDate, LocalDate endDate);

    Map<String, List<Object[]>> retrieveRevenueByDailyRange(LocalDate startDate, LocalDate endDate);
}
