package com.cwg.egaming.web.controller;

import com.cwg.egaming.service.custom.UserOperationService;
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
import java.util.Optional;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 6/21/17
 */
@Component
@Scope("view")
public class AccountManagementMB extends BaseBackingBean implements Serializable {
    private  static  final Logger LOGGER = LoggerFactory.getLogger(AccountManagementMB.class);

    private UserOperationService userOperationService;

    @Autowired
    public AccountManagementMB(UserOperationService userOperationService) {
        this.userOperationService = userOperationService;
    }

    @Getter@Setter private CustomUserDto customUserDto;
    @Getter@Setter private String userTokenId;
    @Getter@Setter private String strPassword;
    //=====================================================//

    public void initActivationToken() {

        try{
            if(userTokenId == null || userTokenId.isEmpty()) {redirect("/"); return;}
            // Fetch the User using the given token
            LOGGER.info("Fetching User Token {}", userTokenId);
            Optional<CustomUserDto> userDto = userOperationService.retrieveAppUserByActivationToken(userTokenId);
            LOGGER.info("Done Fetching User Token {}", userTokenId);
            if(!userDto.isPresent()) {redirect("/"); return;}
            customUserDto = userDto.get();
            strPassword = "";

        }catch (IndexOutOfBoundsException ex) {
            LOGGER.error(ex.getMessage());
            redirect("/");
        }catch (Exception ex) {
            addErrorMessage(ex.getMessage());
            LOGGER.error(ex.getMessage());
            redirect("/");
        }
    }

    public void saveUserActivation() {
            try {
                if(userOperationService != null && this.customUserDto.getAppUser() != null ) {
                    // Update the password field in the UserDto
                    customUserDto.getAppUser().setPassword(strPassword);

                    // Save New AppUser Record
                    LOGGER.info("*** Requesting for User Activation for the User ****{} ",
                            this.customUserDto.getAppUser().getEmail());
                    Optional<CustomUserDto> entity = userOperationService.modifyUser(
                            this.customUserDto, getCurrentAppUserDTO());
                    LOGGER.info("*** Completed the User Activation for {} ****", customUserDto.getAppUser().getEmail());

                    if (entity.isPresent()) {
                        addInfoMessage("Please Login with the new credentials!");
                        redirect(LOGIN_URL);
                    }
                }else redirect("/");
            } catch (Exception e) {
                e.printStackTrace();
                addErrorMessage("Please Check the details you have supplied!");
            }
        }

}
