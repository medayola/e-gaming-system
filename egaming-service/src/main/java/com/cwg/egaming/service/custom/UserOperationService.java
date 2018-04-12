package com.cwg.egaming.service.custom;

import com.cwg.egaming.domain.AppGroup;
import com.cwg.egaming.domain.AppGroupRole;
import com.cwg.egaming.domain.AppRole;
import com.cwg.egaming.domain.AppUser;
import com.cwg.egaming.domain.dto.AppGroupDto;
import com.cwg.egaming.domain.dto.AppUserDto;
import com.cwg.egaming.domain.dto.AppUserTypeDto;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.dto.CustomGroupRole;
import com.cwg.egaming.service.dto.CustomUserDto;
import com.cwg.egaming.service.exception.InvalidTokenException;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;
import com.cwg.egaming.service.exception.UserNotFoundException;

import java.util.List;
import java.util.Optional;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 5/18/17
 */
public interface UserOperationService {

    /********************** AppUser Services **********************/
    Optional<CustomUserDto> createNewUser(CustomUserDto customUserDto, CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<CustomUserDto> modifyUser(CustomUserDto customUserDto, CurrentAppUserDto currentAppUserDto)
            throws UserNotFoundException;

    Optional<AppUser> createQuickUser(CustomUserDto customUserDto, CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<CustomUserDto> retrieveOneAppUser(CustomUserDto customUserDto);

    Optional<CustomUserDto> retrieveOneAppUserByUserDetails(CustomUserDto customUserDto);

    Optional<CustomUserDto> retrieveOneAppUserByEmailOrPhone(String uniqueId);

    Optional<List<CustomUserDto>> retrieveAllAppUser();

    Optional<CustomUserDto> retrieveAppUserByActivationToken(String token) throws InvalidTokenException;

    Optional<List<CustomUserDto>> retrieveAppUserById(String currentUserId);


    /***************** AppGroup Services ***********************/
    List<AppGroupDto> getDefaultAppGroup(String groupId);

    Optional<AppGroupRole> saveGroupAssignedPermission(AppGroup appGroup, List<AppRole> appRoleList,
                                                       CurrentAppUserDto currentAppUserDto) throws Exception;

    /***************** AppUserType Services *******************/
    Optional<List<AppUserTypeDto>> retrieveAllAppUserType();

    Optional<AppUserTypeDto> retrieveOneAppUserType(String appUserTypeId);

    Optional<AppUserTypeDto> retrieveAppUserTypeById(String userTypeId);

    Optional<List<AppUserTypeDto>> searchForAppUserType(String searchValue);

    Optional<AppUserTypeDto> createUserType(AppUserTypeDto appUserTypeDto, CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<AppUserTypeDto> modifyUserType(AppUserTypeDto appUserTypeDto, CurrentAppUserDto currentAppUserDto)
            throws UserNotFoundException;

    Optional<AppUserTypeDto> deleteUserType(AppUserTypeDto appUserTypeDto)
            throws UserNotFoundException;

    /**************** AppGroupPermissions and User Permissions ******************/
    Optional<List<CustomGroupRole>> retrieveAllAppGroupPermission(String assigneeId);

    Optional<List<CustomGroupRole>> retrieveAppGroupPermissionByUserId(String assignerId, String assigneeId);

    Optional<CustomGroupRole> saveUserAssignedPermission(AppUserDto appUserDto,
                                                         List<CustomGroupRole> customGroupRoleList,
                                                         CurrentAppUserDto currentAppUserDto)
            throws UserNotFoundException;

    /*********************** Search Criteria/Filter Services ********************/
    Optional<List<CustomUserDto>> retrieveCustomUserDtoByFilter(String searchValue);

    Optional<List<CustomUserDto>> retrieveCustomUserDtoByFilter(String searchValue, String currentUserId);

    boolean checkIfPlatformAdmin(CurrentAppUserDto currentAppUserDto);

    boolean checkIfPlatformAdmin(String userTypeId);

   // boolean checkUserExistence(String email, String phone);

    Optional<CustomUserDto> saveUserProfilePicture(CustomUserDto userDto,
                                                   CurrentAppUserDto currentAppUserDto) throws Exception;

    List<CustomGroupRole> getSelectedGroupRole(List<CustomGroupRole> customGroupRoleList);



}
