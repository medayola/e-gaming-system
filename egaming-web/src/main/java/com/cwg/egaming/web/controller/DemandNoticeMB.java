package com.cwg.egaming.web.controller;

import com.cwg.egaming.domain.dto.ApplicationFormDto;
import com.cwg.egaming.domain.dto.FeeCalculatorDto;
import com.cwg.egaming.domain.dto.FormDataDto;
import com.cwg.egaming.domain.dto.PolicyTypeDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.domain.util.EncDec;
import com.cwg.egaming.service.custom.*;
import com.cwg.egaming.service.dto.*;
import com.cwg.egaming.service.exception.InvalidCartContentException;
import com.cwg.egaming.service.gen.FeeCalculatorService;
import com.cwg.egaming.web.util.BaseBackingBean;
import com.itextpdf.text.DocumentException;
import lombok.Getter;
import lombok.Setter;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.UnselectEvent;
import org.primefaces.extensions.model.dynaform.DynaFormModel;
import org.primefaces.extensions.model.dynaform.DynaFormRow;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.*;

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
    private static final String ENTITY_URL = "/app/applications";
    private static final String DOCUMENT_TYPE = "Demand Notice"; // Temporary implementation
    private static final String DEMAND_NOTICE[] = {"name","address","phone","mobile","email","company","code"};

    @Autowired private PolicyOperationService policyTypeService;
    @Autowired private DocumentOperationService documentOperationService;
    @Autowired private DocumentGeneratorService documentGeneratorService;
    @Autowired private ReviewerOperationService reviewerOperationService;
    @Autowired private FeeCalculatorOperationService feeCalculatorOperationService;
    @Autowired private TemplateOperationService templateOperationService;
    @Autowired private PaymentOperationService paymentOperationService;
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


    //====================================================//
    @Getter@Setter private boolean formFound;
    @Getter@Setter private String userComment;
    @Getter private String fullFilePath;
    @Getter@Setter private CustomFormDto customFormDto;
    private DynaFormRow row;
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
    /************************************************
     * Programmatic Page Flow Implementation
     * @param pageType
     ************************************************/
    public void redirectToPage(final String pageType) {
        switch (pageType) {
            case "LIST":
                redirect(ENTITY_URL + "/list");
                break;
            case "FINAL_REVIEW": {
                String entityId = (selectedApplicationFormDto != null)
                        ? EncDec.INSTANCE.encryptAndEncode(selectedApplicationFormDto.getId())
                        : "";
                redirect(ENTITY_URL + "/final-review?r=" + entityId);
            }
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

    public void initAllApplications() {
        try {
            Optional<List<CustomApplicationDto>> applicationFormDtoOptional = documentOperationService
                    .getAllCustomApplicationForms();

            this.customApplicationDtoList = applicationFormDtoOptional.isPresent()?
                    applicationFormDtoOptional.get()
                    :new ArrayList<>();

            LOGGER.info("Applications {}", customApplicationDtoList.size());
        }catch (Exception ex) {
            LOGGER.error("Invalid Request: {}", ex.getLocalizedMessage());
            redirect("/");
        }
    }

    public void initApplicationForm() {
        try {
            Optional<CustomApplicationDto> applicationFormDtoOptional = documentOperationService
                    .getApplicationFormById(
                            EncDec.INSTANCE.decodeAndDecrypt(applicationFormId));

            if(!applicationFormDtoOptional.isPresent()) {redirect(DEFAULT_URL); return;}
            this.customApplicationDto = applicationFormDtoOptional.get();
            this.applicationFormDto = customApplicationDto.getApplicationFormDto();

            LOGGER.info("*** Application Form {}", applicationFormDto);
            makePayment();
        }catch (Exception ex) {
            LOGGER.error("Invalid Request: {}", ex.getLocalizedMessage());
            redirect(DEFAULT_URL);
        }
    }

    public void retrieveApplication() {
        LOGGER.info("*** Retrieving Application with reference {} ", searchEntry);
        Optional<CustomApplicationDto> applicationDtoOptional =
                documentOperationService.getCustomApplicationFormByReference(searchEntry);

        customApplicationDto = applicationDtoOptional.isPresent()?applicationDtoOptional.get():
                CustomApplicationDto.builder().build();

        // Reset the searchEntry
        searchEntry = "";
        formFound = applicationDtoOptional.isPresent();
        LOGGER.info("*** Finished Retrieving Application with status {} ", formFound);
    }

    public void saveReview(int actionType, String actionName) {
        LOGGER.info("ActionType (1 - Approved, 2 - Decline) {}\n{} ", actionType, userComment);

        fullFilePath = (fullFilePath != null) ? (getWebAppFilePath(fileUploadTempPath)
                + File.separator + getCurrentAppUserDto().getCurrentUserId()) : fullFilePath;

        LOGGER.info("Application Form Details {} and user comments {}",
                this.customApplicationDto.getApplicationFormDto(), userComment);
        Optional<ApplicationFormDto> applicationFormDto = null;
        try {
            applicationFormDto = reviewerOperationService.saveApplicationFormReview(
                    this.customApplicationDto.getApplicationFormDto(), actionType, userComment, fullFilePath, getCurrentAppUserDto());
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (applicationFormDto.isPresent()) {
            addInfoMessage("Your Review has been successfully submitted");
            redirect(ENTITY_URL + "/list?rt=" + actionName);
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

    public void onSubmitFormData(List<FormDataDto> formData) {
        if(formData == null || formData.isEmpty()) {
            addErrorMessage("There are no record to submit");
            return;
        }

        LOGGER.info("*** SubmitData {} ***", formData.size());
        try {
            Optional<ApplicationFormDto> applicationFormDto
                    = documentOperationService.saveApplicationForm(Optional.of(ApplicationFormDto.builder()
                    .policyTypeId(this.policyTypeDto.getId())
                    .amount(amount)
                    .documentTypeName(this.policyTypeDto.getName())
                    .referenceCode(UUID.randomUUID().toString())
                    .build()), formData, getCurrentAppUserDto());

            if(applicationFormDto.isPresent()) {
                addInfoMessage("The list of  "+formData.size()
                        +" records were successfully submitted");
                this.policyTypeDto.setName("");

                // Initiate the make payment
                LOGGER.info("***Encrypt the application form id {}***", applicationFormDto.get().getId() );
                applicationFormId = encryptAndEncodeItem(applicationFormDto.get().getId());
                LOGGER.info("***Initialize the Application Form Details ***");
                initApplicationForm();

            }else addErrorMessage("Your submission was not successful! Please contact your Administrator");
        } catch (InvalidCartContentException e) {
            e.printStackTrace();
            addErrorMessage("Your Request contains some INVALID details!");
        }
    }

    public BigDecimal computeAmountPayable(List<FormDataDto> formData) {
        amount = new BigDecimal(0);
        /*formData.forEach(formDataDto -> {
            amount = amount.add(paymentOperationService.calculatePremium(
                    utilOperationService.generateFormGroupObjectFromJson(formDataDto.getFormDataEntry()),
                    this.policyTypeDto.getId()
            ));

        });*/

        Optional<List<FeeCalculatorDto>> calculatorDtos
                = feeCalculatorOperationService.retrieveFeeCalculatorByDocumentType(this.policyTypeDto.getId());
        List<DemandNoticeDto> demandNoticeDtoList = new ArrayList<>();

        if(calculatorDtos.isPresent() && !calculatorDtos.get().isEmpty()) {

            formData.forEach(formDataDto -> {
                Map<String,Object> lineItems = new HashMap<>();

                DemandNoticeDto demandNoticeDto = DemandNoticeDto.builder()
                        .billIssueDate(AppConstant.dateFormatNoDate2.format(ZonedDateTime.now()))
                        .billNumber(utilOperationService.getTranRef())
                        .customerReferenceNumber(utilOperationService.getTranRef())
                        .yearOfBilling(AppConstant.dateFormatYearOnly.format(ZonedDateTime.now()))
                        .build();

                List<FormGroup> formGroupList
                        = utilOperationService.generateFormGroupObjectFromJson(formDataDto.getFormDataEntry());
                formGroupList.forEach(formGroup -> {

                    formGroup.getFormControls().forEach(fc -> {
                        calculatorDtos.get().forEach(feeCalculatorDto -> {
                            if(fc.getLabel().toLowerCase().contains(DEMAND_NOTICE[0]))
                                demandNoticeDto.setBusinessName(""+fc.getValue());
                            else if(fc.getLabel().toLowerCase().contains(DEMAND_NOTICE[1]))
                                demandNoticeDto.setAddress(""+fc.getValue());
                            else if(fc.getLabel().toLowerCase().contains(DEMAND_NOTICE[2]))
                                demandNoticeDto.setPhone(""+fc.getValue());
                            else if(fc.getLabel().toLowerCase().contains(DEMAND_NOTICE[3]))
                                demandNoticeDto.setMobile(""+fc.getValue());
                            else if(fc.getLabel().toLowerCase().contains(DEMAND_NOTICE[4]))
                                demandNoticeDto.setEmail(""+fc.getValue());
                            else if(fc.getLabel().toLowerCase().contains(DEMAND_NOTICE[6]))
                                demandNoticeDto.setCode(""+fc.getValue());
                            else if(fc.getLabel().equalsIgnoreCase(feeCalculatorDto.getFormFieldLabel()))
                                lineItems.put(feeCalculatorDto.getFormFieldLabel()
                                        ,(fc.getValue() != null)?
                                                fc.getValue().toString().replaceAll("\"",""):0);
                        });
                    });
                    demandNoticeDto.setLineItems(lineItems);
                });

                demandNoticeDtoList.add(demandNoticeDto );

            });

        }

        demandNoticeDtoList.forEach(demandNoticeDto -> {
            LOGGER.info("\nTaxpayer: {}\nAddress: {}\nYear of Billing: {}\nCustomer Reference: {}" +
                    "\nIssue Date: {}\nBill Number: {}", demandNoticeDto.getBusinessName(),
                    demandNoticeDto.getAddress(),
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

        try {
            generatedFileName = documentGeneratorService.generateBill(getWebAppFilePath("/"), demandNoticeDtoList);
        } catch (IOException e) {
            e.printStackTrace();
        } catch (DocumentException e) {
            e.printStackTrace();
        }
        LOGGER.info("Total Amount {}", amount);
        return amount;
    }

    public void onApplicationFormDtoSelected(ApplicationFormDto applicationFormDto) {
        this.selectedApplicationFormDto = applicationFormDto;
        redirectToPage(reviewType);
    }

    private void buildFormComponent(ApplicationFormDto applicationFormDto) {
        LOGGER.info("*** Build Dynamic Form Data entries  for {}", applicationFormDto.getDocumentTypeName());

        Optional<FormDataDto> formDataDto = templateOperationService.getFormDataById(applicationFormDto.getFormDataId());
        formGroupList = new ArrayList<>();
        if(!formDataDto.isPresent()) return;
        formGroupList = utilOperationService.generateFormGroupObjectFromJson( formDataDto.get().getFormDataEntry());
        buildForm();
    }

    private void buildForm() {
        formGroupList.forEach(fg -> {
            fg.setModel(new DynaFormModel());
            fg.getFormControls().forEach(frm -> {
                row = fg.getModel().createRegularRow();
                row.addLabel(""); // Allow dynamic setting on the form page for the application
                row.addControl(frm, frm.getFieldType());
            });
        });
    }

    public void makePayment(){
        try {
            if(applicationFormDto != null && !paymentOperationService.checkPaymentExistenceByInvoiceId(
                    applicationFormDto.getId(), AppConstant.PaymentStatus.PAID)) {
                CustomerDetailDto customerDetailDto = CustomerDetailDto.builder()
                        .customerId(customApplicationDto.getDocumentHolderDto().getId())
                        .customerName(customApplicationDto.getFirstName()+" "+customApplicationDto.getLastName())
                        .customerPhone(customApplicationDto.getPhoneNumber())
                        .customerEmail((customApplicationDto.getEmail() != null)?customApplicationDto.getEmail():"")
                        .build();

                ProductDetailDto productDetailDto = ProductDetailDto.builder()
                        .productId(applicationFormDto.getId())
                        .productCode(applicationFormDto.getPolicyTypeId())
                        .productDescription(applicationFormDto.getDocumentTypeName())
                        .productName(applicationFormDto.getDocumentTypeName())
                        .productPrice(applicationFormDto.getAmount())
                        .build();

                CustomerProductDetailsDto cpdd = CustomerProductDetailsDto.builder()
                        .customerDetails(customerDetailDto)
                        .productDetails(productDetailDto)
                        .build();

                addToSession(applicationFormDto.getId(), cpdd);
                redirect(new StringBuilder(PUBLIC_PAYMENT_SELECTION_PAGE).append(applicationFormDto.getId())
                        .toString()); // Encode and encrypt the form id

            }else redirect(DEFAULT_URL);
            LOGGER.info("The Application Form Id: {}", applicationFormDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void makeOfflinePayment() {
        addWarnMessage("The Bank Service is Currently Unavailable at this time!");
        formFound = false;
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
