package com.cwg.egaming.service.custom.impl;

import com.cwg.egaming.domain.*;
import com.cwg.egaming.domain.dto.*;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.custom.*;
import com.cwg.egaming.service.dto.CustomAgentDto;
import com.cwg.egaming.service.dto.CustomGroupRole;
import com.cwg.egaming.service.dto.CustomUserDto;
import com.cwg.egaming.service.dto.DashboardDto;
import com.cwg.egaming.service.gen.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.time.temporal.WeekFields;
import java.util.*;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 6/21/17
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DashboardServiceImpl.class);

    // Inject the appropriate Service(s)

    private AppUserService appUserService;
    private AppUserTypeService appUserTypeService;
    private AppUserDetailService appUserDetailService;
    private AppGroupService appGroupService;
    private AppGroupRoleService appGroupRoleService;
    private AppRoleService appRoleService;
    private AppUserLoginHistoryService appUserLoginHistoryService;
    private CompanyTypeService companyTypeService;
    private PreAgentRegService preAgentRegService;
    private AgentRegStatusService agentRegStatusService;
    private NotificationService notificationService;
    private BeneficiarySettlementService beneficiarySettlementService;
    private UtilOperationService utilOperationService;
    private AgentOperationService agentOperationService;
    private ReportOperationService reportOperationService;

    @Autowired
    public DashboardServiceImpl(AppUserService appUserService,
                                AppUserTypeService appUserTypeService,
                                AppUserDetailService appUserDetailService,
                                AppGroupService appGroupService,
                                AppGroupRoleService appGroupRoleService,
                                AppRoleService appRoleService,
                                AppUserLoginHistoryService appUserLoginHistoryService,
                                CompanyTypeService companyTypeService,
                                PreAgentRegService preAgentRegService,
                                AgentRegStatusService agentRegStatusService,
                                NotificationService notificationService,
                                BeneficiarySettlementService beneficiarySettlementService,
                                UtilOperationService utilOperationService,
                                ReportOperationService reportOperationService) {

        this.appUserService = appUserService;
        this.appUserTypeService = appUserTypeService;
        this.appUserDetailService = appUserDetailService;
        this.appGroupService = appGroupService;
        this.appGroupRoleService = appGroupRoleService;
        this.appRoleService = appRoleService;
        this.appUserLoginHistoryService = appUserLoginHistoryService;
        this.companyTypeService = companyTypeService;
        this.preAgentRegService = preAgentRegService;
        this.agentRegStatusService = agentRegStatusService;
        this.notificationService = notificationService;
        this.beneficiarySettlementService = beneficiarySettlementService;
        this.utilOperationService = utilOperationService;
        this.reportOperationService = reportOperationService;
    }

    @Value("${default.profile.picture}")
    private String defaultProfilePicture;

    @Value("${token.expiration.days}")
    private int tokenExpirationInDays;

    private static final int NO_OF_DAYS = 6;

    private  BigDecimal amount;

    private int counter;

    @Override
    public Optional<DashboardDto> createDashboard(String userType) {
        return null;
    }


    @Override
    public Optional<List<CustomUserDto>> retrieveAllAppUser() {

        List<AppUser> appUserList = appUserService.findAll();

        if(appUserList.isEmpty())
            return Optional.empty();

        return Optional.of(convertToCustomUserDto(appUserList));

    }

    @Override
    public Optional<List<CompanyTypeDto>> retrieveAllCompanyType() {
        List<CompanyType> companyTypeList = companyTypeService.getRepository().findAll();

        if (companyTypeList.isEmpty())
            return Optional.empty();

        // CONVERT ENTITIES To DTO
        List<CompanyTypeDto> companyTypeDtos =
                (List<CompanyTypeDto>) companyTypeService.entities2DTOs(companyTypeList);

        return Optional.of(companyTypeDtos);
    }

    @Override
    public Optional<CompanyTypeDto> retrieveCompanyTypeById(String companyTypeId) {

        CompanyType appUserType = companyTypeService.findByID(companyTypeId);

        if(appUserType == null)
            return Optional.empty();

        // CONVERT ENTITY To DTO
        CompanyTypeDto companyTypeDto = companyTypeService.entity2DTO(appUserType);

        return Optional.of(companyTypeDto);
    }


    @Override
    public Optional<List<AppUserTypeDto>> retrieveAllAppUserType() {
        List<AppUserType> appUserTypeList = appUserTypeService.findAll();

        if(appUserTypeList.isEmpty())
            return Optional.empty();

        // CONVERT ENTITIES To DTO
        List<AppUserTypeDto> appUserTypeDtos =
                (List<AppUserTypeDto>) appUserTypeService.entities2DTOs(appUserTypeList);

        return Optional.of(appUserTypeDtos);
    }

    @Override
    public Optional<List<AppGroupRoleDto>> getAppGroupRoleByAppGroup(String name) {
        Optional<AppGroupDto> appGroupDto = this.getAppGroupByName(name);
        AppGroup appGroup = appGroupService.dto2Entity(appGroupDto.get());
        Optional<List<AppGroupRoleDto>> appGroupRoleDtoList = appGroupRoleService.getAppGroupRoleByAppGroup(appGroup);
        return appGroupRoleDtoList;
    }

    @Override
    public Optional<AppGroupDto> getAppGroupByName(String name) {
        Optional<AppGroupDto> appGroup = appGroupService.getAppGroupByName(name);
        return appGroup;
    }

    @Override
    public Optional<List<CustomAgentDto>> retrieveAllStakeholder() {
        return reportOperationService.getAllAgents();
    }

    @Override
    public List<CustomAgentDto> retrieveStakeholderByCategory(List<CustomAgentDto> customAgentDtoList, String category) {
        return reportOperationService.getAllAgentsByCategory(customAgentDtoList, category);
    }

    @Override
    public List<CustomAgentDto> retrieveStakeholderByCategory(List<CustomAgentDto> customAgentDtoList,
                                                              String category,
                                                              String agentName) {
        return reportOperationService.getAllAgentsByCategory(customAgentDtoList, category, agentName);
    }

    @Override
    public Map<String, Integer> retrieveStakeholderRegistrationCount() {

        final Map<String, Integer> agentRegistrationAndDocumentCount
                = reportOperationService.getStakeholderRegistrationCount();

        Map<String, Integer> mapResult = new HashMap<>();

        //agentRegistrationAndDocumentCount = reportOperationService.getStakeholderRegistrationCount();

        mapResult = reportOperationService.getIssuedLicenseCount();

        mapResult.forEach((k,v) ->
                agentRegistrationAndDocumentCount.put(k, v)
        );

        mapResult = reportOperationService.getApplicationsCount();

        mapResult.forEach((k,v) ->
                agentRegistrationAndDocumentCount.put(k, v)
        );

        return agentRegistrationAndDocumentCount;
    }

    @Override
    public Map<String, List<Object[]>> retrieveTotalRevenue() {
        List<Object[]> resultSet = beneficiarySettlementService.getRepository().getTotalRevenueGroupByBeneficiaryName();

        return convertToMap(resultSet);
    }

    @Override
    public Map<String, List<Object[]>> retrieveRevenueByMonthRange(LocalDate startDate, LocalDate endDate) {

        List<LocalDate> localDates = utilOperationService.getFirstAndLastDateInAMonth(startDate, endDate);

        List<Object[]> resultSet = beneficiarySettlementService.getRepository()
                .getRevenueByMonth(java.sql.Date.valueOf(localDates.get(0)), java.sql.Date.valueOf(localDates.get(1)));

        return convertToMap(resultSet);
    }

    @Override
    public Map<String, List<Object[]>> retrieveRevenueByWeekRange(LocalDate startDate, LocalDate endDate) {
        List<LocalDate> localDates = utilOperationService.getFirstAndLastDateInAMonth(startDate, endDate);

        List<Object[]> resultSet = beneficiarySettlementService.getRepository()
                .getRevenueByWeek(java.sql.Date.valueOf(localDates.get(0)), java.sql.Date.valueOf(localDates.get(1)));

        long noOfWeeks = ChronoUnit.WEEKS.between(localDates.get(0), localDates.get(1)) + 1;

        return convertToMap(resultSet, noOfWeeks, localDates.get(0), true);
    }

    @Override
    public Map<String, List<Object[]>> retrieveRevenueByDailyRange(LocalDate startDate, LocalDate endDate) {

        List<LocalDate> localDates = utilOperationService.getFirstAndLastDateInAMonth(startDate, endDate);

        List<Object[]> resultSet = beneficiarySettlementService.getRepository()
                .getRevenueByWeek(java.sql.Date.valueOf(localDates.get(0)), java.sql.Date.valueOf(localDates.get(1)));

        return convertToMap(resultSet, 0, startDate, false);
    }

    @Override
    public Optional<List<AppUserDetailDto>> retrieveAppUserDetailByUserType(AppUserTypeDto appUserTypeDto) {
        AppUserType appUserType =  appUserTypeService.dto2Entity(appUserTypeDto);
        Optional<List<AppUserDetail>> appUserDetails = appUserDetailService.getAppUserDetailsByAppUserType(appUserType);
        List<AppUserDetailDto> appUserDetailDtoList = (List<AppUserDetailDto>) appUserDetailService.entities2DTOs(appUserDetails.get());
        return Optional.of(appUserDetailDtoList);
    }

    @Override
    public Optional<List<PreAgentRegDto>> retrieveAgentByCompanyType(String companyType) {
        return preAgentRegService.retrieveAgentByCompanyType(companyType);
    }

    @Override
    public Optional<List<AppUserLoginHistoryDto>> retrieveLoginDetailsByFailedLogin(AppUser appUser) {
        List<AppUserLoginHistory> appUserLoginHistory = appUserLoginHistoryService.getAppUserLoginfindByFailedLogin(appUser);
        List<AppUserLoginHistoryDto> appUserLoginHistoryDtoList = (List<AppUserLoginHistoryDto>) appUserLoginHistoryService.entities2DTOs(appUserLoginHistory);
        return Optional.of(appUserLoginHistoryDtoList);
    }

    @Override
    public Optional<List<AppUserLoginHistoryDto>> retrieveLoginDetailsBySuccessfulLogin(AppUser appUser) {
        List<AppUserLoginHistory> appUserLoginHistory = appUserLoginHistoryService.getAppUserLoginfindBySuccessfulLogin(appUser);
        List<AppUserLoginHistoryDto> appUserLoginHistoryDtoList = (List<AppUserLoginHistoryDto>) appUserLoginHistoryService.entities2DTOs(appUserLoginHistory);
        return Optional.of(appUserLoginHistoryDtoList);
    }

    @Override
    public Optional<List<PreAgentRegDto>> retrieveAllAgentRegistration() {
        List<PreAgentReg> preAgentRegList = preAgentRegService.getRepository().findAll();

        if(preAgentRegList == null || preAgentRegList.isEmpty())
            return Optional.empty();

        List<PreAgentRegDto> preAgentRegDtos = (List<PreAgentRegDto>) preAgentRegService.entities2DTOs(preAgentRegList);

        // Return as Optional List
        return Optional.of(preAgentRegDtos);
    }

    @Override
    public Optional<List<PreAgentRegDto>> retrieveAllAgentRegistrationByStatus(int statusCode) {
        Optional<AgentRegStatus> agentRegStatus = agentRegStatusService
                .getRepository()
                .findAgentRegStatusByStatusCodeEquals(statusCode);

        LOGGER.info("*** Evaluating Agent with Status ***");
        if(!agentRegStatus.isPresent())
            return Optional.empty();
        LOGGER.info("*** Evaluated Agent with Status {} ***", agentRegStatus.get().getName());

        Optional<List<PreAgentReg>> preAgentRegList = preAgentRegService
                .getRepository()
                .findPreAgentRegByAgentRegStatus(agentRegStatus.get());

        if(!preAgentRegList.isPresent())
            return Optional.empty();

        List<PreAgentRegDto> preAgentRegDtos =
                (List<PreAgentRegDto>) preAgentRegService.entities2DTOs(preAgentRegList.get());

        return Optional.of(preAgentRegDtos);
    }
    /*************************************************************************************************/
    /*********************************** SUPPORTING METHODS *******************************************/
    /*************************************************************************************************/

    private Map<String,List<Object[]>> convertToMap(List<Object[]> resultSet) {

        Map<String, List<Object[]>> pivotData = new HashMap<>();

        resultSet.forEach( rs -> {

            if(pivotData.containsKey(rs[0].toString())) {
                List<Object[]> previousObject = pivotData.get(rs[0].toString());
                previousObject.add(rs);
            }else {
                List<Object[]> newObject = new ArrayList<>();
                newObject.add(rs);
                pivotData.put(rs[0].toString(), newObject);
            }
        });

        return pivotData;
    }

    private Map<String,List<Object[]>> convertToMap(List<Object[]> resultSet, long noOfWeeks,
                                                    LocalDate date, boolean isWeekly) {

        Map<String, List<Object[]>> pivotData = new HashMap<>();

        resultSet.forEach( rs -> {

            if(isWeekly) rs[3] = ZonedDateTime.parse(rs[2].toString()).get(WeekFields.ISO.weekOfMonth());

            if(pivotData.containsKey(rs[0].toString())) {
                List<Object[]> previousObject = pivotData.get(rs[0].toString());
                previousObject.add(rs);
            }else {
                List<Object[]> newObject = new ArrayList<>();
                newObject.add(rs);
                pivotData.put(rs[0].toString(), newObject);
            }
        });

        return (isWeekly)? generateWeeklyPivotData(pivotData, noOfWeeks)
                :generateDailyPivotData(pivotData, date);
    }

    private Map<String, List<Object[]>> generateWeeklyPivotData(Map<String, List<Object[]>> weeks, long noOfWeeks) {

        Map<String, List<Object[]>> pivotData = new HashMap<>();
        counter = 0;

        while(++counter <= noOfWeeks) {

            weeks.forEach((k, v) -> {
                Object[] data = {"Week "+ counter, 0};
                amount = new BigDecimal(0);

                v.forEach(o -> {

                    if(Integer.parseInt(o[3].toString()) == counter)
                        amount = amount.add(new BigDecimal(o[1].toString()));
                });

                data[1] = amount.doubleValue();

                if(pivotData.containsKey(k)) {
                    List<Object[]> previousObject = pivotData.get(k);
                    previousObject.add(data);
                }else {
                    List<Object[]> newObject = new ArrayList<>();
                    newObject.add(data);
                    pivotData.put(k, newObject);
                }

            });

        }

        return pivotData;
    }

    private Map<String, List<Object[]>> generateDailyPivotData(Map<String, List<Object[]>> days, LocalDate date) {

        Map<String, List<Object[]>> pivotData = new HashMap<>();
        counter = -1;
        LocalDate weekStartDate = date.with(TemporalAdjusters.previousOrSame(WeekFields.ISO.getFirstDayOfWeek()));

        while(++counter <= NO_OF_DAYS) {

            LocalDate selectDate = weekStartDate.plusDays(counter);

            days.forEach((k, v) -> {
                Object[] data = {selectDate.toString(), 0};
                amount = new BigDecimal(0);

                v.forEach(o -> {

                    if(selectDate.compareTo(ZonedDateTime.parse(o[2].toString()).toLocalDate()) == 0)
                        amount = amount.add(new BigDecimal(o[1].toString()));
                });

                data[1] = amount.doubleValue();

                if(pivotData.containsKey(k)) {
                    List<Object[]> previousObject = pivotData.get(k);
                    previousObject.add(data);
                }else {
                    List<Object[]> newObject = new ArrayList<>();
                    newObject.add(data);
                    pivotData.put(k, newObject);
                }

            });

        }

        return pivotData;
    }


    private List<AppGroupRole> getUserPermissionGroup(List<AppUserPermission> userPermissionsList,
                                                      List<AppGroupRole> appGroupRoleList) {
        if(userPermissionsList == null && appGroupRoleList == null) return null;

        List<AppGroupRole> appGroupRoleList1 = new ArrayList<>();

        for (AppGroupRole appGroupRole : appGroupRoleList) {
            for(AppUserPermission aup: userPermissionsList)
                if(appGroupRole.getAppRole().getId().equals(aup.getAppRole().getId()))
                    appGroupRoleList1.add(appGroupRole);
        }

        return appGroupRoleList1;
    }



    private Optional<List<AppRole>> extractAppRoleList(List<CustomGroupRole> customGroupRoleList) {
        List<AppRole> appRoleList = new ArrayList<>();

        for(CustomGroupRole cgr:customGroupRoleList) {
            appRoleList.add(appRoleService.dto2Entity(cgr.getAppRoleDto()));
        }

        return (!appRoleList.isEmpty())?Optional.of(appRoleList) : Optional.empty();
    }

    private Optional<List<AppGroup>> extractAppGroupList(List<CustomGroupRole> customGroupRoleList) {
        List<AppGroupDto> appGroupDtos = new ArrayList<>();

        for(CustomGroupRole cgr : customGroupRoleList) {
            if(containsAppGroup(cgr.getAppGroupDto().getName(), appGroupDtos)) continue;
            appGroupDtos.add(cgr.getAppGroupDto());
        }

        return (appGroupDtos.isEmpty())?Optional.empty()
                :Optional.of((List<AppGroup>)appGroupService.dtos2Entities(appGroupDtos));
    }

    private boolean containsAppGroup(final String strFinder, List<AppGroupDto> eList){
        boolean isFound = false;
        for(AppGroupDto obj : eList) {
            if(obj.getName().equals(strFinder)) return true;
        }

        return isFound;
    }

    private CustomUserDto convertToCustomUserDto(AppUser appUser) {

        // Create the CustomUserDto List
        CustomUserDto cud = CustomUserDto.builder()
                .id(appUser.getId())
                .appUser(appUserService.entity2DTO(appUser) )
                .appUserDetail(appUserDetailService.entity2DTO(appUser.getAppUserDetail()))
                .selectedAppUserType(appUserTypeService.entity2DTO(appUser.getAppUserDetail().getAppUserType()))
                .build();

        // Add the CustomUserDto to the List
        return cud;
    }

    private List<CustomUserDto> convertToCustomUserDto(List<AppUser> appUserList) {

        // Create the CustomUserDto List
        List<CustomUserDto> customUserDtos = new ArrayList<>();

        for(AppUser appUser:appUserList) {
            /*CustomUserDto cud = CustomUserDto.builder()
                    .id(appUser.getId())
                    .appUser(appUserService.entity2DTO(appUser) )
                    .appUserDetail(appUserDetailService.entity2DTO(appUser.getAppUserDetail()))
                    .selectedAppUserType(appUserTypeService.entity2DTO(appUser.getAppUserDetail().getAppUserType()))
                    .build();*/

            // Add the CustomUserDto to the List
            customUserDtos.add(convertToCustomUserDto(appUser));
        }

        return customUserDtos;
    }

    private AppUserDetail buildNewAppUserDetail(AppUserDetailDto appUserDetail) {
        return AppUserDetail.builder()
                .dateOfBirth(appUserDetail.getDateOfBirth())
                .firstName(appUserDetail.getFirstName())
                .lastName(appUserDetail.getLastName())
                .alternativeEmail(appUserDetail.getAlternativeEmail())
                .gender(appUserDetail.getGender())
                .otherName(appUserDetail.getOtherName())
                .otherPhoneNumber(appUserDetail.getOtherPhoneNumber())
                .passwordChangeRequired(appUserDetail.getPasswordChangeRequired())
                .phoneNumber(appUserDetail.getPhoneNumber())
                .profilePicture(appUserDetail.getPasswordChangeRequired())
                .tokenExpiryDate(appUserDetail.getTokenExpiryDate())
                .tokenValue(appUserDetail.getTokenValue())
                .status(AppConstant.SEEN_ENTITY)
                .build();
    }

    private AppUser buildNewAppUser(AppUserDto appUser) {
        return AppUser.builder()
                .email(appUser.getEmail())
                .managedBy(appUser.getManagedBy())
                .password(appUser.getPassword())
                .status(AppConstant.NEW_ENTITY)
                .build();
    }



    private ZonedDateTime getDateInDays(int days) {
        ZonedDateTime today = ZonedDateTime.now();
        today.plusDays(days);

        return today;
    }
}
