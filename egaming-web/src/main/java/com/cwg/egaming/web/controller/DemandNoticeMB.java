package com.cwg.egaming.web.controller;

import com.cwg.egaming.domain.dto.ApplicationFormDto;
import com.cwg.egaming.domain.dto.FormDataDto;
import com.cwg.egaming.domain.dto.PolicyTypeDto;
import com.cwg.egaming.service.custom.DemandNoticeOperationService;
import com.cwg.egaming.service.custom.DocumentOperationService;
import com.cwg.egaming.service.custom.PolicyOperationService;
import com.cwg.egaming.service.custom.UtilOperationService;
import com.cwg.egaming.service.dto.*;
import com.cwg.egaming.service.exception.BillGenerationException;
import com.cwg.egaming.service.exception.DataUploadException;
import com.cwg.egaming.service.exception.InvalidCartContentException;
import com.cwg.egaming.web.util.BaseBackingBean;
import com.itextpdf.text.DocumentException;
import com.sun.tools.doclets.internal.toolkit.SerializedFormWriter;
import lombok.Getter;
import lombok.Setter;
import org.primefaces.atlantis.view.data.datatable.ColumnsView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 *	AttachmentController by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 *
 */
@Component
@Scope("view")
public class DemandNoticeMB extends BaseBackingBean implements Serializable{

    private  static  final Logger LOGGER = LoggerFactory.getLogger(DemandNoticeMB.class);
    private static final String ENTITY_URL = "/app/document";
    private static final String DOCUMENT_TYPE = "Demand Notice"; // Temporary implementation
    private static final String DEMAND_NOTICE[] = {"name","address","phone","mobile","email","company","code"};

    @Autowired private PolicyOperationService policyTypeService;
    @Autowired private DocumentOperationService documentOperationService;
    @Autowired private DemandNoticeOperationService demandNoticeOperationService;
    @Autowired private UtilOperationService utilOperationService;

    @Getter@Setter private PolicyTypeDto policyTypeDto;
    @Getter@Setter private PolicyTypeDto selectedPolicyTypeDto;
    @Getter@Setter private List<PolicyTypeDto> policyTypeDtoList;
    @Getter@Setter private String  policyTypeDtoId;
    @Getter@Setter private ApplicationFormDto applicationFormDto;
    @Getter@Setter private ApplicationFormDto selectedApplicationFormDto;
    @Getter@Setter private List<ApplicationFormDto> applicationFormDtoList;
    @Getter@Setter private CustomApplicationDto customApplicationDto;
    @Getter@Setter private CustomApplicationDto selectedCustomApplicationDto;
    @Getter@Setter private List<CustomApplicationDto> customApplicationDtoList;
    @Getter@Setter private String applicationFormId;
    @Getter@Setter private String reviewType;
    @Getter@Setter private String generatedFileName;

    @Getter@Setter private List<ColumnModel> columns;
    @Getter@Setter private List<Object[]> records;


    //====================================================//
    @Getter@Setter private boolean formFound;
    @Getter@Setter private String userComment;
    @Getter@Setter private CustomFormDto customFormDto;
    @Getter@Setter private List<FormGroup> formGroupList;
    @Getter@Setter private boolean newAndEditBtn = true;
    @Getter@Setter private String searchEntry;
    BigDecimal amount;

    @Value("${file.upload.temp.path}")
    private String fileUploadTempPath;


    /************************************************
     * Programmatic Page Flow Implementation
     * @param pageType
     ************************************************/
    public void redirectToPage(final String pageType) {
        switch (pageType) {
            case "LIST":
                redirect(ENTITY_URL + "/list");
                break;
        }
    }


    /****************************************************
     * Page Initialization Activity
     ***************************************************/
    public void initList(){
        if(policyTypeService != null) {
            Optional<List<PolicyTypeDto>> listOptional
                    = policyTypeService.retrievePolicyTypeWithFormDefinitionByName(DOCUMENT_TYPE);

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
                LOGGER.info("*** Saving Policy Type Dto {} ", policyTypeDto.getName());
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

                LOGGER.info("*** Updating Policy Type Via Dto {} *** ", policyTypeDto.getName());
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

    public void onUploadPolicyTypeDtoSelected(PolicyTypeDto aPolicyType) {
        LOGGER.info("Selected Document Type with name {}", aPolicyType.getName());
        this.policyTypeDto = aPolicyType;
    }

    public void computeAmountPayable(List<FormDataDto> formData) {

        List<CustomFormGroup> customFormGroups
                = demandNoticeOperationService.validateDataEntries(Optional.of(formData));

        if(!customFormGroups.isEmpty()) {
            addErrorMessage("Some Errors were found in the uploaded entries!");
            for(CustomFormGroup msg : customFormGroups)
                addErrorMessage(msg.getMessage());
            columns = new ArrayList<>();
            createDynamicRecords(customFormGroups);

            return;
        }

        try {

            Optional<List<DemandNoticeDto>> demandNoticeDtoList
                    = demandNoticeOperationService.buildDemandNotice(Optional.of(formData),
                                                                     Optional.of(this.policyTypeDto));

            if(!demandNoticeDtoList.isPresent()) {
                addErrorMessage("Bad Record(s) were uploaded");
                return;
            }

            demandNoticeDtoList.get().forEach(demandNoticeDto -> {
                LOGGER.info("\nTaxpayer: {}\nAddress: {}\nEmail: {}\nYear of Billing: {}\nCustomer Reference: {}" +
                        "\nIssue Date: {}\nBill Number: {}", demandNoticeDto.getBusinessName(),
                        demandNoticeDto.getAddress(),
                        demandNoticeDto.getEmail(),
                        demandNoticeDto.getYearOfBilling(),
                        demandNoticeDto.getCustomerReferenceNumber(),
                        demandNoticeDto.getBillIssueDate(),
                        demandNoticeDto.getBillNumber());
                LOGGER.info("======================================================================");
                demandNoticeDto.getLineItems().entrySet().forEach(stringObjectEntry -> LOGGER.info("{}:  {}",
                        stringObjectEntry.getKey(), stringObjectEntry.getValue())
                );
                LOGGER.info("======================================================================\n\n");
            });

            Optional<String> fileName
                    = demandNoticeOperationService.generateDemandNotice(Optional.of(getWebAppFilePath("/")),
                    demandNoticeDtoList, getCurrentAppUserDto());

            if(!fileName.isPresent()) {
                addErrorMessage("Sorry your Bill could not be generated due to server unavailable");
                return;
            }

            generatedFileName = fileName.get();

        } catch (DataUploadException d) {
            addErrorMessage(d.getMessage());
            for(String msg : d.getErrorMessages())
                addErrorMessage(msg);
            LOGGER.error("DataUploadError: {}\n{}", d.getMessage(),d.getErrorMessages());

        }catch (IOException e) {
            addErrorMessage("The upload was not successful. Please contact your administrator");
            e.printStackTrace();
        } catch (DocumentException e) {
            addErrorMessage(e.getMessage());
            e.printStackTrace();
        } catch (BillGenerationException e) {
            addErrorMessage(e.getMessage());
            e.printStackTrace();
        }catch (InvalidCartContentException e) {
            addErrorMessage(e.getMessage());
            e.printStackTrace();
        }catch (NumberFormatException nf) {
            addErrorMessage("Please Check your uploaded file. There is either a missing value or " +
                    "a Non-Numeric value was entered in a Number column ");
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

    public static void main(String[] args) {
//        LOGGER.info("{}",EncDec.INSTANCE.encryptAndEncode("88413EA86B0F4B53A7492899019FACA5"));
        LOGGER.info("Valid {}", "09995968698".matches("[0-9]?[1-9][0-9]\\d{8}"));
    }

    private void createDynamicRecords(List<CustomFormGroup> customFormGroups) {
        String[] columnHeaders = utilOperationService.createDynamicColumns(customFormGroups);
        records = utilOperationService.createDynamicRecords(customFormGroups);

        for(String header : columnHeaders)
            columns.add(new ColumnModel(header.toUpperCase(), header));

    }


}
