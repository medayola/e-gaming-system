package com.cwg.egaming.web.controller;

import com.cwg.egaming.domain.dto.ApplicationFormDto;
import com.cwg.egaming.domain.dto.CartDto;
import com.cwg.egaming.domain.dto.PolicyTypeDto;
import com.cwg.egaming.domain.dto.SignInDto;
import com.cwg.egaming.domain.util.EncDec;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.custom.PaymentOperationService;
import com.cwg.egaming.service.custom.PolicyOperationService;
import com.cwg.egaming.service.custom.TemplateOperationService;
import com.cwg.egaming.service.custom.UtilOperationService;
import com.cwg.egaming.service.dto.*;
import com.cwg.egaming.service.exception.InvalidCartContentException;
import com.cwg.egaming.web.util.BaseBackingBean;
import lombok.Getter;
import lombok.Setter;
import org.primefaces.context.RequestContext;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.UnselectEvent;
import org.primefaces.extensions.model.dynaform.DynaFormModel;
import org.primefaces.extensions.model.dynaform.DynaFormRow;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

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
public class PolicyCartMB extends BaseBackingBean implements Serializable{

    private  static  final Logger LOGGER = LoggerFactory.getLogger(PolicyTypeMB.class);
    private  static final String ENTITY_URL = "/app/setting/policy/type";
    private static final String POLICY_URL = "/policy/buyPolicy";

    @Autowired
    private PolicyOperationService policyTypeService;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private TemplateOperationService templateOperationService;
    @Autowired
    private UtilOperationService utilOperationService;
    @Autowired
    private PaymentOperationService paymentOperationService;

    @Getter@Setter private PolicyTypeDto policyType;
    @Getter@Setter private PolicyTypeDto selectedPolicyType;
    @Getter@Setter private List<PolicyTypeDto> policyTypeList;
    @Getter@Setter private String  policyTypeId;
    @Getter@Setter private boolean newAndEditBtn = true;
    @Getter@Setter private String searchEntry;
    @Getter@Setter private List<PolicyDetails> policyCart = new ArrayList<>();
    @Getter@Setter private List<BigDecimal> paymentList = new  ArrayList<>();
    private double totalItems = 0;
    @Getter@Setter private PolicyDetails policyDetails;
    @Getter@Setter private PolicyDetails selectedPolicyDetails;
    @Getter@Setter private boolean  readOnlyFlag = true;
    @Getter@Setter private String policyCartCode;
    @Getter@Setter private SignInDto signInDto;
    @Getter@Setter private ApplicationFormDto applicationFormDto;


    private String groupName;
    @Getter@Setter private boolean authenticated = false;
    @Getter@Setter private BigDecimal totalPayment;
    @Getter@Setter private String currentUser;
    @Getter@Setter private boolean disable;

    @Getter@Setter private CustomFormDto customFormDto;
    private DynaFormRow row;
//    @Getter private List<SelectItem> selectItems;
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
                String entityId = "policyType";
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

            this.policyTypeList = (listOptional.isPresent())?
                    listOptional.get()
                    :new ArrayList<>();
            policyCartCode = UUID.randomUUID().toString();
        }
    }

    public void initNew(){
        if (policyTypeService != null){
            LOGGER.info("*** Policy Type Object Created ***");
            this.policyType = PolicyTypeDto.builder().build();
        }
    }

    public void initEdit(){
        if (policyTypeService != null){

            Optional<PolicyTypeDto> policyTypeDto = policyTypeService.retrievePolicyTypeById(
                    EncDec.INSTANCE.decodeAndDecrypt(policyTypeId));

            this.policyType  = (policyTypeDto.isPresent())?
                    policyTypeDto.get()
                    :PolicyTypeDto.builder().build();
        }
    }

    /********************************************
     *  Page Action Implementations
     ********************************************/
    public void saveNewEntity(){
        if(policyTypeService != null && this.policyType != null){
            try {
                // Save New PolicyType Record
                LOGGER.info("Saving Policy Type Dto {} ", policyType.getName());
                Optional<PolicyTypeDto> entity = policyTypeService.createPolicyType(policyType,
                        getCurrentAppUserDto());

                if(entity.isPresent()){
                    addInfoMessage("The New Policy Type Details was Successfully Created!");
                    // Re-Initialize the PolicyType Object
                    initNew();
                    // Add the new Object to the list
                    this.policyTypeList.add(entity.get());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }


    }

    public void saveUpdatedEntity(){
        if(policyTypeService != null && this.policyType != null){
            try {

                LOGGER.info("*** About Updating Policy Type Via Dto {} *** ", policyType.getName());
                Optional<PolicyTypeDto> entity = policyTypeService.modifyPolicyType(policyType,
                        getCurrentAppUserDto());
                if(entity.isPresent()){
                    addInfoMessage("The Policy Type Details was Successfully Updated!");

                    // Re-Initialize the PolicyType Object
                    initNew();
                    newAndEditBtn = true;
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }

    public void makePayment(){
        try {
            if(applicationFormDto != null) {
                CustomerDetailDto customerDetailDto = CustomerDetailDto.builder()
                        .customerId(getCurrentAppUserDto().getCurrentUserId())
                        .customerName(getCurrentAppUserDto().getFirstname()+" "+getCurrentAppUserDto().getLastname())
                        .customerPhone(getCurrentAppUserDto().getAppUser().getAppUserDetail().getPhoneNumber())
                        .customerEmail((getCurrentAppUserDto().getAppUser() != null)?getCurrentAppUserDto().getAppUser().getEmail():"")
                        .build();

                ProductDetailDto productDetailDto = ProductDetailDto.builder()
                        .productId(applicationFormDto.getId())
                        .productCode(applicationFormDto.getReferenceCode())
                        .productDescription(applicationFormDto.getDocumentTypeName())
                        .productName(applicationFormDto.getDocumentTypeName())
                        .productPrice(applicationFormDto.getAmount())
                        .build();

                CustomerProductDetailsDto cpdd = CustomerProductDetailsDto.builder()
                        .customerDetails(customerDetailDto)
                        .productDetails(productDetailDto)
                        .build();

                addToSession(applicationFormDto.getId(), cpdd);
                redirect("/pay/option?cref="+applicationFormDto.getId()); // Encode and encrypt the form id
            }
            LOGGER.info("Application Form Id: {}", applicationFormDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /*************************************************
     * Event Handlers
     * @param event
     **************************************************/
    public void onRowSelect(SelectEvent event) {
        PolicyTypeDto object = (PolicyTypeDto) event.getObject();
        selectedPolicyType = object;
        redirectToPage("LIST");
    }

    public void onRowUnselect(UnselectEvent event) {
        selectedPolicyType = null;
    }

    public void onEditPolicyTypeDtoSelected(PolicyTypeDto aPolicyType) {
        LOGGER.info("Editing Policy Type with name {}", aPolicyType.getName());
        this.policyType = aPolicyType;
        newAndEditBtn = false;
    }

    public void onDeletePolicyTypeDtoSelected(PolicyTypeDto aPolicyType) {

        LOGGER.info("About Deleting the Policy Type with name {}", aPolicyType.getName());
        try {
            Optional<PolicyTypeDto> ar = policyTypeService.deletePolicyType(aPolicyType);
            if(ar.isPresent())  {
                // Remove the selected Object from the list
                this.policyTypeList.remove(aPolicyType);
                addInfoMessage("The Policy Type " + aPolicyType.getName() +" was successfully removed!");
            }
            else addErrorMessage("Selected Policy Type COULD NOT be deleted");
        }catch(Exception ex) {
            ex.printStackTrace();
            addErrorMessage("The server cannot process your request at this time!");
        }
    }

    public void onPolicyTypeSelected(PolicyTypeDto entity, final String pageUrl) {
        if(entity != null)  redirect(pageUrl + EncDec.INSTANCE.encryptAndEncode(entity.getId()));
    }

    public void onPolicyTypeDtoSelected (PolicyTypeDto entity){
        createNewCart();
        if(entity == null)
            return;
        LOGGER.info(" I got here {}",entity);
        this.selectedPolicyType = entity;
        this.selectedPolicyType.setName(entity.getName() != null?entity.getName():"");
        LOGGER.info(" I Got It Here {}",selectedPolicyType);
        initForm(selectedPolicyType.getId());
    }

    public void onPolicyDetailsSelected (PolicyDetails entity){
        if(entity == null)
            return;
        LOGGER.info(" I got here {}",entity);
        this.selectedPolicyDetails = entity;
        LOGGER.info(" I Got It Here {}",selectedPolicyType);
        deleteRecord(selectedPolicyDetails);
    }

    public void addNewItem(PolicyDetails policyDetails){
        policyCart.add(policyDetails);
        totalPayment = policyCart
                .stream()
                .map(PolicyDetails::getPolicyAmount)
                .reduce(BigDecimal::add)
                .get();
        addToSession(policyCartCode,policyCart);
    }

    public void addToCart(String widgetVar) {
        boolean exist = false;
        List<PolicyDetails> list = policyCart;
        for (PolicyDetails policy : list) {
            if (policy.getSelectedPolicyId().equalsIgnoreCase(selectedPolicyType.getId())) {
                addErrorMessage("The selected policy already exist in the cart");
                return;
            }
        }

        BigDecimal premiumPayable = paymentOperationService.calculatePremium(formGroupList, selectedPolicyType.getId());

        addNewItem(PolicyDetails.builder()
                .policyCartCode(policyCartCode)
                .policyName(selectedPolicyType.getName())
                .selectedPolicyId(selectedPolicyType.getId())
                .formGroups(formGroupList)
                .policyAmount(premiumPayable)
                .build());
        addInfoMessage("New Policy added to the policy cart");
        hideWidget(widgetVar);
    }


    public void createNewCart(){
        this.policyDetails = PolicyDetails.builder().build();
        LOGGER.info("New Policy Cart Created");
    }

    public void deleteRecord(PolicyDetails policyDetails){
        policyCart.remove(policyDetails);
        addInfoMessage("Unwanted policy removed successfully");
    }

    public void saveNewPolicy(){
       try {
            Optional<CartDto> cartDto = paymentOperationService
                    .processCartDetails(Optional.of(policyCart), Optional.of(totalPayment), getCurrentAppUserDto());
            if(cartDto.isPresent()) {
                CustomerDetailDto customerDetailDto = CustomerDetailDto.builder()
                        .customerId(getCurrentAppUserDto().getCurrentUserId())
                        .customerName(getCurrentAppUserDto().getFirstname()+" "+getCurrentAppUserDto().getLastname())
                        .customerPhone(getCurrentAppUserDto().getAppUser().getAppUserDetail().getPhoneNumber())
                        .customerEmail((getCurrentAppUserDto().getAppUser() != null)?getCurrentAppUserDto().getAppUser().getEmail():"")
                        .build();

                ProductDetailDto productDetailDto = ProductDetailDto.builder()
                        .productId(cartDto.get().getId())
                        .productCode(policyCart.get(0).getSelectedPolicyId())
                        .productDescription(policyCart.get(0).getPolicyName())
                        .productName(policyCart.get(0).getPolicyName())
                        .productPrice(totalPayment)
                        .build();

                CustomerProductDetailsDto cpdd = CustomerProductDetailsDto.builder()
                        .customerDetails(customerDetailDto)
                        .productDetails(productDetailDto)
                        .build();

                addToSession(cartDto.get().getId(), cpdd);
                redirect("/pay/option2?cref="+cartDto.get().getId());
            }
            LOGGER.info("cartDto: {}", cartDto.get());
        } catch (InvalidCartContentException e) {
            e.printStackTrace();
        }
    }

    public void initNewLogin(){
        this.signInDto = SignInDto.builder().build();
        LOGGER.info("New Login Created Successfully");
    }


    public void signout(){
        currentUser = (String) getFromSession("currentUser");
        if (currentUser!=null) {
            LOGGER.info("Username {}",currentUser);
            removeFromSession("currentUser");
            disable = false;
            addInfoMessage("You have Successfully signed out");
        }
        else {
            addErrorMessage("You have not signed in");
        }


    }

    public void authenticateUser() {
        RequestContext context = RequestContext.getCurrentInstance();
         currentUser = (String) getFromSession("currentUser");
        if (currentUser!=null) {
            LOGGER.info("Username {}",currentUser);
            context.execute("PF('loginDlg').hide();PF('paymentDlg').show()");
            addInfoMessage("User Already Authenticated");
        } else {

            Authentication authentication = null;

            try {
                Authentication request = new UsernamePasswordAuthenticationToken(signInDto.getEmail(), signInDto.getPassword());
                authentication = authenticationManager.authenticate(request);
                CurrentAppUserDto currentAppUserDto = (CurrentAppUserDto) authentication.getPrincipal();
                groupName = (currentAppUserDto != null) ? currentAppUserDto.getGroupName() : "No Group";
                authenticated = authentication.isAuthenticated();
            } catch (AuthenticationException ex) {
                LOGGER.error("User Authentication Failed {}", ex.getMessage());
                context.execute("PF('loginDlg').hide()");
                addErrorMessage("User Authentication Failed");
            }

            SecurityContextHolder.getContext().setAuthentication(authentication);
            LOGGER.info("User {} was Successfully Authenticated and is the Group {} and others", signInDto.getEmail(), groupName);

            if (authenticated) {
                context.execute("PF('loginDlg').hide();PF('paymentDlg').show()");
                addInfoMessage("User Authentication Successful");
                addToSession("currentUser",signInDto.getEmail());
                disable = true;
            } else {
                context.execute("PF('loginDlg').show()");
                initNewLogin();
            }
        }

    }

    private void initForm(String policyId){
        try {
            LOGGER.info("*** Fetch Form  by decrypting Id Associated with the Form Type ***");
            Optional<CustomFormDto> customFormDtoOptional = templateOperationService.getFormElementDefinition(policyId);

            if(!customFormDtoOptional.isPresent()) {
                addErrorMessage("No Form to Fill!");
                return;
            }
            customFormDto = customFormDtoOptional.get();
            buildFormComponent(customFormDto);

        }catch (Exception ex) {
            LOGGER.error("Form Designer Page Rendering Error {}", ex.getMessage());
            redirect("/"); //POLICY_URL
        }

    }

    private void buildFormComponent(CustomFormDto customFormDto) {
        LOGGER.info("*** User Building Dynamic Form for {}", customFormDto.getPolicyTypeDto().getName());

        formGroupList = (utilOperationService.generateFormGroupObjectFromJson(
                customFormDto.getFormElementDefinitionDto().getTemplateDefinition()));
        buildForm();
    }

    private void buildForm() {
        formGroupList.forEach(fg -> {
            fg.setModel(new DynaFormModel());
            fg.getFormControls().forEach(frm -> {
                row = fg.getModel().createRegularRow();
                row.addLabel(""); // Leave blank to allow dynamic setting on the page
                row.addControl(frm, frm.getFieldType());
            }); //
        });

    }

    public void filterList() {

        if(searchEntry == null || searchEntry.isEmpty()) {
            initList();
            return;
        }

        Optional<List<PolicyTypeDto>> aPolicyTypeDto = policyTypeService.searchForPolicyType(searchEntry);
        this.policyTypeList = aPolicyTypeDto.get();
    }
}
