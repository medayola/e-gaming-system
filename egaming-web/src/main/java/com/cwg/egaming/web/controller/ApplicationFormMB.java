package com.cwg.egaming.web.controller;

import com.cwg.egaming.domain.AgentType;
import com.cwg.egaming.domain.dto.AgentTypeDto;
import com.cwg.egaming.domain.dto.ApplicationFormDto;
import com.cwg.egaming.domain.dto.FormDataDto;
import com.cwg.egaming.domain.dto.PolicyTypeDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.domain.util.EncDec;
import com.cwg.egaming.service.custom.*;
import com.cwg.egaming.service.dto.*;
import com.cwg.egaming.service.exception.InvalidCartContentException;
import com.cwg.egaming.web.util.BaseBackingBean;
import lombok.Getter;
import lombok.Setter;
import org.dozer.DozerBeanMapper;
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
import java.io.Serializable;
import java.math.BigDecimal;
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
   // private  static final String ENTITY_URL = "/app/document";
    private static final String ENTITY_URL = "/app/applications";

    @Autowired private PolicyOperationService policyTypeService;
    @Autowired private DocumentOperationService documentOperationService;
    @Autowired private ReviewerOperationService reviewerOperationService;
    @Autowired private TemplateOperationService templateOperationService;
    @Autowired private PaymentOperationService paymentOperationService;
    @Autowired private UtilOperationService utilOperationService;
    @Autowired private ReportOperationService reportOperationService;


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
    @Getter@Setter private List<CustomDocumentCategory>  customDocumentCategoryList;
    @Getter@Setter private String applicationFormId;
    @Getter@Setter private String reviewType;


    //====================================================//
    @Getter@Setter private boolean formFound;
    @Getter@Setter private String userComment;
    @Getter@Setter private String agentId;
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
            case "ALL":
                redirect(ENTITY_URL + "/all-list");
                break;
            case "REVIEW": {
                String entityId = (selectedApplicationFormDto != null)
                        ? EncDec.INSTANCE.encryptAndEncode(selectedApplicationFormDto.getId())
                        : "";
                redirect(ENTITY_URL + "/review?r=" + entityId);
            }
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

    public void initReviewalList() {
        try {
            if (documentOperationService != null) {
                Optional<List<CustomApplicationDto>> applicationFormDtos;

                switch (reviewType) {
                    case "REVIEW":
                        applicationFormDtos = documentOperationService
                                .getCustomApplicationFormsByStatus(""+ AppConstant.ActivityType.REVIEW);
                        break;
                    case "FINAL_REVIEW":
                        applicationFormDtos = documentOperationService
                                .getCustomApplicationFormsByStatus(""+AppConstant.ActivityType.APPROVE);
                        break;
                    default:
                        applicationFormDtos = documentOperationService.getAllCustomApplicationForms();

                }

                this.customApplicationDtoList = (applicationFormDtos.isPresent()) ?
                        applicationFormDtos.get() : new ArrayList<>();

            }
        } catch (Exception ex) {
            LOGGER.error("\n*** Could not Load Application Form. ***\nCause: {}", ex.getLocalizedMessage());
            redirect("/welcome");
        }
    }

    public void initAllApplications() {
        try {
            Optional<List<CustomApplicationDto>> applicationFormDtoOptional = documentOperationService
                    .getAllCustomApplicationForms();

            this.customApplicationDtoList = applicationFormDtoOptional.isPresent()?
                    applicationFormDtoOptional.get()
                    :new ArrayList<>();

            LOGGER.info("All Applications {}", customApplicationDtoList.size());
        }catch (Exception ex) {
            LOGGER.error("Invalid Request: {}", ex.getLocalizedMessage());
            redirect("/");
        }
    }


//    public void filterList() {
//
//        if(searchEntry == null || searchEntry.isEmpty()) {
//            initList();
//            return;
//        }
//
//        Optional<List<PolicyTypeDto>> aPolicyTypeDto = policyTypeService.searchForPolicyType(searchEntry);
//        this.policyTypeDtoList = aPolicyTypeDto.get();
//    }




    public void initAllApplicationsWithPaidStatus() {
        try {

            Optional<List<CustomApplicationDto>> applicationFormDtoOptional;

            // Check if agentId was supplied
            if(agentId != null && !agentId.isEmpty()) {
                applicationFormDtoOptional
                        = reportOperationService.getAllApplicationByAgent(decryptAndDecodeItem(agentId));
            }else
                applicationFormDtoOptional = reportOperationService
                    .getAllApplicationWithPaymentStatus(AppConstant.PaymentStatus.PAID);

            this.customApplicationDtoList = applicationFormDtoOptional.isPresent()?
                    applicationFormDtoOptional.get()
                    :new ArrayList<>();

            LOGGER.info("All Paid Transaction {}", customApplicationDtoList.size());
        }catch (Exception ex) {
            LOGGER.error("Invalid Request: {}", ex.getLocalizedMessage());
            ex.printStackTrace();
            redirect("/");
        }
    }



    public void initReviewalProcess() {
        if (documentOperationService != null) {
            Optional<CustomApplicationDto> applicationFormDtoOptional = documentOperationService.getApplicationFormById(
                    EncDec.INSTANCE.decodeAndDecrypt(applicationFormId));

            if (applicationFormDtoOptional.isPresent()) {
                this.customApplicationDto = applicationFormDtoOptional.get();
                buildFormComponent(this.customApplicationDto.getApplicationFormDto());
            } else
                this.customApplicationDto = CustomApplicationDto.builder().build();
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

            LOGGER.info("*** Retrieved Application Form {}", applicationFormDto);
            makePayment();
        }catch (Exception ex) {
            LOGGER.error("Invalid Request: {}", ex.getLocalizedMessage());
            redirect(DEFAULT_URL);
        }
    }

    public void retrieveApplication() {
        LOGGER.info("*** About Retrieving Application with reference {} ", searchEntry);
        Optional<CustomApplicationDto> applicationDtoOptional =
                documentOperationService.getCustomApplicationFormByReference(searchEntry);

        customApplicationDto = applicationDtoOptional.isPresent()?applicationDtoOptional.get():
                CustomApplicationDto.builder().build();

        // Reset the searchEntry
        searchEntry = "";
        formFound = applicationDtoOptional.isPresent();
        LOGGER.info("*** Finished Retrieving Application with status {} ", formFound);
    }


    public void retrieveDocumentTypeApplication() {
        LOGGER.info("*** About Retrieving Application with Document Name {} ", searchEntry);
        Optional<CustomApplicationDto> applicationDtoOptional =
                documentOperationService.getCustomApplicationFormByDocName(searchEntry);

        customApplicationDto = applicationDtoOptional.isPresent()?applicationDtoOptional.get():
                CustomApplicationDto.builder().build();

        // Reset the searchEntry
        searchEntry = "";
        formFound = applicationDtoOptional.isPresent();
        LOGGER.info("*** Finished Retrieving Application with Name {} ", formFound);
    }

    public void saveReview(int actionType, String actionName) {
        LOGGER.info("ActionType (1 - Approved, 2 - Decline) {}\nUser Comments {} ", actionType, userComment);
        if(actionName.equalsIgnoreCase("FINAL_REVIEW")) actionType = 2;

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
                    .amount(amount)
                    .documentTypeName(this.policyTypeDto.getName())
                    .referenceCode(UUID.randomUUID().toString())
                    .build()), formData, getCurrentAppUserDto());

            if(applicationFormDto.isPresent()) {
                addInfoMessage("All "+formData.size()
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
        formData.forEach(formDataDto -> {
            amount = amount.add(paymentOperationService.calculatePremium(
                    utilOperationService.generateFormGroupObjectFromJson(formDataDto.getFormDataEntry()),
                    this.policyTypeDto.getId()
            ));

        });

        LOGGER.info("Total Amount {}", amount);
        return amount;
    }

    public void onApplicationFormDtoSelected(ApplicationFormDto applicationFormDto) {
        this.selectedApplicationFormDto = applicationFormDto;
        redirectToPage(reviewType);
    }

    private void buildFormComponent(ApplicationFormDto applicationFormDto) {
        LOGGER.info("*** Building Dynamic Form Data entries  for {}", applicationFormDto.getDocumentTypeName());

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
                row.addLabel(""); // Leave blank to allow dynamic setting on the form page for the application
                row.addControl(frm, frm.getFieldType());
                frm.setValue(removeExtraQuote(frm.getValue()));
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
                        .customerEmail((customApplicationDto.getEmail() != null
                                && customApplicationDto.getEmail().contains("@"))?customApplicationDto.getEmail()
                                :"na@empty.com")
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
            LOGGER.info("Application Form Id: {}", applicationFormDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void makeOfflinePayment() {
        addWarnMessage("The Bank Service is Currently Unavailable at this time!");
        formFound = false;
    }



    private Object removeExtraQuote(Object object) {
        if(object == null) return object;

        return object.toString().replaceAll("\"","");
    }

}
