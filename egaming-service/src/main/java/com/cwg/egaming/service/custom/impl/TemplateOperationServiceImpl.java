package com.cwg.egaming.service.custom.impl;

import com.cwg.egaming.domain.FormData;
import com.cwg.egaming.domain.FormElementDefinition;
import com.cwg.egaming.domain.FormElementTemplate;
import com.cwg.egaming.domain.FormFieldType;
import com.cwg.egaming.domain.dto.FormDataDto;
import com.cwg.egaming.domain.dto.FormElementDefinitionDto;
import com.cwg.egaming.domain.dto.FormElementTemplateDto;
import com.cwg.egaming.domain.dto.FormFieldTypeDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.custom.TemplateOperationService;
import com.cwg.egaming.service.dto.CustomFormDto;
import com.cwg.egaming.service.exception.InvalidFormTemplate;
import com.cwg.egaming.service.gen.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 7/5/17
 */
@Transactional
@Service
public class TemplateOperationServiceImpl implements TemplateOperationService {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(TemplateOperationServiceImpl.class);

    @Autowired
    private FormElementDefinitionService formElementDefinitionService;
    @Autowired
    private FormElementTemplateService formElementTemplateService;
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private FormFieldTypeService formFieldTypeService;
    @Autowired
    private PolicyTypeService policyTypeService;

    @Value("${receipt.template.file}")
    private String defaultTemplateFile;

    // Control flag for switching between new and existing forms
    private boolean defaultFormTemplate;


    @Override
    public Optional<FormElementTemplateDto> getFormElementTemplate() {
        List<FormElementTemplate> formElementTemplates = formElementTemplateService.findAll();

        if(formElementTemplates.isEmpty()) return Optional.empty();

        return Optional.of(formElementTemplateService.entity2DTO(formElementTemplates.get(0)));
    }

    @Override
    public Optional<List<FormFieldTypeDto>> getFormFieldTypes() {
        List<FormFieldType> formFieldTypes = formFieldTypeService.findAll();

        if(formFieldTypes.isEmpty()) return Optional.empty();

        return Optional.of((List<FormFieldTypeDto>) formFieldTypeService.entities2DTOs(formFieldTypes));
    }

    @Override
    public Optional<CustomFormDto> getFormElementDefinition(String policyTypeId) {
        if (policyTypeId == null || policyTypeId.isEmpty()) return Optional.empty();

        Optional<FormElementDefinition> formElementDefinition = formElementDefinitionService.getRepository()
                .findByPolicyType_Id(policyTypeId);

        // Checking if a form is already defined for the policy type
        defaultFormTemplate = !formElementDefinition.isPresent();

        //Check if the policy type do not have a form defined, then use default
        if (defaultFormTemplate) {
            Optional<FormElementTemplateDto> templateDto = getFormElementTemplate();

            if(!templateDto.isPresent()) return Optional.empty();
            // Build the Form Definition
            formElementDefinition = Optional.of(FormElementDefinition.builder()
                    .templateDefinition(templateDto.get().getTemplateDetail())
                    .policyType(policyTypeService.findByID(policyTypeId))
                    .build());
            // Flag as template form
            defaultFormTemplate = true;
        }

        return Optional.of(convertToCustomFormDto(formElementDefinition.get()));
    }

    @Override
    public Optional<List<CustomFormDto>> getAllFormElementDefinition() {
        return null;
    }

    @Override
    public Optional<CustomFormDto> getFormDataByFormNumber(String formReference) {
        return null;
    }

    @Override
    public Optional<List<CustomFormDto>> getFormData(String formElementDefinitionId) {
        return null;
    }

    @Override
    public Optional<FormDataDto> getFormDataById(String formId) {
        if (formId == null || formId.isEmpty()) return Optional.empty();
        LOGGER.info("*** Fetching the Form Details using Form Id. ****");
        // Fetch the Form Details
        FormData formData = formDataService.findByID(formId);
        return (formData != null)? Optional.of(formDataService.entity2DTO(formData)):Optional.empty();
    }

    @Override
    public Optional<CustomFormDto> saveFormDetail(CustomFormDto customFormDto,
                                                  AppConstant.FormOperationType formOperationType,
                                                  CurrentAppUserDto currentAppUserDto) throws InvalidFormTemplate {
        if(customFormDto == null || customFormDto.getFormElementDefinitionDto() == null)
            throw new InvalidFormTemplate("No Form Template to Process");

        if(formOperationType == null)
            throw new InvalidFormTemplate("Invalid Form Processing Type was Supplied!");

        switch (formOperationType) {
            case SAVE_FORM_DEFINITION: return saveFormDefinition(customFormDto, currentAppUserDto);
            case SAVE_UPDATED_FORM_DEFINITION: return saveUpdatedFormDefinition(customFormDto, currentAppUserDto);
            case SAVE_FORM_ENTRY: return saveFormData(customFormDto, currentAppUserDto);
            case SAVE_UPDATED_FORM_ENTRY: return saveFormData(customFormDto, currentAppUserDto);
        }

        return Optional.empty();
    }

    private Optional<CustomFormDto> saveFormData(CustomFormDto customFormDto, CurrentAppUserDto currentAppUserDto) {
        return null;
    }

    private Optional<CustomFormDto> saveFormDefinition(CustomFormDto customFormDto, CurrentAppUserDto currentAppUserDto)
            throws InvalidFormTemplate{
        FormElementDefinitionDto elementDefinitionDto = customFormDto.getFormElementDefinitionDto();

        // Build FormElementDefinition Entity
        FormElementDefinition formElementDefinition = FormElementDefinition.builder()
                .policyType(policyTypeService.findByID(elementDefinitionDto.getPolicyTypeId()))
                .templateDefinition(elementDefinitionDto.getTemplateDefinition())
                .build();

        try {
            LOGGER.info("*** Persisting Form Template ***");
            FormElementDefinition savedEntity = formElementDefinitionService
                    .saveNew(formElementDefinition, currentAppUserDto);
            LOGGER.info("*** Done Persisting Form Template ***");
            return (savedEntity != null)?Optional.of(convertToCustomFormDto(savedEntity)):Optional.empty();
        } catch (Exception e) {
            LOGGER.error("Something went wrong (Form Definition) {} ", e.getMessage());
            throw new InvalidFormTemplate("The Form Definition could not be saved!");
        }
    }

    private Optional<CustomFormDto> saveUpdatedFormDefinition(CustomFormDto customFormDto, CurrentAppUserDto currentAppUserDto)
            throws InvalidFormTemplate {
        FormElementDefinitionDto elementDefinitionDto = customFormDto.getFormElementDefinitionDto();

        // Fetch and Update FormElementDefinition Entity
        FormElementDefinition formElementDefinition = formElementDefinitionService.findByID(elementDefinitionDto.getId());
        formElementDefinition.setTemplateDefinition(elementDefinitionDto.getTemplateDefinition());
        //formElementDefinition.setPolicyType(); // Why do you want to update me?

        try {
            LOGGER.info("*** Persisting Form Template Update ***");
            FormElementDefinition updatedEntity = formElementDefinitionService
                    .saveUpdate(formElementDefinition, currentAppUserDto);
            LOGGER.info("*** Done Persisting Form Template Update ***");
            return (updatedEntity != null)?Optional.of(convertToCustomFormDto(updatedEntity)):Optional.empty();
        } catch (Exception e) {
            LOGGER.error("Something went wrong updating (Form Definition) {} ", e.getMessage());
            throw new InvalidFormTemplate("The Form Definition COULD NOT be updated!");
        }
    }


    private CustomFormDto convertToCustomFormDto(FormElementDefinition formElementDefinition) {

        // Create the CustomUserDto List
        CustomFormDto cud = CustomFormDto.builder()
                .policyTypeDto(policyTypeService.entity2DTO(formElementDefinition.getPolicyType()))
                .formElementDefinitionDto(formElementDefinitionService.entity2DTO(formElementDefinition) )
                .defaultTemplate(defaultFormTemplate)
                .build();

        // Add the customformDto to the List
        return cud;
    }


    private List<CustomFormDto> convertToCustomForDto(List<FormElementDefinition> formElementDefinitionList) {

        // Create the CustomFormDto List
        List<CustomFormDto> customFormDtos = new ArrayList<>();

        for(FormElementDefinition formElementDefinition:formElementDefinitionList) {
            // Add the CustomFormDto to the List
            customFormDtos.add(convertToCustomFormDto(formElementDefinition));
        }

        return customFormDtos;
    }

    @Override
    public Optional<String> getDefaultTemplate(String filePath) {
        StringBuilder fileContent = new StringBuilder("");

        LOGGER.info("Template Path: {}", filePath+defaultTemplateFile);
        try (FileInputStream fis = new FileInputStream(filePath+defaultTemplateFile)) {
            int length = 0;
            while ((length = fis.read()) != -1) {
                fileContent.append((char) length);
            }
        } catch (IOException ioe) {
            ioe.getStackTrace();
            return Optional.empty();
        }
        LOGGER.info("***Template File Uploaded Successfully ***");

        return Optional.of(fileContent.toString());
    }
}
