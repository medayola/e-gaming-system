package com.cwg.egaming.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * @Author Josiah Adetayo
 * @Email j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created February 2/1/2017 10:26 PM
 */
@Data
@Builder
@AllArgsConstructor
public class DashboardDto implements java.io.Serializable {

    private static final long serialVersionUID = 2189823395849040676L;

    private long totalRegistrations;
    private long totalPendingRegistrations;
    private double totalApprovedRegistrations;
    private long totalDeclinedRegistrations;

    public DashboardDto() {
    }

    @Override
    public String toString() {
        return "DashboardDto{" +
                "totalRegistrations=" + totalRegistrations +
                ", totalPendingRegistrations=" + totalPendingRegistrations +
                ", totalApprovedRegistrations=" + totalApprovedRegistrations +
                ", totalDeclinedRegistrations=" + totalDeclinedRegistrations +
                '}';
    }
}
