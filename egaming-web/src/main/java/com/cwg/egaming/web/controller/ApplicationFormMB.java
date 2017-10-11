package com.cwg.egaming.web.controller;

import com.cwg.egaming.domain.dto.ApplicationFormDto;
import com.cwg.egaming.domain.dto.FormDataDto;
import com.cwg.egaming.domain.dto.PolicyTypeDto;
import com.cwg.egaming.service.custom.DocumentOperationService;
import com.cwg.egaming.service.custom.PolicyOperationService;
import com.cwg.egaming.service.dto.CustomFormDto;
import com.cwg.egaming.service.dto.FormGroup;
import com.cwg.egaming.service.exception.InvalidCartContentException;
import com.cwg.egaming.web.util.BaseBackingBean;
import lombok.Getter;
import lombok.Setter;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.UnselectEvent;
import org.primefaces.extensions.model.dynaform.DynaFormRow;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Created by Abiodun.Ayeola on 7/6/2017.
 */
@Component
@Scope("view")
public class ApplicationFormMB extends BaseBackingBean implements Serializable{

    private  static  final Logger LOGGER = LoggerFactory.getLogger(ApplicationFormMB.class);
    private  static final String ENTITY_URL = "/app/document";

    @Autowired private PolicyOperationService policyTypeService;
    @Autowired private DocumentOperationService documentOperationService;

    @Getter@Setter private PolicyTypeDto policyTypeDto;
    @Getter@Setter private PolicyTypeDto selectedPolicyTypeDto;
    @Getter@Setter private List<PolicyTypeDto> policyTypeDtoList;
    @Getter@Setter private String  policyTypeDtoId;
    @Getter@Setter private boolean newAndEditBtn = true;
    @Getter@Setter private String searchEntry;

    @Getter@Setter private CustomFormDto customFormDto;
    private DynaFormRow row;
    @Getter@Setter private List<FormGroup> formGroupList;


    /************************************************
     * Programmatic Page Flow Implementation
     * @param pageType
     ************************************************/
    public void redirectToPage( final String pageType ){
        switch (pageType){
            case "LIST": redirect(ENTITY_URL + "/list");
                break;
            case "NEW": redirect(ENTITY_URL + "/new");
                break;
            case "EDIT": {
                String entityId = "policyTypeDto";
                redirect(ENTITY_URL + "/edit?id=" + entityId);
            }
            break;
        }
    }


    /****************************************************
     * Page Initialization Activity
     ***************************************************/
    public void initList(){
        if(policyTypeService != null) {
            Optional<List<PolicyTypeDto>> listOptional = policyTypeService.retrievePolicyTypeWithFormDefinition();

            this.policyTypeDtoList = (listOptional.isPresent())?
                    listOptional.get()
                    :new ArrayList<>();

            LOGGER.info("**** A total of {} Document Type(s) was/were defined ****",this.policyTypeDtoList.size());
        }
    }

    public void initNew(){
        if (policyTypeService != null){
            LOGGER.info("*** Document Type Object Created ***");
            this.policyTypeDto = PolicyTypeDto.builder().build();
        }
    }

    /********************************************
     *  Page Action Implementations
     ********************************************/
    public void saveNewEntity(){
        if(policyTypeService != null && this.policyTypeDto != null){
            try {
                // Save New PolicyType Record
                LOGGER.info("Saving Policy Type Dto {} ", policyTypeDto.getName());
                Optional<PolicyTypeDto> entity = policyTypeService.createPolicyType(policyTypeDto,
                        getCurrentAppUserDto());

                if(entity.isPresent()){
                    addInfoMessage("The New Policy Type Details was Successfully Created!");
                    // Re-Initialize the PolicyType Object
                    initNew();
                    // Add the new Object to the list
                    this.policyTypeDtoList.add(entity.get());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }


    }

    public void saveUpdatedEntity(){
        if(policyTypeService != null && this.policyTypeDto != null){
            try {

                LOGGER.info("*** About Updating Policy Type Via Dto {} *** ", policyTypeDto.getName());
                Optional<PolicyTypeDto> entity = policyTypeService.modifyPolicyType(policyTypeDto,
                        getCurrentAppUserDto());
                if(entity.isPresent()){
                    addInfoMessage("The Policy Type Details was Successfully Updated!");

                    // Re-Initialize the PolicyType Object
                    initNew();
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }

    /*************************************************
     * Event Handlers
     * @param event
     **************************************************/
    public void onRowSelect(SelectEvent event) {
        PolicyTypeDto object = (PolicyTypeDto) event.getObject();
        selectedPolicyTypeDto = object;
        redirectToPage("LIST");
    }

    public void onRowUnselect(UnselectEvent event) {
        selectedPolicyTypeDto = null;
    }

    public void onUploadPolicyTypeDtoSelected(PolicyTypeDto aPolicyType) {
        LOGGER.info("Selected Document Type with name {}", aPolicyType.getName());
        this.policyTypeDto = aPolicyType;
    }

    public void onSubmitFormData(List<FormDataDto> formData) {
        if(formData == null || formData.isEmpty()) {
            addErrorMessage("There are no record to submit");
            return;
        }

        LOGGER.info("*** Submitted Data {} ***", formData.size());
        try {
            Optional<ApplicationFormDto> applicationFormDto
                    = documentOperationService.saveApplicationForm(Optional.of(ApplicationFormDto.builder()
                    .policyTypeId(this.policyTypeDto.getId())
                    .amount(this.policyTypeDto.getApplicationFee())
                    .documentTypeName(this.policyTypeDto.getName())
                    .referenceCode(UUID.randomUUID().toString())
                    .build()), formData, getCurrentAppUserDto());

            if(applicationFormDto.isPresent()) {
                addInfoMessage("All "+formData.size()
                        +" records were successfully submitted");
                this.policyTypeDto.setName("");
            }else addErrorMessage("Your submission was not successful! Please contact your Administrator");
        } catch (InvalidCartContentException e) {
            e.printStackTrace();
            addErrorMessage("Your Request contains some INVALID details!");
        }
    }


    public void filterList() {

        if(searchEntry == null || searchEntry.isEmpty()) {
            initList();
            return;
        }

        Optional<List<PolicyTypeDto>> aPolicyTypeDto = policyTypeService.searchForPolicyType(searchEntry);
        this.policyTypeDtoList = aPolicyTypeDto.get();
    }
}
