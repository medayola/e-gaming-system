package com.cwg.egaming.service.config.util;


import com.cwg.egaming.domain.AppUser;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import org.springframework.security.core.authority.AuthorityUtils;

/**
 * @Author Josiah Adetayo
 * @Email j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created March 3/16/2017 7:13 PM
 */
public class CurrentUserDtoConverter {

    public static CurrentAppUserDto convert(final AppUser appUser) {
        CurrentAppUserDto currentAppUserDto = new CurrentAppUserDto(appUser.getEmail(),appUser.getPassword(),
                AuthorityUtils.NO_AUTHORITIES, appUser.getId());

        currentAppUserDto.setAppUser(appUser);
        return currentAppUserDto;
    }

    /*public static CurrentAppUserDto convert(final Agent agent) {
        return CurrentUserDtoConverter.convert(agent.getAppUser());
    }
*/


}
