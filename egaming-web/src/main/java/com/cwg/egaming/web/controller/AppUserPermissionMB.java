package com.cwg.egaming.web.controller;

import com.cwg.egaming.domain.util.EncDec;
import com.cwg.egaming.service.custom.UserOperationService;
import com.cwg.egaming.service.dto.CustomGroupRole;
import com.cwg.egaming.service.dto.CustomUserDto;
import com.cwg.egaming.web.util.BaseBackingBean;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 6/11/17
 */
@Component
@Scope("view")
public class AppUserPermissionMB extends BaseBackingBean implements Serializable {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(AppUserMB.class);
    private  static final String ENTITY_URL = "/app/account/user";

    //formatter: on
    @Autowired
    UserOperationService userOperationService;
    //formatter: off

    @Getter@Setter private CustomUserDto customUserDto;

    @Getter@Setter private CustomGroupRole customGroupRole;
    @Getter@Setter private CustomGroupRole selectedCustomGroupRole;
    @Getter@Setter private List<CustomGroupRole> customGroupRoleList;
    @Getter@Setter private List<CustomGroupRole> selectedCustomGroupRoleList;

    @Getter@Setter private String appUserId;

    /***************************************************
     * Page Initialization Activity
     **************************************************/


    public void initUserPermission(String fromPage){
        if(userOperationService != null) {
            Optional<CustomUserDto> customUserDtoOptional = userOperationService.retrieveOneAppUser(
              CustomUserDto.builder().id(EncDec.INSTANCE.decodeAndDecrypt(appUserId)).build());

            if(!customUserDtoOptional.isPresent()) {
                addErrorMessage(" This service is not available as at this time!");
                redirect(ENTITY_URL + fromPage);
                return;
            }

            customUserDto = customUserDtoOptional.get();
            selectedCustomGroupRoleList = new ArrayList<>();

            Optional<List<CustomGroupRole>> groupRoles =
                    (userOperationService.checkIfPlatformAdmin(getCurrentAppUserDto()))?
                        userOperationService.retrieveAllAppGroupPermission(customUserDto.getId())
                            :userOperationService.retrieveAppGroupPermissionByUserId(
                                    getCurrentAppUserDto().getCurrentUserId(), customUserDto.getId());

            customGroupRoleList = (groupRoles.isPresent())?groupRoles.get():new ArrayList<>();
            // Extract the selected permissions
            selectedCustomGroupRoleList = userOperationService.getSelectedGroupRole(customGroupRoleList);
        }
    }

    public void saveUserPermission(final String returnPage) {
        try {
            if(userOperationService == null) {
                addErrorMessage("The User Permission Service is not available!");
                return;
            }

            LOGGER.info("About Assigning {} roles to the user", selectedCustomGroupRoleList.size());
            Optional<CustomGroupRole> entity = userOperationService.saveUserAssignedPermission(
                    customUserDto.getAppUser(),selectedCustomGroupRoleList, getCurrentAppUserDto());
            LOGGER.info("Finished Assigning {} roles to the user", selectedCustomGroupRoleList.size());

            if(entity.isPresent()) {
                addInfoMessage("The User " + customUserDto.getAppUserDetail().getFirstName() + " " +
                        customUserDto.getAppUserDetail().getLastName() + ", was assigned " +
                        selectedCustomGroupRoleList.size() + " Permission(s)");
                redirect(returnPage);
            }else
                addErrorMessage("The User Permission Service is currently unAvailable! ");

        }catch (Exception ex) {
            LOGGER.error("User could not be Assigned Permissions at the this time!\nCause: {}",
                    ex.getLocalizedMessage());
            addErrorMessage("The User could not be Assigned Permissions at the this time!");
        }
    }

    public void addRemovePermission(CustomGroupRole customGroupRole) {
        if(customGroupRole.isSelected())
            selectedCustomGroupRoleList.add(customGroupRole);
        else if(!customGroupRole.isSelected())
            selectedCustomGroupRoleList.remove(customGroupRole);

        LOGGER.info("Is Selected? {}", customGroupRole.isSelected());
        LOGGER.info("Selected Permission? {}", selectedCustomGroupRoleList.size());
    }
}
