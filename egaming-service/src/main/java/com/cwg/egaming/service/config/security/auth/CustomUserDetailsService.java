package com.cwg.egaming.service.config.security.auth;


import com.cwg.egaming.domain.*;
import com.cwg.egaming.domain.util.ID;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.gen.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.time.ZonedDateTime;
import java.util.*;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: July 7/29/2016 8:33 PM
 */
@Service("xCustomUserDetailsService")
public class CustomUserDetailsService implements UserDetailsService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CustomUserDetailsService.class.getName());

    // Inject the Required Services
    @Autowired
    private AppGroupRoleService appGroupRoleService;
    @Autowired
    private AppRoleService appRoleService;
    @Autowired
    private AppGroupUserService appGroupUserService;
    @Autowired
    private AppUserPermissionService appUserPermissionService;
    @Autowired
    private AppUserService appUserService;
    @Autowired
    private AppUserDetailService appUserDetailService;
    @Autowired
    private AppUserLoginHistoryService appUserLoginHistoryService;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private HttpServletRequest httpServletRequest;


    @Override
    public UserDetails loadUserByUsername(String userName) throws UsernameNotFoundException {
        LOGGER.info("Finding User with the username ...: {} ", userName);
        UserDetails user = loadUsersByUsername(userName);

        LOGGER.info("UserDetails user = loadUsersByUsername(userName)");

        if (user == null) {
            LOGGER.info("Query returned no results for user '" + userName + "'");
            throw new UsernameNotFoundException("Username not found");
        }

        Optional<AppUser> foundUser = appUserService.getRepository().findByEmailOrPhoneNumber(userName);
        if(!foundUser.isPresent()) throw new UsernameNotFoundException("User not found");

        Set<GrantedAuthority> dbAuthsSet = new HashSet<>();

        // Load the Roles/Permissions for the Found Users
        //dbAuthsSet.addAll(loadGroupAuthorities(foundUser.getId()));
        dbAuthsSet.addAll(loadAuthorities(foundUser.get().getId()));
        List<GrantedAuthority> dbAuths = new ArrayList<>(dbAuthsSet);

        if (dbAuths.isEmpty()) {
            LOGGER.info("The User '" + userName + "' has no authorities/permissions!'");
//            throw new UsernameNotFoundException("User " + userName + " has no Granted Permission(s)");
            throw new UsernameNotFoundException("User " + userName + "'s login failed");
        }

        LOGGER.info("Successful authentication for the user {}", userName);
        return createUserDetails(user, dbAuths);
    }

    /**
     * Creates the Desired UserDetails, from a successful retrieved User
     * and it's granted authorities
     * @param userFromUserQuery
     * @param combinedAuthorities
     * @return
     */
    protected UserDetails createUserDetails(UserDetails userFromUserQuery, List<GrantedAuthority> combinedAuthorities) {
        String fetchedUsername = userFromUserQuery.getUsername();

        return new User(
                fetchedUsername,
                userFromUserQuery.getPassword(),
                userFromUserQuery.isEnabled(),
                userFromUserQuery.isAccountNonExpired(),
                userFromUserQuery.isCredentialsNonExpired(),
                userFromUserQuery.isAccountNonLocked(),
                combinedAuthorities);
    }


    /**
     * Executes the SQL <tt>usersByUsernameQuery</tt> and returns a list of UserDetails objects.
     * There should normally only be one matching user.
     */
    protected UserDetails loadUsersByUsername(String userName) {

        try{

            LOGGER.info("Load User with the user name {}", userName);

            if(appUserService == null){

                LOGGER.error("app User service is null");
            }
            Optional<AppUser> user = appUserService.getRepository().findByEmailOrPhoneNumber(userName);

            if (user.isPresent()) {

                LOGGER.info("The user with the username {} was found", userName);

                Optional<AppUserDetail> appUserDetailOptional = appUserDetailService.getRepository().findByUserId(user.get().getId());

                if(appUserDetailOptional.isPresent()){
                    AppUserDetail appUserDetail = appUserDetailOptional.get();
                    LOGGER.info("The AppUserDetail was found for the user with the  username {}", userName);

                    User u = new User(
                            user.get().getEmail(),
                            user.get().getPassword(),
                            appUserDetail.getAccountEnabled(),
                            appUserDetail.getAccountNotExpired(),
                            appUserDetail.getCredentialsNotExpired(),
                            appUserDetail.getAccountNotLocked(),
                            AuthorityUtils.NO_AUTHORITIES);

                    return u;

                }

                LOGGER.info(" NO user details was found for the user with the username {}", userName);
            }

            LOGGER.info("NO user with the username {} was found!", userName);
            return null;

        }catch (Exception e){

            e.printStackTrace();
            return null;
        }

    }

    /**
     * Retrieve the Permission(s)/Role(s) the user is authorized for
     * @param userId
     * @return
     */
    public List<GrantedAuthority> loadGroupAuthorities(String userId) {

        List<GrantedAuthority> grantAuthList = new ArrayList<>();
        List<AppGroup> memberGroupList = appGroupUserService.getRepository().findUserAssignedGroups(userId);
        //Optional<List<AppRole>> appRoleList = appUserPermissionService.getRepository().findAppRoleByAppUserWithId(userId);

        for (AppGroup group : memberGroupList) {
            grantAuthList.addAll(findRolesAttachedToGroup(group.getId()));
        }
        return grantAuthList;
    }

    /**
     * Retrieve the Permissions/Roles the attached to the Group
     * @param groupId
     * @return
     */
    private List<GrantedAuthority> findRolesAttachedToGroup(final String groupId) {
        List<GrantedAuthority> grantAuthList = new ArrayList<>();
        List<AppRole> roleList = appGroupRoleService.getRepository().findGroupAssignedRoles(groupId);

        for (AppRole role : roleList) {
            grantAuthList.add(new SimpleGrantedAuthority(role.getName()));
        }
        return grantAuthList;
    }

    /**
     * Retrieve the Permission(s)/Role(s) the user is authorized for
     * @param userId
     * @return
     */
    public List<GrantedAuthority> loadAuthorities(String userId) {

        List<GrantedAuthority> grantAuthList = new ArrayList<>();
        Optional<List<AppRole>> appRoleList = appUserPermissionService.getRepository().findAppRoleByAppUser_Id(userId);
        for (AppRole role : appRoleList.get()) {
            grantAuthList.add(new SimpleGrantedAuthority(role.getName()));
        }

        return grantAuthList;
    }

    /**
     * Perform the user authentication, and store the user login activity
     * @param username
     * @param password
     * @return
     */
    public UsernamePasswordAuthenticationToken doAuthentication(String username, String password){
        UserDetails applicationUser = loadUserByUsername(username);
        // Create and set the date and auto generated Id for the AppUserLoginHistory Object
        AppUserLoginHistory currentUserLoginHistory = new AppUserLoginHistory();
        currentUserLoginHistory.setLoginTime(ZonedDateTime.now());
        currentUserLoginHistory.setId(ID.generateUUIDString());
        // Set the UserAgent from which the server was accessed
        String userAgent = httpServletRequest.getHeader("User-Agent");
        currentUserLoginHistory.setOperatingSystem(userAgent);
        // Obtain the session for the current User
        String requestedSessionId = httpServletRequest.getRequestedSessionId();

        com.google.common.base.Optional<String> imei = com.google.common.base.Optional
                .fromNullable(httpServletRequest.getHeader("X-Auth-IMEI"));

        if(imei.isPresent()){
            LOGGER.info(" **************** imei - {}"+imei);//as this is an api call
            currentUserLoginHistory.setApplication("Mobile");
            currentUserLoginHistory.setLoginType("Mobile application");
        }else{
            LOGGER.info(" **************** this is a web request-");//as this is an api call
            currentUserLoginHistory.setApplication("Web");
            currentUserLoginHistory.setApplication("");

            currentUserLoginHistory.setLoginType("Web application");
            currentUserLoginHistory.setRemoteAddress(httpServletRequest.getRemoteAddr());

            String loginUrl = (httpServletRequest.getRequestURL() != null) ? httpServletRequest.getRequestURL().toString() : "";
            currentUserLoginHistory.setLoginUrl(loginUrl);

        }
        // Please set the session Id here
        currentUserLoginHistory.setSessionId(requestedSessionId);

        Optional<AppUser> appUser = appUserService.getRepository().findByEmailOrPhoneNumber(username);

        // Check if it passes the security UserDetails object retrieval
        if (applicationUser != null) {
            try {
                LOGGER.info("applicationUser was found");
                if (!applicationUser.isAccountNonExpired()) {
                    throw new BadCredentialsException("This user has been locked out as the account is expired. " +
                            "Please contact the administrator");
                }
                LOGGER.info("...\npassword {},  applicationUser.getPassword() .... {}\n ", password, applicationUser.getPassword());
                if (!passwordEncoder.matches(password, applicationUser.getPassword())) {

                    LOGGER.info("The Password validation FAILED! Wrong password supplied", applicationUser);
                    throw new BadCredentialsException("Invalid user name or password");
                } else {

                    if (applicationUser.getAuthorities().size() == 0) {
                        LOGGER.info("User with email '{}' has no authorities and will be treated as 'not found'", username);
                        throw new UsernameNotFoundException("User with email '{" + username + "}' has no permissions");
                    }
                    LOGGER.info("User authentication passed all checks, updating his failedCount to nought\n");

                    User user = (User) applicationUser;
                    AppUserDetail appUserDetails = appUser.get().getAppUserDetail();

                    List<GrantedAuthority> grantedAuthorities = loadAuthorities(appUser.get().getId());
//                    List<GrantedAuthority> grantedAuthorities = loadGroupAuthorities(appUser.getId());

                    AppGroup appGroup = appGroupUserService.getRepository().findUserAssignedGroups(appUser.get().getId()).get(0);

                    boolean imeiChanged = true;
                    if(imei.isPresent()){
                        String imeiFromMobile = imei.get();
                        //check with the user-id if this is the same imei the user last logged in with....
                        List<AppUserLoginHistory> userLoginHistory = appUserLoginHistoryService
                                .getRepository()
                                .findAppUserLoginHistoryByUserId(appUser.get().getId());

                        AppUserLoginHistory loginHistory = null;
                        if (!userLoginHistory.isEmpty()) {
                            loginHistory = userLoginHistory.get(0);
                            System.err.println("------------------ "+loginHistory);
                        }else {
                            imeiChanged=false;
                            LOGGER.info("No Previous User Login History");
                        }
                    }

                    currentUserLoginHistory.setLoginStatus("User with {" + username + "} logged in successfully ");
                    currentUserLoginHistory.setAppUser(appUser.get());
                    currentUserLoginHistory.setLoginSuccessful(true);
                    currentUserLoginHistory.setBrowser(userAgent);

                    // Build the Details for the currently authenticated User
                    CurrentAppUserDto currentAppUserDto = new CurrentAppUserDto(
                            username,
                            user.getPassword(),
                            user.isEnabled(),
                            user.isAccountNonExpired(),
                            user.isCredentialsNonExpired(),
                            user.isAccountNonLocked(),
                            grantedAuthorities,
                            appUser.get(),
                            appUserDetails.getFirstName(),
                            appUserDetails.getLastName(),
                            appUserDetails.getOtherName(),
                            appUserDetails.getProfilePicture(),
                            appGroup.getId(),
                            appGroup.getName(),
                            imeiChanged,
                            requestedSessionId, appUser.get().getId());

                    // Persist the current user login history
                    appUserLoginHistoryService.saveNew(currentUserLoginHistory, currentAppUserDto);

                    LOGGER.info("It was fun authenticating this user!");
                    return new UsernamePasswordAuthenticationToken(currentAppUserDto,
                            password, grantedAuthorities);
                }
            }
            catch (BadCredentialsException e) {
                e.printStackTrace();
                currentUserLoginHistory.setLoginStatus("The user {" + username + "} could not log in successfully ");
                currentUserLoginHistory.setAppUser(appUser.get());
                currentUserLoginHistory.setLoginSuccessful(false);
                currentUserLoginHistory.setBrowser(userAgent);
                appUserLoginHistoryService.getRepository().save(getDefaultUser(currentUserLoginHistory));

                throw new BadCredentialsException("Invalid User name or Password");
            }
            catch (Exception e) {
                e.printStackTrace();
                currentUserLoginHistory.setLoginStatus("The user {" + username + "} could not log in successfully ");
                currentUserLoginHistory.setAppUser(appUser.get());
                currentUserLoginHistory.setLoginSuccessful(false);
                currentUserLoginHistory.setBrowser(userAgent);
                appUserLoginHistoryService.getRepository().save(getDefaultUser(currentUserLoginHistory));

                throw new BadCredentialsException("No user details record found for this user " + username);
            }
        } else {
            LOGGER.debug("Authenticating user with email= {}", username.replaceFirst("@.*", "@***"));
            currentUserLoginHistory.setLoginStatus("The user {" + username + "} could not log successfully ");
            currentUserLoginHistory.setAppUser(appUser.get());
            currentUserLoginHistory.setLoginSuccessful(false);
            currentUserLoginHistory.setBrowser(userAgent);
            appUserLoginHistoryService.getRepository().save(getDefaultUser(currentUserLoginHistory));

            throw new BadCredentialsException("Invalid username or password");

        }
    }

    private AppUserLoginHistory getDefaultUser(AppUserLoginHistory enhanceAppUserLogin){

        enhanceAppUserLogin.setCreatedBy("SYSTEM");
        return enhanceAppUserLogin;
    }
}
