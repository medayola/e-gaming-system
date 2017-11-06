package com.cwg.egaming.service.dto.service;

import lombok.Data;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 22, 2016  22:10 PM
 * -------------------------------------------------------------
 */
@Data
public class ServiceResponse {

    private boolean requestSuccessful = false;
    private ServiceSuccess serviceSuccess;
    private double executionTime = 0;
    private ServiceErrors serviceErrors;
    private ServiceWarnings serviceWarnings;

    private Object responseData;
}
