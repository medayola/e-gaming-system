package com.cwg.egaming.service.dto;

import com.cwg.egaming.domain.dto.AppGroupDto;
import com.cwg.egaming.domain.dto.AppRoleDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 6/11/17
 */
@Data
@Builder
@AllArgsConstructor
public class CustomGroupRole implements Serializable {

    private String id;
    private AppGroupDto appGroupDto;
    private AppRoleDto appRoleDto;
    private List<AppRoleDto> appRoleDtoList;
    private boolean selected;

    public CustomGroupRole() {}

    @Override
    public String toString() {
        return "CustomGroupRole{" +
                "id='" + id + '\'' +
                ", appGroupDto=" + appGroupDto +
                ", appRoleDto=" + appRoleDto +
                ", appRoleDtoList=" + appRoleDtoList +
                ", selected=" + selected +
                '}';
    }
}
