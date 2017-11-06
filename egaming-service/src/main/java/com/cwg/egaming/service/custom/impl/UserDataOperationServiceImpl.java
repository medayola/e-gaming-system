package com.cwg.egaming.service.custom.impl;

import com.cwg.egaming.domain.FormData;
import com.cwg.egaming.domain.dto.FormDataDto;
import com.cwg.egaming.service.custom.UserDataOperationService;
import com.cwg.egaming.service.gen.FormDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Created by Abiodun.Ayeola on 7/11/2017.
 */
@Service
@Transactional
public class UserDataOperationServiceImpl  implements UserDataOperationService {

    @Autowired
    private FormDataService formDataService;

    @Override
    public Optional<List<FormDataDto>> getAllUserData() {
        List<FormData> formDataList = formDataService.findAll();
        if (formDataList == null || formDataList.isEmpty())
            return Optional.empty();
        List<FormDataDto> formDataDtoList = (List<FormDataDto>) formDataService.entities2DTOs(formDataList);
        return Optional.of(formDataDtoList);
    }

    @Override
    public Optional<List<FormDataDto>> getUserDataByUser(String userId) {
        List<FormData> formDataList = formDataService.getRepository().findFormDataByCreatedBy(userId);
        if (formDataList == null || formDataList.isEmpty())
            return Optional.empty();
        List<FormDataDto> formDataDtoList = (List<FormDataDto>) formDataService.entities2DTOs(formDataList);
        return Optional.of(formDataDtoList);
    }
}
