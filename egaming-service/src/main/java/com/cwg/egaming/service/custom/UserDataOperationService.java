package com.cwg.egaming.service.custom;

import com.cwg.egaming.domain.dto.FormDataDto;

import java.util.List;
import java.util.Optional;

/**
 * Created by Abiodun.Ayeola on 7/11/2017.
 */
public interface UserDataOperationService {
    Optional<List<FormDataDto>> getAllUserData();
    Optional<List<FormDataDto>> getUserDataByUser(String userId);
}
