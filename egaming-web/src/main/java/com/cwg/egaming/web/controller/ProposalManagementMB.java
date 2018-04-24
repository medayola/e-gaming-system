package com.cwg.egaming.web.controller;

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
public class ProposalManagementMB extends BaseBackingBean implements Serializable{

    private  static  final Logger LOGGER = LoggerFactory.getLogger(ProposalManagementMB.class);
    private static final String ENTITY_URL = "/ss/eoi-registration";

    @Autowired private PolicyOperationService policyTypeService;
    @Autowired private DocumentOperationService documentOperationService;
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
    @Getter@Setter private String applicationFormId;
    @Getter@Setter private String reviewType;


    //====================================================//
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



    /****************************************************
     * Page Initialization Activity
     ***************************************************/
    public void initList(){
        if(policyTypeService != null) {
            Optional<List<PolicyTypeDto>> listOptional
                    = policyTypeService.retrievePolicyTypeWithFormDefinitionByName(AppConstant.DocumentType.TENDER_RFP);

            this.policyTypeDtoList = (listOptional.isPresent())?
                    listOptional.get()
                    :new ArrayList<>();

            LOGGER.info("**** A total of {} Tender Document Type(s) was/were defined ****",this.policyTypeDtoList.size());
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

            LOGGER.info("All Applications {}", customApplicationDtoList.size());
        }catch (Exception ex) {
            LOGGER.error("Invalid Request: {}", ex.getLocalizedMessage());
            redirect("/");
        }
    }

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


    /*************************************************
     * Event Handlers
     * @param event
     **************************************************/

    public void onUploadPolicyTypeDtoSelected(PolicyTypeDto aPolicyType) {
        LOGGER.info("Selected Document Type with name {}", aPolicyType.getName());
        this.policyTypeDto = aPolicyType;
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


    private Object removeExtraQuote(Object object) {
        if(object == null) return object;

        return object.toString().replaceAll("\"","");
    }

}
