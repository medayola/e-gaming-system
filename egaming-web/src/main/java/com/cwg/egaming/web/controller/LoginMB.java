package com.cwg.egaming.web.controller;


import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.custom.UtilOperationService;
import com.cwg.egaming.web.util.BaseBackingBean;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.io.Serializable;

/**
 * @Author Josiah Adetayo
 * @Email j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created January 1/9/2017 1:02 AM
 */
@Component
@Scope("view")
public class LoginMB extends BaseBackingBean implements Serializable {
    private static final Logger LOGGER = LoggerFactory.getLogger(LoginMB.class);

    // Inject the AuthenticationManager
    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private UtilOperationService utilOperationService;

    @Autowired private UtilOperationService utilOperationService;


    @Getter
    @Setter
    private String username;
    @Getter
    @Setter
    private String password;
    @Getter
    @Setter
    private String loginError;
    // Store the User Group Name
    private String groupName;
    @Getter@Setter private boolean authenticated = false;

    public void login() {
        Authentication auth;
        CurrentAppUserDto cauDto;
        String appUserTypeId;

        try{
            // Request for Authentication
            Authentication request = new UsernamePasswordAuthenticationToken(username, password);
            // Delegates to the CustomAuthenticationProvider @see WebAppAuthenticationProvider
            auth = authenticationManager.authenticate(request);
            // Get the user Principal and convert to the Current authenticated user
            cauDto = (CurrentAppUserDto) auth.getPrincipal();
            // Get the Group Name from the Current User Object
            groupName = (cauDto != null)?cauDto.getGroupName():"No Group";

            appUserTypeId = cauDto.getAppUser().getAppUserDetail().getAppUserType().getId();

        }catch(AuthenticationException ae ){
            LOGGER.error("User Authentication Failed {}", ae.getMessage());
            if(ae.getMessage() != null){
                loginError = ae.getMessage();
            }
            //redirect("/?status=error");
            return;
        }
        SecurityContextHolder.getContext().setAuthentication(auth);
        LOGGER.info("User {} was Successfully Authenticated and is the Group {} and others", username, groupName);

//        redirect("/welcome");
        redirect(utilOperationService.getHomePageUrl(appUserTypeId));
    }

}
