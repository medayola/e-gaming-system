package com.cwg.egaming.service.custom.impl;

import com.cwg.egaming.domain.*;
import com.cwg.egaming.domain.dto.AppGroupDto;
import com.cwg.egaming.domain.dto.AppUserDetailDto;
import com.cwg.egaming.domain.dto.AppUserDto;
import com.cwg.egaming.domain.dto.AppUserTypeDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.custom.NotificationService;
import com.cwg.egaming.service.custom.UserOperationService;
import com.cwg.egaming.service.custom.UtilOperationService;
import com.cwg.egaming.service.dto.CustomGroupRole;
import com.cwg.egaming.service.dto.CustomUserDto;
import com.cwg.egaming.service.dto.service.GenericMailDto;
import com.cwg.egaming.service.exception.InvalidTokenException;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;
import com.cwg.egaming.service.exception.UserNotFoundException;
import com.cwg.egaming.service.gen.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.*;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 5/18/17
 */
@Service
@Transactional
public class UserOperationServiceImpl implements UserOperationService {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(UserOperationServiceImpl.class);



    @Autowired AppUserService appUserService;
    @Autowired AppUserTypeService appUserTypeService;
    @Autowired AppUserDetailService appUserDetailService;
    @Autowired AppGroupService appGroupService;
    @Autowired AppGroupUserService appGroupUserService;
    @Autowired AppGroupRoleService appGroupRoleService;
    @Autowired AppRoleService appRoleService;
    @Autowired AppUserPermissionService appUserPermissionService;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired UtilOperationService utilOperationService;

    @Autowired NotificationService notificationService;

    @Value("${default.profile.picture}")
    private String defaultProfilePicture;

    @Value("${token.expiration.days}")
    private int tokenExpirationInDays;


    @Override
    public Optional<CustomUserDto> createNewUser(CustomUserDto customUserDto,
                                                 CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException {

        if((appUserService == null && appUserDetailService == null) || customUserDto == null) {
            LOGGER.debug("Error: User Service or the UserDto is unavailable at this time");
            return Optional.empty();
        }
        Optional<AppUser> User = utilOperationService.verifyEntityExistence(customUserDto.getAppUser().getEmail(), AppConstant.EntityType.USER_EMAIL);

        if(User.isPresent())
            throw new ModelAlreadyExistException("AppUser Email", "User With this EMAIL already exist");

        try {
                // Save New AppUser Record
                LOGGER.info("About Saving New User Account! with {} group selected ",
                        customUserDto.getSelectedAppGroupList().size());

                AppUser appUser = buildNewAppUser(customUserDto.getAppUser());
                AppUserDetail appUserDetail = buildNewAppUserDetail(customUserDto.getAppUserDetail());
                AppUserType appUserType = appUserTypeService.dto2Entity(customUserDto.getSelectedAppUserType());
                List<AppGroup> appGroupList = (customUserDto.getSelectedAppGroupList() != null)?
                        (List<AppGroup>) appGroupService.dtos2Entities(customUserDto.getSelectedAppGroupList())
                        :new ArrayList<>();


                String password= appUser.getPassword();
                String token = (password == null || password.isEmpty())?UUID.randomUUID().toString():"";
                LOGGER.info("Password ................{} ", password);
                // Hash the password
                appUser.setPassword((password != null)?passwordEncoder.encode(appUser.getPassword()):"");
                appUser.setManagedBy((currentAppUserDto != null)?currentAppUserDto.getCurrentUserId():null);
                appUser.setStatus(AppConstant.NEW_ENTITY);
                appUserDetail.setProfilePicture(defaultProfilePicture);
                appUserDetail.setTokenValue(token);
                appUserDetail.setTokenExpiryDate(ZonedDateTime.now().plusDays(tokenExpirationInDays));

                Optional<AppUser> entity = saveNewUserAccountWithGroupPermission(appUser,
                        appUserDetail, appUserType, appGroupList, currentAppUserDto);

                LOGGER.info("Is Appuser {}", entity.isPresent());
                if(!entity.isPresent())
                    return Optional.empty();

                // Send User Notification
                /*sendUserAccountNotification(
                        AppConstant.UserAccountManagementNotificationType.FIRST_TIME_LOGIN.getUserAccountType(),
                        appUserDetail.getFirstName()+" "+appUserDetail.getLastName(), entity.get(),
                        token, AppConstant.NotificationTemplateType.ACCOUNT_ACTIVATION);*/

                //send sms Notification
                sendUserAccountSMSNotification(
                    AppConstant.UserAccountManagementNotificationType.FIRST_TIME_LOGIN.getUserAccountType(),
                    appUserDetail.getFirstName(), entity.get(),
                    token, AppConstant.NotificationTemplateType.ACCOUNT_ACTIVATION);

                //Passing Parameters for Notification
                return Optional.of(CustomUserDto.builder().appUser(appUserService.entity2DTO(entity.get())).build());

            } catch (Exception e) {
                e.printStackTrace();
                LOGGER.debug("Error: The New User Account Creation Service is TEMPORARY DOWN! " );
            }

        return Optional.empty();
    }


    @Override
    public Optional<AppUser> createQuickUser(CustomUserDto customUserDto, CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException {
        if(customUserDto == null) return Optional.empty();

        String searchValue = (customUserDto.getAppUser().getEmail() != null
                && !customUserDto.getAppUser().getEmail().isEmpty())?customUserDto.getAppUser().getEmail():
                customUserDto.getAppUserDetail().getPhoneNumber();
        // Check for the user existence
        Optional<AppUser> appUser = utilOperationService.verifyEntityExistence(searchValue, AppConstant.EntityType.USER_EMAIL_OR_PHONE);

        if(appUser.isPresent()) return appUser;

        Optional<CustomUserDto> customUserDto1;
        try {
            // Create a new user
            AppUserType aut = appUserTypeService.findByID(AppConstant.UserType.DEFAULT_USER);
            AppGroup ag = appGroupService.findByID(AppConstant.Group.DEFAULT);
            List<AppGroup> appGroups = new ArrayList<>();
            appGroups.add(ag);
            //
            customUserDto.setSelectedAppUserType(appUserTypeService.entity2DTO(aut));
            customUserDto.setSelectedAppGroupList((List<AppGroupDto>) appGroupService.entities2DTOs(appGroups));

            customUserDto1 = createNewUser(customUserDto, currentAppUserDto);
        }catch (Exception ex) {
            LOGGER.error("Error creating quick user {}", ex.getLocalizedMessage());
            return Optional.empty();
        }
        return customUserDto1.isPresent()?Optional.of(appUserService.dto2Entity(customUserDto1.get().getAppUser()))
                :Optional.empty();
    }


    @Override
    public Optional<CustomUserDto> modifyUser(CustomUserDto customUserDto,
                                              CurrentAppUserDto currentAppUserDto) throws UserNotFoundException {
        if( customUserDto == null)
            throw new UserNotFoundException("The User selected to be updated, does not exists! ");

        try {
            // Save New AppUser Record
            LOGGER.info("*** Updating User Account {} ",
                    customUserDto.getAppUser().getEmail());

            AppUser appUser = appUserService.dto2Entity(customUserDto.getAppUser());
            AppUserDetail appUserDetail = appUserDetailService.dto2Entity(customUserDto.getAppUserDetail());
            AppUserType appUserType = appUserTypeService.dto2Entity(customUserDto.getSelectedAppUserType());
            List<AppGroup> appGroupList = (customUserDto.getSelectedAppGroupList() != null)?
                    (List<AppGroup>) appGroupService.dtos2Entities(
                    customUserDto.getSelectedAppGroupList())
                    : new ArrayList<>();


            String password= appUser.getPassword();
            LOGGER.info("New Password ................{} \n{} {}", password,
                    appUserDetail.getLastName(), appUserDetail.getFirstName());

            // Hash the password
            appUser.setPassword(passwordEncoder.encode(customUserDto.getAppUser().getPassword()));
            appUser.setStatus(AppConstant.SEEN_ENTITY);
            //if(currentAppUserDto != null) appUser.setManagedBy(currentAppUserDto.getCurrentUserId());
            appUserDetail.setTokenValue(null);
            appUserDetail.setTokenExpiryDate(null);

            Optional<AppUser> entity = updateUserAccount(appUser,
                    appUserDetail, appUserType, appGroupList, currentAppUserDto);

            //Passing Parameters for Notification
            return (entity.isPresent())?Optional.of(CustomUserDto.builder()
                    .appUser(appUserService.entity2DTO(entity.get()))
                    .appUserDetail(appUserDetailService.entity2DTO(entity.get().getAppUserDetail()))
                    .selectedAppUserType(appUserTypeService.entity2DTO(entity.get().getAppUserDetail().getAppUserType()))
                    .build()) : Optional.empty();


        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.debug("Error: The New User Account Creation Service is TEMPORARY DOWN! " );
        }

        return Optional.empty();
    }

    @Override
    public Optional<AppUser> createQuickUser(CustomUserDto customUserDto, CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException {
        if(customUserDto == null) return Optional.empty();

        String searchValue = (customUserDto.getAppUser().getEmail() != null
                && !customUserDto.getAppUser().getEmail().isEmpty())?customUserDto.getAppUser().getEmail():
                customUserDto.getAppUserDetail().getPhoneNumber();
        // Check for the user existence
        Optional<AppUser> appUser = utilOperationService.verifyEntityExistence(
                searchValue, AppConstant.EntityType.USER_EMAIL_OR_PHONE);
        if(appUser.isPresent()) return appUser;

        Optional<CustomUserDto> customUserDto1;
        try {
            // Create a new user
            AppUserType aut = appUserTypeService.findByID(AppConstant.UserType.DEFAULT_USER);
            AppGroup ag = appGroupService.findByID(AppConstant.Group.DEFAULT);
            List<AppGroup> appGroups = new ArrayList<>();
            appGroups.add(ag);
            //
            customUserDto.setSelectedAppUserType(appUserTypeService.entity2DTO(aut));
            customUserDto.setSelectedAppGroupList((List<AppGroupDto>) appGroupService.entities2DTOs(appGroups));

            customUserDto1 = createNewUser(customUserDto, currentAppUserDto);
        }catch (Exception ex) {
            LOGGER.error("Error creating quick user {}", ex.getLocalizedMessage());
            return Optional.empty();
        }
        return customUserDto1.isPresent()?Optional.of(appUserService.dto2Entity(customUserDto1.get().getAppUser()))
                :Optional.empty();
    }

    @Override
    public Optional<CustomUserDto> retrieveOneAppUser(CustomUserDto customUserDto) {

        if(customUserDto == null || customUserDto.getId().isEmpty())
            return Optional.empty();

        AppUser appUser = appUserService.getRepository().findOne(customUserDto.getId());

        if(appUser == null)
            return Optional.empty();

        // BUILD CUSTOM USER DTO
        CustomUserDto userDto = convertToCustomUserDto(appUser);

        return Optional.of(userDto);
    }

    @Override
    public Optional<CustomUserDto> retrieveOneAppUserByEmailOrPhone(String uniqueId) {
        if(uniqueId == null || uniqueId.isEmpty()) return Optional.empty();

        Optional<AppUser> appUser;

        try {
            appUser = utilOperationService.verifyEntityExistence(uniqueId, AppConstant.EntityType.USER_EMAIL_OR_PHONE);
        } catch (ModelAlreadyExistException e) {
            LOGGER.error("*** Could not verify User supplied details ***");
            return Optional.empty();
        }

        if(!appUser.isPresent()) return Optional.empty();

        // BUILD CUSTOM USER DTO
        CustomUserDto userDto = convertToCustomUserDto(appUser.get());

        return Optional.of(userDto);
    }

    @Override
    public Optional<List<CustomUserDto>> retrieveAllAppUser() {

        List<AppUser> appUserList = appUserService.findAll();

        if(appUserList.isEmpty())
            return Optional.empty();

        return Optional.of(convertToCustomUserDto(appUserList));

    }

    @Override
    public Optional<CustomUserDto> retrieveAppUserByActivationToken(String token)  throws InvalidTokenException {
        if(token == null) return Optional.empty();

        Optional<AppUser> appUserOptional = appUserService.getRepository().findByTokenValue(token);
        if(!appUserOptional.isPresent()) return Optional.empty();

        // Check for the validity of the token
        if(appUserOptional.get().getAppUserDetail().getTokenExpiryDate().isBefore(ZonedDateTime.now()))
            throw new InvalidTokenException("The User Activation Token has Expired");

        return Optional.of(convertToCustomUserDto(appUserOptional.get()));
    }

    @Override
    public Optional<List<CustomUserDto>> retrieveAppUserById(String currentUserId) {
        Optional<List<AppUser>> appUserListOptional = appUserService.getRepository()
                .findByManagerUserId(currentUserId);

        if(appUserListOptional.isPresent()) {
            return Optional.of(convertToCustomUserDto(appUserListOptional.get()));
        }else
            return Optional.empty();

    }



    @Override
    public Optional<AppGroupRole> saveGroupAssignedPermission(AppGroup appGroup, List<AppRole> appRoleList,
                                                              CurrentAppUserDto currentAppUserDto) throws Exception {
        // 1. Retrieve the Group with Roles if any
        Optional<List<AppGroupRole>> appGroupRoleListOptional = appGroupRoleService
                .getRepository()
                .findByAppGroup(appGroup);
        LOGGER.info("*** Any previously assigned permissions? {} ****", appGroupRoleListOptional.isPresent());

        if(!appGroupRoleListOptional.isPresent())
            return null;

        // 2. extract the groupRole List
        List<AppGroupRole> appGroupRoleList = appGroupRoleListOptional.get();

        // 3. Create a new AppGroupRole List to store the newly assigned roles
        List<AppGroupRole> newGroupPermissionList = new ArrayList<>();

        for(AppRole appRole : appRoleList) {
            AppGroupRole appGroupRole = AppGroupRole.builder()
                    .appGroup(appGroup)
                    .appRole(appRole)
                    .status(AppConstant.NEW_ENTITY)
                    .build();

            // Add the new GroupRole
            newGroupPermissionList.add(appGroupRole);
        }

        LOGGER.info("*** A total of {} permission(s) were added to the group {} ****",
                newGroupPermissionList.size(), appGroup.getName());

        // 4. Remove the previous assigned Roles to the Group
        appGroupRoleService.delete(appGroupRoleList);

        // 5. Add the new list of Role(s) to the Group if any
        if(!newGroupPermissionList.isEmpty()) {
            List<AppGroupRole> savedAppGroupRoleList =
                    appGroupRoleService.saveNew(newGroupPermissionList, currentAppUserDto);

            return Optional.of(savedAppGroupRoleList.get(0));
        }

        return Optional.empty();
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
    public Optional<AppUserTypeDto> retrieveOneAppUserType(String appUserTypeId) {
        AppUserType appUserType = appUserTypeService.findByID(appUserTypeId);

        if(appUserType == null)
            return Optional.empty();

        // CONVERT ENTITIES To DTO
        AppUserTypeDto appUserTypeDto = appUserTypeService.entity2DTO(appUserType);

        return Optional.of(appUserTypeDto);
    }



    @Override
    public Optional<AppUserTypeDto> retrieveAppUserTypeById(String userTypeId) {

        AppUserType appUserType = appUserTypeService.findByID(userTypeId);

        if(appUserType == null)
            return Optional.empty();

        // CONVERT ENTITY To DTO
        AppUserTypeDto appUserTypeDto = appUserTypeService.entity2DTO(appUserType);

        return Optional.of(appUserTypeDto);
    }

    @Override
    public Optional<List<AppUserTypeDto>> searchForAppUserType(String searchValue) {

        List<AppUserType> appUserTypeList = appUserTypeService.getRepository().searchForEntityList(searchValue);

        return (appUserTypeList.isEmpty())?Optional.empty():
                Optional.of((List<AppUserTypeDto>) appUserTypeService.entities2DTOs(appUserTypeList));
    }

    @Override
    public Optional<AppUserTypeDto> createUserType(AppUserTypeDto appUserTypeDto, CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException {

        if(appUserTypeDto == null)
            return Optional.empty();

        AppUserType newAppUserType = AppUserType.builder()
                .name(appUserTypeDto.getName())
                .description(appUserTypeDto.getDescription())
                .status(AppConstant.NEW_ENTITY)
                .build();

        try {
            LOGGER.info("***** About Saving User Type Details ******");
            newAppUserType = appUserTypeService.saveNew(newAppUserType,
                    currentAppUserDto);
            LOGGER.info("*** Finished Saving User Type Details ***");

            return Optional.of(appUserTypeService.entity2DTO(newAppUserType));

        } catch (Exception e) {
            e.printStackTrace();
            return Optional.empty();
        }

    }

    @Override
    public Optional<AppUserTypeDto> modifyUserType(AppUserTypeDto appUserTypeDto, CurrentAppUserDto currentAppUserDto)
            throws UserNotFoundException {

        if(appUserTypeDto == null)
            return Optional.empty();

        AppUserType updatedAppUserType = null;
        AppUserType aut = appUserTypeService.dto2Entity(appUserTypeDto);
        aut.setName(appUserTypeDto.getName());
        aut.setDescription(appUserTypeDto.getDescription());
        aut.setHomePageUrl(appUserTypeDto.getHomePageUrl());
        appUserTypeDto.setStatus(AppConstant.SEEN_ENTITY);

        try {
            LOGGER.info("*** About Saving Updated User Type Details, {}-{} ***",aut.getName(), appUserTypeDto.getName());
            updatedAppUserType = appUserTypeService.saveUpdate(aut, currentAppUserDto);
            LOGGER.info("*** Finished Saving Updated User Type Details ***");

            return Optional.of(appUserTypeService.entity2DTO(updatedAppUserType));

        } catch (Exception e) {
            e.printStackTrace();
            return Optional.empty();
        }

    }

    @Override
    public Optional<AppUserTypeDto> deleteUserType(AppUserTypeDto appUserTypeDto) throws UserNotFoundException {

        if(appUserTypeDto == null)
            throw new UserNotFoundException("No Such User Account Type Found");

        AppUserType appUserType = appUserTypeService.dto2Entity(appUserTypeDto);

        LOGGER.info("**** About Deleting User Account Type ****");
        AppUserType aUserType = appUserTypeService.delete(appUserType);
        LOGGER.info("**** Completed Deleting User Account Type ****");

        if(aUserType == null)
            return Optional.of(appUserTypeService.entity2DTO(appUserType));
        else
            return Optional.empty();
    }

    @Override
    public Optional<List<CustomGroupRole>> retrieveAllAppGroupPermission(String assigneeId) {

        List<AppGroupRole> appGroupRoleList = appGroupRoleService.findAll();
        if(appGroupRoleList.isEmpty()) return Optional.empty();

        // Obtain the permissions for the assignee
        Optional<List<AppUserPermission>> appUserPermissionList = appUserPermissionService
                .getRepository().findByAppUser_Id(assigneeId);

        List<CustomGroupRole> customGroupRoleList = iterateAndBuildUserGroupPermission(appGroupRoleList, appUserPermissionList);

        return Optional.of(customGroupRoleList);
    }

    @Override
    public Optional<List<CustomGroupRole>> retrieveAppGroupPermissionByUserId(String assignerId, String assigneeId) {
        if(assigneeId == null || assignerId == null) return Optional.empty();

        // 1. Obtain the assigned groups using the assignerId
        List<AppGroup> appGroupList = appGroupUserService.getRepository().findUserAssignedGroups(assignerId);
        if(appGroupList.isEmpty()) return Optional.empty();

        List<AppGroupRole> appGroupRoleList = new ArrayList<>();
        // Obtain the permissions for the assignee
        Optional<List<AppUserPermission>> appUserPermissionList = appUserPermissionService
                                                               .getRepository().findByAppUser_Id(assigneeId);
        Optional<List<AppUserPermission>> userPermissionsList = appUserPermissionService
                                                               .getRepository().findByAppUser_Id(assignerId);


        for (AppGroup appGroup : appGroupList) {
            // Obtain the grouped role(s) for the current group in the iteration
            Optional<List<AppGroupRole>> appGroupRoleList1 = appGroupRoleService.getRepository().findByAppGroup(appGroup);
            if (!appGroupRoleList1.isPresent()) continue;

            appGroupRoleList.addAll(appGroupRoleList1.get());
        }

        appGroupRoleList = getUserPermissionGroup(userPermissionsList.get(), appGroupRoleList);

        List<CustomGroupRole> customGroupRoleList  = iterateAndBuildUserGroupPermission(appGroupRoleList, appUserPermissionList);


        return Optional.of(customGroupRoleList);

    }

    @Override
    public Optional<CustomGroupRole> saveUserAssignedPermission(AppUserDto appUserDto,
                                                                List<CustomGroupRole> customGroupRoleList,
                                                                CurrentAppUserDto currentAppUserDto)
            throws UserNotFoundException {

        if(appUserDto == null || customGroupRoleList == null) return Optional.empty();

        LOGGER.info("*** About saving Group Permission(s) ***");
        Optional<AppGroupUser> appGroupUser = saveUserGroupPermission(appUserDto, customGroupRoleList, currentAppUserDto);
        if(!appGroupUser.isPresent()) return Optional.empty();
        LOGGER.info("*** Completed saving Group Permission(s) ***");

        //Todo: Perform UserRole persistence here
        LOGGER.info("*** About saving User Permission(s) ***");
        Optional<AppUserPermission> appUserPermission = saveUserPermission(appUserDto, customGroupRoleList, currentAppUserDto);
        if(!appUserPermission.isPresent()) return Optional.empty();
        LOGGER.info("*** Completed saving User Permission(s) ***");

        return Optional.of(CustomGroupRole.builder()
                .appGroupDto(appGroupService.entity2DTO(appGroupUser.get().getAppGroup()))
                .build());
    }

    @Override
    public Optional<List<CustomUserDto>> retrieveCustomUserDtoByFilter(String searchValue) {
        if(searchValue == null) return Optional.empty();

        Optional<List<AppUser>> appUserList = appUserService.getRepository().searchForEntityList(searchValue);
        if((appUserList.get() == null || appUserList.get().isEmpty()) && !appUserList.isPresent())
            return Optional.empty();

        return Optional.of(convertToCustomUserDto(appUserList.get()));
    }

    @Override
    public Optional<List<CustomUserDto>> retrieveCustomUserDtoByFilter(String searchValue, String currentUserId) {
        if(searchValue == null) return Optional.empty();

        Optional<List<AppUser>> appUserList = appUserService.getRepository()
                .searchForEntityList(searchValue, currentUserId);

        if((appUserList.get() == null || appUserList.get().isEmpty()) && !appUserList.isPresent())
            return Optional.empty();

        return Optional.of(convertToCustomUserDto(appUserList.get()));
    }

    @Override
    public boolean checkIfPlatformAdmin(CurrentAppUserDto currentAppUserDto) {
        if(currentAppUserDto == null) return false;

        return (AppConstant.UserType.SYSTEM_USER.equals(currentAppUserDto.getAppUser()
                .getAppUserDetail()
                .getAppUserType().getId()));
    }

    @Override
    public boolean checkIfPlatformAdmin(String userTypeId) {
        return (AppConstant.UserType.SYSTEM_USER.equals(userTypeId));
    }

    @Override
    public List<AppGroupDto> getDefaultAppGroup (final String groupId){

        List<AppGroupDto> retrievedAppGroup = new ArrayList<>();

        LOGGER.info("*** About Retrieving Default App Group {}", groupId);
        Optional<AppGroup> listOptional = appGroupService
                .getRepository().findByAppGroupId(groupId);
        LOGGER.info("Retrieved Default App Group {}", listOptional.get());

        if(listOptional.isPresent())
            retrievedAppGroup.add(appGroupService.entity2DTO(listOptional.get()));

        return retrievedAppGroup;
    }

    @Override
    public Optional<CustomUserDto> retrieveOneAppUserByEmailOrPhone(String uniqueId) {
        if(uniqueId == null || uniqueId.isEmpty()) return Optional.empty();

        Optional<AppUser> appUser;

        try {
            appUser = utilOperationService.verifyEntityExistence(uniqueId, AppConstant.EntityType.USER_EMAIL_OR_PHONE);
        } catch (ModelAlreadyExistException e) {
            LOGGER.error("*** Could not verify User supplied details ***");
            return Optional.empty();
        }

        if(!appUser.isPresent()) return Optional.empty();

        // BUILD CUSTOM USER DTO
        CustomUserDto userDto = convertToCustomUserDto(appUser.get());

        return Optional.of(userDto);
    }



    @Override
    public Optional<CustomUserDto> saveUserProfilePicture(CustomUserDto userDto,
                                                          CurrentAppUserDto currentAppUserDto) throws Exception {
        if(userDto == null || userDto.getAppUserDetail() == null) return Optional.empty();

        AppUserDetail appUserDetail = appUserDetailService.dto2Entity(userDto.getAppUserDetail());
        appUserDetail.setProfilePicture(userDto.getAppUserDetail().getProfilePicture());
        appUserDetail.setStatus(AppConstant.SEEN_ENTITY);

        AppUserDetail aud = appUserDetailService.saveUpdate(appUserDetail, currentAppUserDto);
        if(aud == null) return Optional.empty();
        userDto.setAppUserDetail(appUserDetailService.entity2DTO(aud));

        return Optional.of(userDto);
    }

    @Override
    public List<CustomGroupRole> getSelectedGroupRole(List<CustomGroupRole> customGroupRoleList) {

        List<CustomGroupRole> selectedCustomGroupRoleList = new ArrayList<>();
        if(customGroupRoleList.isEmpty()) return selectedCustomGroupRoleList;

        for(CustomGroupRole cgr : customGroupRoleList)
            if(cgr.isSelected())
                selectedCustomGroupRoleList.add(cgr);

        return selectedCustomGroupRoleList;
    }

    /*************************************************************************************************/
    /*********************************** SUPPORTING METHODS *******************************************/
    /*************************************************************************************************/

    private List<CustomGroupRole> iterateAndBuildUserGroupPermission(List<AppGroupRole> appGroupRoleList,
                                                                     Optional<List<AppUserPermission>> appUserPermissionList){
        List<CustomGroupRole> customGroupRoleList = new ArrayList<>();

        for (AppGroupRole appGroupRole : appGroupRoleList) {
            CustomGroupRole cgr =  CustomGroupRole.builder()
                    .id(appGroupRole.getId())
                    .appGroupDto(appGroupService.entity2DTO(appGroupRole.getAppGroup()))
                    .appRoleDto(appRoleService.entity2DTO(appGroupRole.getAppRole()))
                    .build();

            for(AppUserPermission aup: appUserPermissionList.get())
                if(appGroupRole.getAppRole().getId().equals(aup.getAppRole().getId()))
                    cgr.setSelected(true);

            customGroupRoleList.add(cgr);
        }

        return customGroupRoleList;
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

    private Optional<AppUser> updateUserAccount(AppUser appUser, AppUserDetail appUserDetail,
                                                         AppUserType appUserType, List<AppGroup> appGroupList,
                                                         CurrentAppUserDto currentAppUserDto) throws Exception {

        LOGGER.info("**** Validating the Update User Account parameter entries ****"); // 1. Validate the supplied parameters
        if(appUser == null || appUserDetail == null || appUserType == null ) return Optional.empty();

        LOGGER.info("*** About Updating user ***"); // 2. save the appUser
        AppUser updatedUser = appUserService.saveUpdate(appUser, currentAppUserDto);
        LOGGER.info("*** Finished Updating user ***");

        // 3. Check if the user is successfully saved
        if(updatedUser != null) {
            // Set the User Details with the Updated user information
            appUserDetail.setAppUser(updatedUser);
            appUserDetail.setId(updatedUser.getId());
            appUserDetail.setAppUserType(appUserType);
            appUserDetail.setStatus(AppConstant.SEEN_ENTITY);

            LOGGER.info("*** About Updating the user's details ***\n{} {}", appUserDetail.getFirstName(), appUserDetail.getLastName());
            AppUserDetail userDetail = appUserDetailService.saveUpdate(appUserDetail, currentAppUserDto);
            LOGGER.info("*** Completed Updating the user's details ***");

            if(userDetail == null)
                return Optional.empty();
        }else return Optional.empty();

        return Optional.of(updatedUser);
    }

    private Optional<AppUser> saveNewUserAccountWithGroupPermission(AppUser appUser, AppUserDetail appUserDetail,
                                                          AppUserType appUserType, List<AppGroup> appGroupList,
                                                          CurrentAppUserDto currentAppUserDto) throws Exception {

        LOGGER.info("**** Validating the parameter entries ****"); // 1. Validate the supplied parameters
        if(appUser == null || appUserDetail == null || appUserType == null ||
                appGroupList == null || appGroupList.isEmpty()) return Optional.empty();

        appUser.setManagedBy((currentAppUserDto == null)?
                null:currentAppUserDto.getCurrentUserId());

        LOGGER.info("*** About Creating new user ***"); // 2. save the appUser
        AppUser user = appUserService.saveNew(appUser, currentAppUserDto);
        LOGGER.info("*** Finished Creating new user ***");

        // 3. Check if the user is successfully saved
        if(user != null) {
            // Set the user and user type the user details belong to
            appUserDetail.setAppUser(user);
            appUserDetail.setId(user.getId());
            appUserDetail.setAppUserType(appUserType);
            appUserDetail.setAccountEnabled(true);
            appUserDetail.setAccountNotExpired(true);
            appUserDetail.setCredentialsNotExpired(true);
            appUserDetail.setAccountNotLocked(true);
            appUserDetail.setAccessFailCount((short)5);
            appUserDetail.setStatus(AppConstant.NEW_ENTITY);

            LOGGER.info("*** About Creating the new user's details ***");
            AppUserDetail userDetail = appUserDetailService.saveNew(appUserDetail, currentAppUserDto);
            LOGGER.info("*** Completed Creation of the new user's details ***");

            if(userDetail == null)
                return Optional.empty();

            // 4. assign user to the selected groups
            List<AppGroupUser> appGroupUserList = new ArrayList<>();
            List<CustomGroupRole> customGroupRoles = new ArrayList<>();
            AppUserDto appUserDto = appUserService.entity2DTO(user);

            for(AppGroup ag : appGroupList) {
                Optional<List<AppRole>> appRoles = appGroupRoleService.getRepository().findGroupAssignedRoles(ag);
                AppRole ar = (appRoles.isPresent() && !appRoles.get().isEmpty())?appRoles.get().get(0):null;

                if(ar == null) continue;

                CustomGroupRole customGroupRole = CustomGroupRole.builder()
                        .appRoleDto(appRoleService.entity2DTO(ar))
                        .appGroupDto(appGroupService.entity2DTO(ag))
                        .build();

                customGroupRoles.add(customGroupRole);
            }

            // 5. Save the assigned user group and permission
            LOGGER.info("*** About Assigning new user permission group {} ***",customGroupRoles);
//            List<AppGroupUser> agu = appGroupUserService.saveNew(appGroupUserList, currentAppUserDto);
            Optional<AppGroupUser> agu = saveUserGroupPermission(appUserDto, customGroupRoles, currentAppUserDto);
            LOGGER.info("*** Finished Assigning new user permission group ***");
            if(!agu.isPresent()) return Optional.empty();
            LOGGER.info("*** About Assigning new user permission ***");
            Optional<AppUserPermission> aup = saveUserPermission(appUserDto, customGroupRoles, currentAppUserDto);
            if(!aup.isPresent()) return Optional.empty();
            LOGGER.info("*** Finished Assigning new user permission ***");

        }else return Optional.empty();

        return Optional.of(user);
    }

    private Optional<AppGroupUser> saveUserGroupPermission(AppUserDto appUserDto, List<CustomGroupRole> customGroupRoleList,
                                                 CurrentAppUserDto currentAppUserDto) throws UserNotFoundException {
        Optional<List<AppGroup>> appGroupList = extractAppGroupList(customGroupRoleList);
        LOGGER.info("*** Extracted User Grouped Permissions ***");
        if(!appGroupList.isPresent()) return Optional.empty();

        AppUser appUser = appUserService.dto2Entity(appUserDto);
        List<AppGroupUser> appGroupUserList = new ArrayList<>();

        for(AppGroup ag : appGroupList.get()) {
            appGroupUserList.add(AppGroupUser.builder()
                    .appGroup(ag)
                    .appUser(appUser)
                    .status(AppConstant.NEW_ENTITY)
                    .build());
        }

        // Fetch the previous user group
        Optional<List<AppGroupUser>> appGroupUserList1 = appGroupUserService.getRepository().findByAppUser(appUser);

        try {
            if(appGroupUserList1.isPresent()) appGroupUserService.delete(appGroupUserList1.get());
            LOGGER.info("*** Saving User Group ***");
            List<AppGroupUser> appGroupUsers = appGroupUserService.saveNew(appGroupUserList, currentAppUserDto);
            LOGGER.info("*** Finished Saving User Group ***");
            return (appGroupUsers != null && !appGroupUsers.isEmpty())
                    ?Optional.of(appGroupUsers.get(0)):Optional.empty();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return Optional.empty();
    }

    private Optional<AppUserPermission> saveUserPermission(AppUserDto appUserDto, List<CustomGroupRole> customGroupRoleList,
                                                           CurrentAppUserDto currentAppUserDto) {
        Optional<List<AppRole>> appRoleList = extractAppRoleList(customGroupRoleList);
        LOGGER.info("*** Extracted User Permissions ***");
        if(!appRoleList.isPresent()) return Optional.empty();

        AppUser appUser = appUserService.dto2Entity(appUserDto);
        List<AppUserPermission> appUserPermissionList = new ArrayList<>();

        for(AppRole ag : appRoleList.get()) {
            appUserPermissionList.add(AppUserPermission.builder()
                    .appRole(ag)
                    .appUser(appUser)
                    .status(AppConstant.NEW_ENTITY)
                    .build());
        }

        // Fetch the previous user permission
        Optional<List<AppUserPermission>> appUserPermissionList1 = appUserPermissionService.getRepository()
                .findByAppUser(appUser);

        try {
            if(appUserPermissionList1.isPresent())
                appUserPermissionService.delete(appUserPermissionList1.get());
            LOGGER.info("*** Saving User Permission(s) ***");
            List<AppUserPermission> appUserPermissions = appUserPermissionService.saveNew(appUserPermissionList,
                    currentAppUserDto);
            LOGGER.info("*** Finished Saving User Permission(s) ***");
            return (appUserPermissions != null && !appUserPermissions.isEmpty())
                    ?Optional.of(appUserPermissions.get(0)):Optional.empty();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return Optional.empty();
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

    private void sendUserAccountNotification(String subject, String body, AppUser appUser, String token,
                                             AppConstant.NotificationTemplateType notificationTemplateType) {
        List<String> recipientList = new ArrayList<>();
        Map<String, String> optionalData = new HashMap<>();
        recipientList.add(appUser.getEmail());


        optionalData.put("firstName", body);
        optionalData.put("userName", appUser.getEmail());
        optionalData.put("token", token);

        GenericMailDto genericMailDto = GenericMailDto.builder()
                .countryId(AppConstant.CountryConstant.NIGERIA)
                .emailBody(body)
                .emailRecipients(recipientList)
                .emailSubject(subject)
                .extraObject(optionalData)
                .messageId(UUID.randomUUID().toString())
                .notificationTemplateType(notificationTemplateType)
                .build();

        try {
            notificationService.sendMail(genericMailDto);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private void sendUserAccountSMSNotification(String subject, String body, AppUser appUser, String token,
                                             AppConstant.NotificationTemplateType notificationTemplateType) {
        List<String> recipientList = new ArrayList<>();
        Map<String, String> optionalData = new HashMap<>();
        AppUserDetail appUserDetail = Optional.ofNullable(appUser.getAppUserDetail()).isPresent()?
                appUser.getAppUserDetail():appUserDetailService.findByID(appUser.getId());
        LOGGER.info("appUser {}, appUserDetails {}", appUser, appUserDetail);

        recipientList.add(appUserDetail.getPhoneNumber());
        optionalData.put("token", token);

        GenericSmsDto genericSmsDto
                = GenericSmsDto.builder()
                .messageId(UUID.randomUUID().toString())
                .message(body)
                .messageRecipientNo(recipientList)
                .countryId(AppConstant.CountryConstant.NIGERIA)
                .extraObject(optionalData)
                .build();


        try {
            LOGGER.info("Sending the user credentials via SMS");
            notificationService.sendSms(genericSmsDto);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }


    private ZonedDateTime getDateInDays(int days) {
        ZonedDateTime today = ZonedDateTime.now();
        today.plusDays(days);

        return today;
    }
}
