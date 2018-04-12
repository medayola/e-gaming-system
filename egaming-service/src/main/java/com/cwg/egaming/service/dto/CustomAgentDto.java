package com.cwg.egaming.service.dto;


import com.cwg.egaming.domain.dto.AgentTypeDto;
import com.cwg.egaming.domain.dto.AppUserDto;
import com.cwg.egaming.domain.dto.CompanyTypeDto;
import com.cwg.egaming.domain.dto.PreAgentRegDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
public class CustomAgentDto implements Serializable {

    private PreAgentRegDto preAgentRegDto;
    private CompanyTypeDto companyTypeDto;
    private AgentTypeDto agentTypeDto;
    private AppUserDto appUserDto;

    public CustomAgentDto() {
    }

    @Override
    public String toString() {
        return "CustomAgentDto{" +
                "preAgentRegDto=" + preAgentRegDto +
                ", companyTypeDto=" + companyTypeDto +
                ", agentTypeDto=" + agentTypeDto +
                ", appUserDto=" + appUserDto +
                '}';
    }
}
