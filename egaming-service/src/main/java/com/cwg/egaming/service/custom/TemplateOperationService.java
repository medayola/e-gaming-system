package com.cwg.egaming.service.custom;

import com.cwg.egaming.domain.dto.FormDataDto;
import com.cwg.egaming.domain.dto.FormElementTemplateDto;
import com.cwg.egaming.domain.dto.FormFieldTypeDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.dto.CustomFormDto;
import com.cwg.egaming.service.exception.InvalidFormTemplate;

import java.util.List;
import java.util.Optional;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 7/5/17
 */
public interface TemplateOperationService {

    Optional<FormElementTemplateDto> getFormElementTemplate();

    Optional<List<FormFieldTypeDto>> getFormFieldTypes();

    Optional<CustomFormDto> getFormElementDefinition(String policyTypeId);

    Optional<FormDataDto> getFormDataById(String formDataId);

    Optional<List<CustomFormDto>> getAllFormElementDefinition();

    Optional<CustomFormDto> getFormDataByFormNumber(String formReference);

    Optional<List<CustomFormDto>> getFormData(String formElementDefinitionId);

    Optional<CustomFormDto> saveFormDetail(CustomFormDto customFormDto,
                                           AppConstant.FormOperationType formOperationType,
                                           CurrentAppUserDto currentAppUserDto) throws InvalidFormTemplate;

    Optional<String> getDefaultTemplate(String filePath);

}
