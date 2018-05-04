package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.dto.*;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.domain.util.EncDec;
import com.cwg.egaming.service.custom.*;
import com.cwg.egaming.service.dto.*;
import com.cwg.egaming.service.dto.model.TaskResult;
import com.cwg.egaming.service.dto.service.GenericMailDto;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;
import com.cwg.egaming.web.dto.ActivationBoxDto;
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
import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.validator.ValidatorException;
import java.io.File;
import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;


/**
 * ProposalManagementController by JCodeGenTool v1.2
 *
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 */
@ManagedBean
@Component
@Scope("view")
public class ProposalManagementMB extends BaseBackingBean implements Serializable {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProposalManagementMB.class);
    private static final String ENTITY_URL = "/ss/eoi-registration";



    @Autowired private AgentOperationService agentOperationService;
    @Autowired private DocumentOperationService documentOperationService;
    @Autowired private FileUploadManagerService fileUploadManagerService;
    @Autowired private UserOperationService userOperationService;
    @Autowired private PolicyOperationService policyTypeService;
    @Autowired private UtilOperationService utilOperationService;
    @Autowired private NotificationService notificationService;
    @Autowired private WorkflowOperationService workflowOperationService;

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
    @Getter@Setter private String fileName;
    @Getter@Setter private String directory;
    @Getter@Setter private boolean newAndEditBtn = true;
    @Getter@Setter private boolean formShown;
    @Getter@Setter private String searchEntry;
    @Getter@Setter private String userComment;
    @Getter@Setter private List<Integer> activationBox;
    @Getter@Setter private List<ActivationBoxDto> activationBoxDtoList;
    @Getter@Setter private int noOfActivationBoxes = 6; // Externalize later
    @Getter private String companyLogo;
    @Getter private int totalRequiredDocumentCount;
    @Getter private boolean mailSent;

    private String filePath;
    private String confirmCode;

    @Value("${file.upload.temp.path}")
    private String fileUploadTempPath;

    @Value("${company.logo.path}")
    private String companyLogoPath;

    @Value("${filename.length}")
    private int fileNameLength;

    @Value("${default.company.logo}")
    private String defaultCompanyLogo;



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
                        .phoneNumber(appUserDto.getEmail())
//                        .selectedDate(new Date())
                        .build();

                if(preAgentRegDtoOptional.isPresent())
                    this.preAgentRegDto.setSelectedDate(
                        AppConstant.simpleDateFormat.parse(this.preAgentRegDto.getEstablishmentYear()+"-02-01"));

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
        LOGGER.info("*** Initializing User object ***");
        appUserDto = AppUserDto.builder().build();

        preAgentRegDto = PreAgentRegDto.builder()
                .companyLogo(defaultCompanyLogo)
                .bankId(getDefaultBank())
                .companyTypeId(getDefaultCompanyType())
                .build();

        filePath = "";

        activationBoxDtoList = new ArrayList();
        for(int index = 0; index < noOfActivationBoxes; index++)
            activationBoxDtoList.add(ActivationBoxDto.builder().build());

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

    public void verifyEmailAndPhoneNoEntry(FacesContext context, UIComponent component, Object value) {

        if(value == null) return;

        LOGGER.info("Email {} and Phone Number {}", preAgentRegDto.getEmail(), preAgentRegDto.getPhoneNumber());
        String searchValue = value.toString();

        try {

            if( utilOperationService.verifyContactExistence(searchValue, searchValue,
                    AppConstant.EntityType.USER_EMAIL_OR_PHONE).isPresent()) {
                FacesMessage message = new FacesMessage("The entry "+searchValue+" Already Exist!");
                message.setSeverity(FacesMessage.SEVERITY_ERROR);

                context.addMessage(component.getClientId(context), message);
                throw new ValidatorException(message);
            }

        } catch (ModelAlreadyExistException e) {
            addErrorMessage("This Email or Phone number has been used!");
        }
    }

    public void verifyUserEmail() {

        LOGGER.info("*** Verifying User Email ***");

        if(preAgentRegDto != null && preAgentRegDto.getEmail() != null) {

            //verifyEmailAndPhoneNoEntry();

            // Generate a confirmation code
            confirmCode = utilOperationService.generateConfirmationCode(noOfActivationBoxes);
            LOGGER.info("Confirmation Code {}", confirmCode);

            // Use the notification Service here to send the user a confirmation code
            try {
                List<String> recipientList = new ArrayList<>();
                Map<String, String> optionalData = new HashMap<>();

                recipientList.add(preAgentRegDto.getEmail());

                optionalData.put("firstName", preAgentRegDto.getProfileName());
                optionalData.put("token", confirmCode);

                GenericMailDto genericMailDto = GenericMailDto.builder()
                        .countryId(AppConstant.CountryConstant.NIGERIA)
                        .emailBody(preAgentRegDto.getProfileName())
                        .emailRecipients(recipientList)
                        .emailSubject("Email Confirmation Code")
                        .extraObject(optionalData)
                        .messageId(UUID.randomUUID().toString())
                        .notificationTemplateType(AppConstant.NotificationTemplateType.EMAIL_CONFIRMATION_CODE)
                        .build();

                LOGGER.info("**** SENDING CONFIRMATION CODE ****");
                notificationService.sendMail(genericMailDto);
                LOGGER.info("**** CONFIRMATION CODE SENT ****");
                // Display the confirmation Box
                mailSent = true;

            } catch (InterruptedException e) {
                e.printStackTrace();
                addErrorMessage("SORRY! We could not verify your mail at this time!");
            }

        }

    }

    public void saveNewEntry(List<FormGroup> formGroupList, PolicyTypeDto policyTypeDto1) {
        if (agentOperationService != null && documentOperationService != null &&
                this.preAgentRegDto != null) {

            try {
                policyType = policyTypeDto1;
                LOGGER.info("*** Selected Application Type {} ***", policyType);

                this.preAgentRegDto.setSelectedDate( new Date());
                LOGGER.info(" EstablishmentYear {}", preAgentRegDto.getSelectedDate());
                this.preAgentRegDto.setCompanyTypeId(getDefaultCompanyType());

                // Check for Availability of Attached Document Requirement
                customAttachmentDtoList = (customAttachmentDtoList != null)? customAttachmentDtoList : new ArrayList<>();

                // Validate attached document
                int documentUploadCount = documentOperationService
                        .validateAttachedDocument(customAttachmentDtoList, totalRequiredDocumentCount);
                if (documentUploadCount > 0) {
                    addErrorMessage("Please Attach the "+ documentUploadCount +"missing file(s)!");
                    return;
                }

                LOGGER.info("*** About Registering the Agent {} *** ", this.preAgentRegDto.getProfileName());

                Optional<ApplicationFormDto> entity = agentOperationService.createNewApplication(this.filePath,
                        this.preAgentRegDto,
                        formGroupList,
                        customAttachmentDtoList,
                        policyType,
                        getCurrentAppUserDTO());


                LOGGER.info("*** Finished Registering the Agent Application for {} ***", preAgentRegDto.getProfileName()
                        + entity.isPresent());

                if (entity.isPresent()) {
                    addInfoMessage("The New " + preAgentRegDto.getProfileName() + " Application Details for (" +
                            policyType.getName() + ") was Successfully!");

                    // Initiate the workflow
                    Optional<TaskResult> taskResultOptional
                            = workflowOperationService.runWorkflow(entity, getCurrentAppUserDTO());

                    boolean proceed = (taskResultOptional.isPresent())?
                            taskResultOptional.get().isNextUserFormRequired() : false;

                    if(proceed) displayPaymentPage(entity);
                    else redirect(ENTITY_URL + "?t="+ encryptAndEncodeItem(policyType.getId()) );

                }else addErrorMessage("We're sorry Your details cannot be submitted at this time");

            } catch (Exception e) {
                e.printStackTrace();
            }

        }
    }

    private void displayPaymentPage(Optional<ApplicationFormDto> entity) {
        redirect(new StringBuilder(PUBLIC_PAYMENT_INITIALIZATION_PAGE)
                .append(encryptAndEncodeItem(entity.get().getId()))
                .toString());
    }

    /*************************************************
     * Event Handlers
     * @param
     **************************************************/
    public void buildDropdown() {
        LOGGER.info("*** Build Dropdown for Bank/CompanyType/Agent Type ***");
//        companyTypeMap = new HashMap<>();
        policyTypeMap = new HashMap<>();
        agentTypeMap = new HashMap<>();

        Optional<List<PolicyTypeDto>> policyTypeDto = policyTypeService.retrieveAllPolicyType();

        Optional<List<AgentTypeDto>> agentTypeDtoList = agentOperationService.retrieveAllAgentType();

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

    public void proceedToPayment(List<FormGroup> formGroupList, PolicyTypeDto policyTypeDto1) {

        LOGGER.info("*** PROCEED TO PAYMENT METHOD FIRED ****");

        String userEntry = "", findStr = " ", replacement = "";

        for(ActivationBoxDto activationBoxDto : activationBoxDtoList)
            userEntry += "" + activationBoxDto.getIntegerValue();

        if(confirmCode.replaceAll(findStr, replacement).equals(userEntry)){

            LOGGER.info("**** Correct Confirmation Code Entered **** ");

            // Call the Save method here
            saveNewEntry(formGroupList, policyTypeDto1);
        }else addErrorMessage("Invalid Confirmation code entered.");


    }

    public void resetValidation() {
        mailSent = false;
    }

    public void onAgentTypeselected() {
        Optional<AgentTypeDto> agentTypeDto1 = agentOperationService.retrieveOneAgentType(agentTypeId);

        agentTypeDto = agentTypeDto1.isPresent()?agentTypeDto1.get():AgentTypeDto.builder().build();
        LOGGER.info("Agent Type Retrieved {}",agentTypeDto.getName());

        buildDropDownOnSelection();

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
                    .concat("_").concat(preAgentRegDto.getPhoneNumber());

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

    private String getDefaultCompanyType() {

        List<CompanyTypeDto> companyTypeDtoList =
                agentOperationService.retrieveAllCompanyTypeByAgentTypeId(AppConstant.StakeholderType.DEFAULT_COMPANY_TYPE);


        return (!companyTypeDtoList.isEmpty()) ? companyTypeDtoList.get(0).getId() : "";
    }

    public void onCompanyTypeSelected() {
        Optional<CompanyTypeDto> companyTypeDto =
                agentOperationService.retrieveOneCompanyType(preAgentRegDto.getCompanyTypeId());
        companyTypeId = (companyTypeDto.isPresent()) ? companyTypeDto.get().getName() : "";
    }

    public void onPolicyTypeSelected() {
        Optional<PolicyTypeDto> policyTypeDto =
                policyTypeService.retrievePolicyTypeById(policyId);
        policyType = (policyTypeDto.isPresent()) ? policyTypeDto.get() : PolicyTypeDto.builder().build();

        LOGGER.info("*** Policy Type {} ***", policyType.getName());
    }

    public void filterByOperator() {


        if(searchEntry == null || searchEntry.isEmpty()) {
            return;
        }

        Optional<List<AgentTypeDto>> agentType = agentOperationService.searchAgentType(searchEntry);

        this.agentTypeList = agentType.get();
    }

}
