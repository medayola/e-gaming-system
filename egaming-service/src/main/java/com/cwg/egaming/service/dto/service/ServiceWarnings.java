package com.cwg.egaming.service.dto.service;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 22, 2016  22:10 PM
 * -------------------------------------------------------------
 */
@Data
public class ServiceWarnings {

    private int warningCount;
    private List<ServiceWarning> serviceWarningList = new ArrayList<>();

    public ServiceWarnings() {
    }

    public ServiceWarnings(int warningCount, List<ServiceWarning> serviceWarningList) {
        this.warningCount = warningCount;
        this.serviceWarningList = serviceWarningList;
    }
}
