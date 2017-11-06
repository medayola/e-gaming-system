package com.cwg.egaming.service.dto;


import com.cwg.egaming.domain.dto.AppGroupDto;
import com.cwg.egaming.domain.dto.AppUserDetailDto;
import com.cwg.egaming.domain.dto.AppUserDto;
import com.cwg.egaming.domain.dto.AppUserTypeDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 5/18/17
 */

@Data
@Builder
@AllArgsConstructor
public class CustomUserDto implements Serializable{

    private String id;
    private AppUserDto appUser;
    private AppUserDetailDto appUserDetail;
    private AppUserTypeDto selectedAppUserType;
    private List<AppGroupDto> selectedAppGroupList;

    public CustomUserDto() {
    }

    @Override
    public String toString() {
        return "CustomUserDto{" +
                "appUser=" + appUser.getId() +
                ", appUserDetail=" + appUserDetail.getId() +
                ", selectedAppUserType=" + selectedAppUserType.getId() +
                ", selectedAppGroupList=" + selectedAppGroupList.size() +
                '}';
    }
}
