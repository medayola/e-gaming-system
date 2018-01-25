package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.dto.*;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.domain.util.EncDec;
import com.cwg.egaming.service.custom.*;
import com.cwg.egaming.service.dto.*;
import com.cwg.egaming.web.util.BaseBackingBean;
import lombok.Getter;
import lombok.Setter;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.UploadedFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import javax.annotation.ManagedBean;
import java.io.File;
import java.io.Serializable;
import java.util.*;


/**
 * PreAgentRegController by JCodeGenTool v1.2
 *
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 */
@ManagedBean
@Component
@Scope("view")
public class PreAgentRegMB extends BaseBackingBean implements Serializable {

    private static final Logger LOGGER = LoggerFactory.getLogger(PreAgentRegMB.class);
    private static final String ENTITY_URL = "/app/agent";
    private static final String SELF_ENTITY_URL = "/ss/registration";



    @Autowired private AgentOperationService agentOperationService;
    @Autowired private DocumentOperationService documentOperationService;
    @Autowired private ReviewerOperationService reviewerOperationService;
    @Autowired private FileUploadManagerService fileUploadManagerService;
    @Autowired private UserOperationService userOperationService;
    @Autowired private PolicyOperationService policyTypeService;

    @Getter@Setter private PreAgentRegDto preAgentRegDto;

//    @Getter@Setter private PolicyTypeDto policyTypeDto;
    @Getter@Setter private PreAgentRegDto selectedPreAgentRegDto;
    @Getter@Setter private List<PreAgentRegDto> preAgentRegDtoList;
    @Getter@Setter private List<AgentTypeDto> agentTypeList;
    @Getter@Setter private List<CustomAgentDto> customAgentDtos;
    @Getter@Setter private CustomAgentDto selectedCustomAgentDtos;


    @Getter@Setter private AgentRegStatusDto agentRegStatusDto;
    @Getter@Setter private AgentRegStatusDto selectedAgentRegStatusDto;
    @Getter@Setter private List<AgentRegStatusDto> agentRegStatusDtoList;

    @Getter@Setter private List<UploadedDocumentDto> uploadedDocumentDtoList;
    @Getter@Setter private UploadedDocumentDto uploadedDocumentDto;
    @Getter@Setter private String preAgentRegId;
    @Getter@Setter private String reviewType;

    @Getter@Setter private List<CustomAttachmentDto> customAttachmentDtoList;
    @Getter@Setter private CustomAttachmentDto selectedCustomAttachmentDto;
    @Getter@Setter private List<String> boardMembers;
    @Getter@Setter private UploadedFile uploadedFile;
    @Getter@Setter private PaymentDto paymentDto;
    @Getter@Setter private AppUserDto appUserDto;
    @Getter@Setter private CustomUserDto customUserDto;

    @Getter@Setter private Map<String, Object> bankDtoMap;
    @Getter@Setter private Map<String, Object> companyTypeMap;
    @Getter@Setter private Map<String, Object> agentTypeMap;
    @Getter@Setter private String bankId;
    @Getter@Setter private String policyId;
    @Getter@Setter private String policyName;
    @Getter@Setter private String companyTypeId;
    @Getter@Setter private String agentTypeId;

    //====================================================//
    @Getter@Setter private AgentTypeDto agentTypeDto;
    @Getter@Setter private Map<String, Object> policyTypeMap;

    @Getter@Setter private PolicyTypeDto policyType;
    //@Getter@Setter private String agentTypeName;
    @Getter@Setter private String fileName;
    @Getter@Setter private String directory;
    @Getter@Setter private boolean newAndEditBtn = true;
    @Getter@Setter private boolean formShown;
    @Getter@Setter private String searchEntry;
    @Getter@Setter private String userComment;
    @Getter private String fullFilePath;
    @Getter private String companyLogo;
    @Getter private int totalRequiredDocumentCount;

    private String filePath;
    private int REVIEW_TYPE;

    @Value("${file.upload.temp.path}")
    private String fileUploadTempPath;

    @Value("${company.logo.path}")
    private String companyLogoPath;

    @Value("${filename.length}")
    private int fileNameLength;

    @Value("${default.company.logo}")
    private String defaultCompanyLogo;


    /************************************************
     * Programmatic Page Flow Implementation
     * @param pageType
     ************************************************/
    public void redirectToPage(final String pageType) {
        switch (pageType) {
            case "LIST":
                redirect(ENTITY_URL + "/registered/list");
                break;
            case "NEW":
                redirect(ENTITY_URL + "/ss/company-reg");
                break;
            case "REVIEW": {
                String entityId = (selectedPreAgentRegDto != null)
                        ? EncDec.INSTANCE.encryptAndEncode(selectedPreAgentRegDto.getId())
                        : "";
                redirect(ENTITY_URL + "/registered/review?r=" + entityId);
            }
            break;
            case "FINAL_REVIEW": {
                String entityId = (selectedPreAgentRegDto != null)
                        ? EncDec.INSTANCE.encryptAndEncode(selectedPreAgentRegDto.getId())
                        : "";
                redirect(ENTITY_URL + "/registered/final-review?r=" + entityId);
            }
            break;
        }
    }


    /****************************************************
     * Page Initialization Activity
     ***************************************************/
    public void initNew(CustomFormDto customFormDto) {
        try {
            if(customFormDto.isDefaultTemplate()) {
                addWarnMessage("This Application does not have a defined Form");
                return;
            }

            if (agentOperationService != null) {
                LOGGER.info("Search for records with the email or phone number {}", appUserDto.getEmail());

                Optional<CustomUserDto> customUserDto1
                        = userOperationService.retrieveOneAppUserByEmailOrPhone(appUserDto.getEmail());
                customUserDto = customUserDto1.isPresent()?customUserDto1.get():CustomUserDto.builder().build();

                Optional<PreAgentRegDto> preAgentRegDtoOptional
                        = agentOperationService.retrieveOneAgentByEmailOrPhone(appUserDto.getEmail());

                LOGGER.info("*** Initialize New Agent Registration Object ***");
                this.preAgentRegDto = (preAgentRegDtoOptional.isPresent())?preAgentRegDtoOptional.get():
                        PreAgentRegDto.builder()
                        .companyLogo(defaultCompanyLogo)
                        .bankId(getDefaultBank())
//                        .email(appUserDto.getEmail())
                        .phoneNumber(appUserDto.getEmail())
                        .build();

                initializeDocumentTypeAndItsAttachment();

                boardMembers = new ArrayList<>();
                directory = UUID.randomUUID().toString();
                filePath = "";
                buildDropdown();
                buildDropDownOnSelection();

            } else
                redirect("/");
        } catch (Exception ex) {
            ex.printStackTrace();
            LOGGER.info("*** Wrong/No Registration Type Selected ***");
            redirect("/");
        }
    }

    public void initReg() {
        LOGGER.info("*** Initializing User mail object ***");
        appUserDto = AppUserDto.builder().build();
    }

    private void initializeDocumentTypeAndItsAttachment() {
        LOGGER.info("*** Decrypting and decoding document type ID ***");
        policyId = decryptAndDecodeItem(preAgentRegId);
        LOGGER.info("*** Retrieving the selected Document Type ***");
        onPolicyTypeSelected();
        LOGGER.info("*** Finished Document Type Retrieval and Initializing the associated attachment ***");
        onDocumentTypeSelected();
        LOGGER.info("*** Finished initializing the attachment for the selected Document Type ***");
    }

    public void initNewLogin(){
        this.paymentDto = PaymentDto.builder().build();
        LOGGER.info("New Payment Created Successfully");
    }


    public void initReviewalList() {
        try {
            if (agentOperationService != null) {
                Optional<List<PreAgentRegDto>> preAgentRegDtoListOptional;
                Optional<List<CustomAgentDto>> preCustomAgentDtoListOptional = Optional.empty();

                switch (reviewType) {
                    case "REVIEW":
                        preAgentRegDtoListOptional = agentOperationService
                                .retrieveAllAgentRegistrationByStatus(AppConstant.RegistrationStatus.PENDING);
                        ;
                        break;
                    case "FINAL_REVIEW":
                        preAgentRegDtoListOptional = agentOperationService
                                .retrieveAllAgentRegistrationByStatus(AppConstant.RegistrationStatus.REVIEW);
                        ;
                        break;
                    case "AP":
                        preAgentRegDtoListOptional = agentOperationService
                                .retrieveAllAgentRegistrationByStatus(AppConstant.RegistrationStatus.APPROVE);
                        ;
                        break;
                    case "DC":
                        preAgentRegDtoListOptional = agentOperationService
                                .retrieveAllAgentRegistrationByStatus(AppConstant.RegistrationStatus.DECLINE);
                        ;
                        break;
                    default:
                        preCustomAgentDtoListOptional = agentOperationService
                                .retrieveAllCustomAgentRegistration();

                }

                this.customAgentDtos = (preCustomAgentDtoListOptional.isPresent()) ?
                        preCustomAgentDtoListOptional.get() : new ArrayList<>();

                /*this.preAgentRegDtoList = (preAgentRegDtoListOptional.isPresent()) ?
                        preAgentRegDtoListOptional.get() : new ArrayList<>();

                */

            }
        } catch (Exception ex) {
            LOGGER.error("\n*** Could not Load Page. ***\nCause: {}", ex.getLocalizedMessage());
            ex.printStackTrace();
            redirect("/welcome");
        }
    }

    public void initReviewalProcess() {
        if (agentOperationService != null) {
            Optional<PreAgentRegDto> preAgentRegDtoOptional = agentOperationService.retrieveOneAgentRegistration(
                    EncDec.INSTANCE.decodeAndDecrypt(preAgentRegId));

            if (preAgentRegDtoOptional.isPresent()) {
                this.preAgentRegDto = preAgentRegDtoOptional.get();
                initAgentAttachment(this.preAgentRegDto);
            } else
                this.preAgentRegDto = PreAgentRegDto.builder().build();
        }
    }

    public void saveReview(int actionType, String actionName) {
        LOGGER.info("ActionType (1-Approved 2-Decline) {}\nUser Comments {} ", actionType, userComment);

        fullFilePath = (fullFilePath != null) ? (getWebAppFilePath(fileUploadTempPath)
                + File.separator + getCurrentAppUserDto().getCurrentUserId())
                : fullFilePath;

        Optional<PreAgentRegDto> agentRegDto = null;
        try {
            agentRegDto = reviewerOperationService.saveAgentRegistrationReview(
                    preAgentRegDto, actionType, userComment, fullFilePath, getCurrentAppUserDto());
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (agentRegDto.isPresent()) {
            addInfoMessage("Your Review has been successfully submitted");
            redirect(ENTITY_URL + "/registered/list?rt=" + actionName);
        }
    }

    public void saveNewEntity(List<FormGroup> formGroupList, PolicyTypeDto policyTypeDto1) {
        if (agentOperationService != null && documentOperationService != null &&
                this.preAgentRegDto != null) {

            try {
                policyType = policyTypeDto1;
                LOGGER.info("*** Selected Application Type {} ***", policyType);

                if (preAgentRegDto.getSelectedDate() == null) preAgentRegDto.setSelectedDate( new Date());
                LOGGER.info(" EstablishmentYear {}", preAgentRegDto.getSelectedDate());

                if (boardMembers != null) {
                    LOGGER.info(" Board Members {}", boardMembers);
                    preAgentRegDto.setBoardMembers(agentOperationService.convertListToString(boardMembers));
                }

                // Validate attached document
                int documentUploadCount = documentOperationService
                        .validateAttachedDocument(customAttachmentDtoList, totalRequiredDocumentCount);
                if (documentUploadCount > 0) {
                    addErrorMessage("Please Attach the "+ documentUploadCount +"missing file(s)!");
                    return;
                }

                LOGGER.info("*** About Registering the Agent {} *** ", preAgentRegDto.getProfileName());
                Optional<PreAgentRegDto> entity = agentOperationService.registerNewAgent(this.filePath, preAgentRegDto,
                        formGroupList,
                        customAttachmentDtoList,
                        policyType,
                        getCurrentAppUserDTO());
                LOGGER.info("*** Finished Registering the Agent {} ***", preAgentRegDto.getProfileName()
                        + entity.isPresent());

                if (entity.isPresent()) {
                    addInfoMessage("The New " + entity.get().getProfileName() + " Details (" +
                            entity.get().getProfileName() + ") was Successfully registered!");

                    if(policyType.getApplicationFee().longValue() > 0L) initiatePayment(entity.get(), policyType);
                    else redirect(SELF_ENTITY_URL + "?t="+ encryptAndEncodeItem(policyType.getId()) );

                }else addErrorMessage("We're sorry Your details cannot be submitted at this time");

            } catch (Exception e) {
                e.printStackTrace();
            }
//           LOGGER.info("Will finish this this night!");
        }
    }

    /*public void saveNewEntity() {
        if (agentOperationService != null && documentOperationService != null &&
                this.preAgentRegDto != null) {

            try {

                if (preAgentRegDto.getSelectedDate() == null) preAgentRegDto.setSelectedDate( new Date());
                LOGGER.info(" EstablishmentYear {}", preAgentRegDto.getSelectedDate());

                if (boardMembers != null) {
                    LOGGER.info(" Board Members {}", boardMembers);
                    preAgentRegDto.setBoardMembers(agentOperationService.convertListToString(boardMembers));
                }

                // Validate attached document
                if (!documentOperationService.validateAttachedDocument(customAttachmentDtoList)) {
                    addErrorMessage("Please Attach the missing file(s)!");
                    return;
                }

                LOGGER.info("*** About Registering the Agent {} *** ", preAgentRegDto.getProfileName());
                Optional<PreAgentRegDto> entity = agentOperationService.registerNewAgent(this.filePath, preAgentRegDto,
                        customAttachmentDtoList, getCurrentAppUserDTO());
                LOGGER.info("*** Finished Registering the Agent {} ***", preAgentRegDto.getProfileName());

                if (entity.isPresent()) {
                    addInfoMessage("The New " + agentTypeDto.getName() + " Details (" +
                            entity.get().getProfileName() + ") was Successfully registered!");

                    if(policyType.getApplicationFee().longValue() >= 0L) initiatePayment(entity.get(), policyType);
                    else redirect(SELF_ENTITY_URL + "?t="+ encryptAndEncodeItem(policyType.getId()) );

                }

            } catch (Exception e) {
                e.printStackTrace();
            }
           LOGGER.info("Will finish this this night!");
        }
    }

    */
    private void initiatePayment(PreAgentRegDto entity, PolicyTypeDto policyType) {

        CustomerDetailDto customerDetailDto= CustomerDetailDto.builder()
                .customerId(entity.getId())
                .customerEmail(entity.getEmail())
                .customerName(entity.getProfileName())
                .customerPhone(entity.getPhoneNumber())
                .customerAddress(entity.getAddress())
                .build();

        ProductDetailDto productDetailDto= ProductDetailDto.builder()
                .productId(entity.getId())
//                .productCode(policyType.getId().substring(0, 11))
                .productCode(policyType.getId())
                .productDescription(policyType.getDescription())
                .productName(policyType.getName())
                .productPrice(policyType.getApplicationFee())
                .build();

        CustomerProductDetailsDto customerProductDetailsDto= CustomerProductDetailsDto.builder()
                .customerDetails(customerDetailDto)
                .productDetails(productDetailDto)
                .build();

        addToSession(entity.getId(),customerProductDetailsDto);
        redirect(new StringBuilder(PUBLIC_PAYMENT_SELECTION_PAGE)
                .append(entity.getId())
                .toString());
    }

    /*************************************************
     * Event Handlers
     * @param
     **************************************************/
    public void buildDropdown() {
        LOGGER.info("*** Build Dropdown for Bank/CompanyType/Agent Type ***");
        bankDtoMap = new HashMap<>();
//        companyTypeMap = new HashMap<>();
        policyTypeMap = new HashMap<>();
        agentTypeMap = new HashMap<>();

        // Retrieve a list of the businessType/Bank
        List<BankDto> bankDtoList = agentOperationService.retrieveAllBank();

//        List<CompanyTypeDto> companyTypeDtoList =
//                agentOperationService.retrieveCompanyTypeByDocumentCategory(agentTypeDto.getName());
//                        policyType.getDocumentCategoryName());

        Optional<List<PolicyTypeDto>> policyTypeDto = policyTypeService.retrieveAllPolicyType();

        Optional<List<AgentTypeDto>> agentTypeDtoList = agentOperationService.retrieveAllAgentType();

        for (BankDto bt : bankDtoList)
            bankDtoMap.put(bt.getName(), bt.getId());

//        for (CompanyTypeDto ctd : companyTypeDtoList)
//            companyTypeMap.put(ctd.getName(), ctd.getId());

        for (PolicyTypeDto bt : policyTypeDto.get())
            policyTypeMap.put(bt.getName(), bt.getId());

        for (AgentTypeDto bt : agentTypeDtoList.get())
            agentTypeMap.put(bt.getName(), bt.getId());

    }

    private void buildDropDownOnSelection() {
        companyTypeMap = new HashMap<>();

        List<CompanyTypeDto> companyTypeDtoList =
                agentOperationService.retrieveCompanyTypeByDocumentCategory(policyType.getDocumentCategoryName());
        LOGGER.info("*** CompanyType Type {} ***", companyTypeDtoList.size());

        for (CompanyTypeDto ctd : companyTypeDtoList)
            companyTypeMap.put(ctd.getName(), ctd.getId());
    }

    public void onAgentTypeselected() {
        Optional<AgentTypeDto> agentTypeDto1 = agentOperationService.retrieveOneAgentType(agentTypeId);

        agentTypeDto = agentTypeDto1.isPresent()?agentTypeDto1.get():AgentTypeDto.builder().build();
        LOGGER.info("Agent Type Retrieved {}",agentTypeDto.getName());

        buildDropDownOnSelection();

        /*Optional<SystemAttachmentDto> systemAttachmentDto = documentOperationService.
                retrieveOneDocumentByAgentType(agentTypeId);

        Optional<List<CustomAttachmentDto>> customAttachmentDtoListOptional =
                documentOperationService.retrieveAttachmentByTypeId((systemAttachmentDto.isPresent())?
                        systemAttachmentDto.get().getId():"");

        this.customAttachmentDtoList = customAttachmentDtoListOptional.isPresent()?
                customAttachmentDtoListOptional.get():new ArrayList<>();*/
    }

    public void onDocumentTypeSelected() {
        totalRequiredDocumentCount = 0;

        Optional<List<CustomAttachmentDto>> customAttachmentDtoListOptional =
                documentOperationService.retrieveAttachmentByTypeId((policyId != null)?
                        policyId:"");

        this.customAttachmentDtoList = customAttachmentDtoListOptional.isPresent()?
                customAttachmentDtoListOptional.get():new ArrayList<>();

        // Get the total attachment mark as required if any
        this.customAttachmentDtoList.forEach(cad -> {
            if(cad.getAttachmentDto().isRequiredDoc()) totalRequiredDocumentCount++;
        });

    }



    public void onPreAgentRegDtoSelected(PreAgentRegDto preAgentRegDto1) {
        this.selectedPreAgentRegDto = preAgentRegDto1;
        redirectToPage(reviewType);
    }

    public void uploadImage(FileUploadEvent event) {
        LOGGER.info("*****************************************************************************************");
        UploadedFile file = event.getFile();

        if (file != null) {
            LOGGER.info("Start Logo Uploading...");
            int index = file.getFileName().lastIndexOf('.');
            String path = getWebAppFilePath(companyLogoPath);

            if (preAgentRegDto.getProfileName() == null || preAgentRegDto.getProfileName().isEmpty()) {
//                    || preAgentRegDto.getRcNo() == null || preAgentRegDto.getRcNo().isEmpty()) {
                addErrorMessage("Please Enter Company Profile and Registered Number! ");
                return;
            }

            String logoFileName = preAgentRegDto.getProfileName().replace(" ", "")
                    .concat("_").concat(preAgentRegDto.getRcNo());

            try {
                Optional<String> fileName = fileUploadManagerService.saveSelectedImageFile(file.getInputstream(),
                        path, logoFileName, file.getFileName().substring(index));

                if (fileName.isPresent()) {
                    addInfoMessage("The Selected Logo " + file.getFileName() + " was successfully uploaded.");
                    this.preAgentRegDto.setCompanyLogo(fileName.get());
                    companyLogo = fileName.get();

                } else
                    addInfoMessage("The File " + file.getFileName() + "could not be uploaded.");

            } catch (Exception ioe) {
                ioe.printStackTrace();
            }
            LOGGER.info("Finished Uploading...");
        }

    }

    public void onToggleShowAppForm() {
        formShown = !formShown;
    }

    public void upload(FileUploadEvent event) {
        uploadedFile = event.getFile();

        LOGGER.info("About Uploading...{}", uploadedFile);
        if (uploadedFile != null) {

            String filePath = getWebAppFilePath(fileUploadTempPath);
            fileName = uploadedFile.getFileName();
            LOGGER.info("*** FileName {} ***", fileName);

            if (fileName.length() > fileNameLength) {
                addErrorMessage("The Name of the chosen file is too long!");
                return;
            }

            String oldFileName = "";
            String newDir = filePath + File.separator + directory;
            int index = -1; // This variable will be used while changing an existing or already uploaded file
            if (selectedCustomAttachmentDto.getFileName() != null)
                oldFileName = selectedCustomAttachmentDto.getFileName();

            try {
                Optional<String> createdFile = fileUploadManagerService.saveSelectedDocument(
                        uploadedFile.getInputstream(), newDir, fileName, oldFileName);

                if (!createdFile.isPresent()) {
                    addErrorMessage("The file with the name, " + fileName + " Already Exist");
                    return;
                }

                // Get the location for the selected AttachmentDto
                index = customAttachmentDtoList.indexOf(selectedCustomAttachmentDto);
                // Set the fileName to the FileName of the CustomAttachmentDto
                selectedCustomAttachmentDto.setFileName(fileName);
                customAttachmentDtoList.set(index, selectedCustomAttachmentDto);

                this.filePath = newDir;

            } catch (Exception e) {
                e.printStackTrace();
            }

            addInfoMessage("Successful" + uploadedFile.getFileName() + " is uploaded.");
        } else
            LOGGER.info("*** Could not upload the file!");
    }

    private void initAgentAttachment(PreAgentRegDto preAgentRegDto) {

        Optional<List<UploadedDocumentDto>> uploadedDocumentDtoList1 =
                documentOperationService.retrieveAttachedDocument(preAgentRegDto.getId());

        uploadedDocumentDtoList = (uploadedDocumentDtoList1.isPresent()) ?
                uploadedDocumentDtoList1.get()
                : new ArrayList<>();

        uploadedDocumentDto = UploadedDocumentDto.builder().build();

        LOGGER.info("*** Agent has {} document(s) attached", uploadedDocumentDtoList.size());
    }

    private String getDefaultBank() {
        String strBankId = "";
        this.bankId = "";
        Optional<BankDto> bankDto =
                agentOperationService.retrieveOneBank(AppConstant.StakeholderType.DEFAULT_BANK);
        if((bankDto.isPresent())) {
            strBankId = bankDto.get().getId();
            this.bankId = bankDto.get().getName();
        }
        return strBankId;
    }

    public void onViewSelectedFile(UploadedDocumentDto documentDto) {
        LOGGER.info("*** Building and Viewing Document ***");
        this.uploadedDocumentDto = documentDto;
        fullFilePath = getWebAppFilePath(fileUploadTempPath);

        fullFilePath += File.separator + getCurrentAppUserDto().getCurrentUserId();

        // Prevent White Space in File Names
        String fileName = documentDto.getName().replace(" ", "_");

        Optional<File> file = documentOperationService.makeUserTempFile(fileName, fullFilePath,
                documentDto.getFileDocumentId());

        if (file.isPresent()) {
            fullFilePath = getCurrentAppUserDto().getCurrentUserId() + File.separator + file.get().getName();
            LOGGER.info("*** {} File was successfully built ***\n*** Path: {} ***",
                    fileName, fullFilePath);
        } else
            LOGGER.info("*** File could not be built ***");

    }

    public void onCompanyTypeSelected() {
        Optional<CompanyTypeDto> companyTypeDto =
                agentOperationService.retrieveOneCompanyType(preAgentRegDto.getCompanyTypeId());
        companyTypeId = (companyTypeDto.isPresent()) ? companyTypeDto.get().getName() : "";
    }

    public void onBankSelected() {
        Optional<BankDto> bankDto =
                agentOperationService.retrieveOneBank(preAgentRegDto.getBankId());
        bankId = (bankDto.isPresent()) ? bankDto.get().getName() : "";
    }

    public void onPolicyTypeSelected() {
        Optional<PolicyTypeDto> policyTypeDto =
                policyTypeService.retrievePolicyTypeById(policyId);
        policyType = (policyTypeDto.isPresent()) ? policyTypeDto.get() : PolicyTypeDto.builder().build();

        LOGGER.info("*** Policy Type {} ***", policyType.getName());
    }

    public void filterList() {

        if (searchEntry == null || searchEntry.isEmpty()) {
            initReviewalList();
            return;
        }

        Optional<List<PreAgentRegDto>> agentRegDtoList;
        switch (reviewType) {
            case "REVIEW":
                agentRegDtoList = agentOperationService
                        .searchForAgentRegDto(searchEntry, AppConstant.RegistrationStatus.PENDING);
                break;
            case "FINAL_REVIEW":
                agentRegDtoList = agentOperationService
                        .searchForAgentRegDto(searchEntry, AppConstant.RegistrationStatus.REVIEW);
                break;
            case "AP":
                agentRegDtoList = agentOperationService
                        .searchForAgentRegDto(searchEntry, AppConstant.RegistrationStatus.APPROVE);
                break;
            case "DC":
                agentRegDtoList = agentOperationService
                        .searchForAgentRegDto(searchEntry, AppConstant.RegistrationStatus.DECLINE);
                break;
            default:
                agentRegDtoList = agentOperationService
                        .searchForAgentRegDtoByProfileName(searchEntry);
        }

        this.preAgentRegDtoList = agentRegDtoList.get();
    }

    public void filterByOperator() {


        if(searchEntry == null || searchEntry.isEmpty()) {
            initReviewalList();
            return;
        }

        Optional<List<AgentTypeDto>> agentType = agentOperationService.searchAgentType(searchEntry);

        this.agentTypeList = agentType.get();
    }

    public static void main(String[] args) {
        System.out.println(EncDec.INSTANCE.encryptAndEncode("88413EA86B0F4B53A7492899019FACA5"));
    }

}
