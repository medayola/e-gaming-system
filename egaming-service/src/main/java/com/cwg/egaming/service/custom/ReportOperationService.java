package com.cwg.egaming.service.custom;

import java.util.Map;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Date: 4/1/18
 */
public interface ReportOperationService {

    Map<String, Integer> getStakeholderRegistrationCount();

    Map<String, Integer> getIssuedLicenseCount();

    Map<String, Integer> getApplicationsCount();


}
