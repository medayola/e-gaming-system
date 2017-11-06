package com.cwg.egaming.service.config;


import com.cwg.egaming.domain.AppUser;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.security.core.GrantedAuthority;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @author .: Clement Nosariemen Ojo
 * @email ..: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @created : Aug 22, 2015 6:53 PM
 */
public class CurrentAppUserDto extends org.springframework.security.core.userdetails.User
        implements Serializable {


    private static final long serialVersionUID = 2124833783999548311L;

    @JsonIgnore
    private AppUser appUser;
    private String firstname;
    private String lastname;
    private String othername;
    private String profilePicture;
    private String customSessionId;

    private String groupId;
    private String groupName;

    private boolean imeiChanged;

    private String currentUserId;



    /**
     * this is used by Test Classes only
     * @param username
     * @param password
     * @param enabled
     * @param accountNonExpired
     * @param credentialsNonExpired
     * @param accountNonLocked
     * @param authorities
     * @param firstName
     * @param lastName
     * @param otherName
     * @param groupId
     * @param groupName
     * @param imei
     * @param imeiChanged
     * @param customSessionId
     * @param currentUserId
     * @param twoLetterCountryCode
     * @param phoneNumber
     * @param internationalPhoneNumberWithDialingCodeList
     * @param locale
     * @param appUser
     */
    public CurrentAppUserDto(String username, String password,
                             boolean enabled, boolean accountNonExpired, boolean credentialsNonExpired, boolean accountNonLocked, Collection<? extends GrantedAuthority> authorities,
                             String firstName, String lastName, String otherName, String groupId, String groupName, String imei, boolean imeiChanged, String customSessionId, String currentUserId, String twoLetterCountryCode, String phoneNumber, List<String> internationalPhoneNumberWithDialingCodeList, String locale, AppUser appUser) {
        super(username, password, authorities);
        this.appUser = appUser;
    }

    public CurrentAppUserDto(String username, String password,
                             boolean enabled, boolean accountNonExpired,
                             boolean credentialsNonExpired, boolean accountNonLocked,
                             Collection<? extends GrantedAuthority> authorities,
                             AppUser userId, String firstname, String lastname,
                             String othername, String groupId, String groupName,
                             boolean imeiChanged,
                             String customSessionId, String currentUserId) {
        super(username,
                password,
                enabled,
                accountNonExpired,
                credentialsNonExpired,
                accountNonLocked,
                authorities);

        this.appUser = userId;
        this.firstname = firstname;
        this.lastname = lastname;
        this.othername = othername;
        this.groupId = groupId;
        this.groupName = groupName;
        this.imeiChanged = imeiChanged;
        this.customSessionId = customSessionId;
        this.currentUserId = currentUserId;
    }

    public CurrentAppUserDto(String username, String password,
                             boolean enabled, boolean accountNonExpired,
                             boolean credentialsNonExpired, boolean accountNonLocked,
                             Collection<? extends GrantedAuthority> authorities,
                             AppUser userId, String firstname, String lastname,
                             String othername, String profilePicture, String groupId, String groupName,
                             boolean imeiChanged,
                             String customSessionId, String currentUserId) {
        super(username,
                password,
                enabled,
                accountNonExpired,
                credentialsNonExpired,
                accountNonLocked,
                authorities);

        this.appUser = userId;
        this.firstname = firstname;
        this.lastname = lastname;
        this.othername = othername;
        this.groupId = groupId;
        this.groupName = groupName;
        this.imeiChanged = imeiChanged;
        this.customSessionId = customSessionId;
        this.currentUserId = currentUserId;
        this.profilePicture = profilePicture;
    }



    public CurrentAppUserDto(String username, String password,
                             Collection<? extends GrantedAuthority> authorities,
                             String currentUserId){
        super(username, password, authorities);
        this.currentUserId = currentUserId;

    }

    public AppUser getAppUser() {
        return appUser;
    }

    public void setAppUser(AppUser appUser) {
        this.appUser = appUser;
    }


    public String getFirstname() {
        return firstname;
    }

    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    public String getOthername() {
        return othername;
    }

    public void setOthername(String othername) {
        this.othername = othername;
    }

    public String getCustomSessionId() {
        return customSessionId;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public boolean isImeiChanged() {
        return imeiChanged;
    }

    public void setImeiChanged(boolean imeiChanged) {
        this.imeiChanged = imeiChanged;
    }

    public void setCustomSessionId(String customSessionId) {
        this.customSessionId = customSessionId;
    }


    public String getCurrentUserId() {
        if(currentUserId==null){
            return appUser.getId();
        }
        return currentUserId;
    }

    public void setCurrentUserId(String currentUserId) {
        this.currentUserId = currentUserId;
    }

    /**
     * this causes the session -- hibernate no session proxy error
     *
     * @return
     */
    @Override
    public String toString() {
        return "CurrentAppUserDto{" +
                "appUser=" + appUser.getId() +
                ", firstname='" + firstname + '\'' +
                ", lastname='" + lastname + '\'' +
                ", othername='" + othername + '\'' +
                ", customSessionId='" + customSessionId + '\'' +
                ", groupId='" + groupId + '\'' +
                ", groupName='" + groupName + '\'' +
                ", imeiChanged='" + imeiChanged + '\'' +
                '}';
    }

    public String getProfilePicture() {
        return profilePicture;
    }

    public void setProfilePicture(String profilePicture) {
        this.profilePicture = profilePicture;
    }
}
