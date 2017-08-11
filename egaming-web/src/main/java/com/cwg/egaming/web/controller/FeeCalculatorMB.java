package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.dto.FeeCalculatorDto;
import com.cwg.egaming.domain.dto.FeeCalculatorRuleDto;
import com.cwg.egaming.domain.dto.FeeCalculatorStrategyDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.domain.util.EncDec;
import com.cwg.egaming.service.custom.FeeCalculatorOperationService;
import com.cwg.egaming.service.custom.TemplateOperationService;
import com.cwg.egaming.service.custom.UtilOperationService;
import com.cwg.egaming.service.dto.CustomFormDto;
import com.cwg.egaming.service.dto.FeeBuilderDto;
import com.cwg.egaming.service.dto.FormGroup;
import com.cwg.egaming.web.util.BaseBackingBean;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.*;


/**
 *	FeeCalculatorRuleController by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
@Component
@Scope("view")
public class FeeCalculatorMB extends BaseBackingBean implements Serializable {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(FeeCalculatorMB.class);
    private  static final String ENTITY_URL = "/app/feeCalculatorRule";

    @Autowired
    FeeCalculatorOperationService feeCalculatorOperationService;
    @Autowired
    TemplateOperationService templateOperationService;
    @Autowired
    UtilOperationService utilOperationService;

    @Getter@Setter private FeeCalculatorRuleDto feeCalculatorRuleDto;
    @Getter@Setter private FeeCalculatorRuleDto selectedFeeCalculatorRuleDto;
    @Getter@Setter private List<FeeCalculatorRuleDto> feeCalculatorRuleDtoList;
    @Getter@Setter private String  feeCalculatorRuleDtoId;
    // FeeCalculator Specification
    @Getter@Setter private FeeCalculatorDto feeCalculatorDto;
    @Getter@Setter private List<FeeCalculatorDto> feeCalculatorDtoList;
    // PolicyType Id
    @Getter@Setter private String  policyDtoId;
    // FeeCalculatorStrategy
    @Getter@Setter private FeeCalculatorStrategyDto selectedFeeCalculatorStrategyDto;
    @Getter@Setter private Map<String, Object> feeStrategyMap;
    // Dynamic Form Properties
    @Getter@Setter String selectedFormLabel;
    @Getter@Setter Map<String,String> controlListMap;
    @Getter@Setter Map<String,String> allFormComponentMap;
    // Utility
    @Getter@Setter private String expression;
    @Getter@Setter private String selectedOperator = "";
    @Getter@Setter private String searchEntry;
    @Getter@Setter private boolean newAndEditBtn = true;
    @Getter@Setter private boolean toggle = true;
    @Getter@Setter private boolean showFieldToggle;
    @Getter@Setter private boolean showFormToggle;

    /************************************************
     * Programmatic Page Flow Implementation
     * @param pageType
     ************************************************/
    public void redirectToPage( final String pageType ){
        switch (pageType){
            case "LIST": redirect(ENTITY_URL + "/list");
                break;
        }
    }


    /****************************************************
     * Page Initialization Activity
     ***************************************************/
    public void initList(){
        if(feeCalculatorOperationService != null) {
            Optional<List<FeeCalculatorRuleDto>> feeCalculatorRuleOptional =
                    feeCalculatorOperationService.retrieveFeeCalculatorRuleByPolicyType(
                            EncDec.INSTANCE.decodeAndDecrypt(policyDtoId));

            this.feeCalculatorRuleDtoList = (feeCalculatorRuleOptional.isPresent())?
                    feeCalculatorRuleOptional.get()
                    :new ArrayList<>();
        }
    }

    public void initNew(){
        if (feeCalculatorOperationService != null){
            LOGGER.info("*** Initializing Fee Calculator Rule Object ***");
            this.feeCalculatorRuleDto = FeeCalculatorRuleDto.builder().build();
            LOGGER.info("*** Fee Calculator Rule Initialized ***");
            // Initialize the form details
            initializeForm();
        }
    }

    public void initEdit() {
        if (feeCalculatorOperationService != null) {
            Optional<FeeCalculatorRuleDto> feeCalculatorRuleDto =
                    feeCalculatorOperationService.retrieveFeeCalculatorRuleById(
                            EncDec.INSTANCE.decodeAndDecrypt(feeCalculatorRuleDtoId));

            this.feeCalculatorRuleDto = (feeCalculatorRuleDto.isPresent()) ?
                    feeCalculatorRuleDto.get()
                    : FeeCalculatorRuleDto.builder().build();
        }
    }

    public void initNewAndListFee(){
        if (feeCalculatorOperationService != null){
            LOGGER.info("*** Initializing Fee Calculator Object ***");
            this.feeCalculatorDto = FeeCalculatorDto.builder()
                    .feeCalculatorRuleId(selectedFeeCalculatorRuleDto.getId())
                    .formFieldLabel("")
                    .additionalValue(0l)
                    .build();
            LOGGER.info("*** Fee Calculator Initialized ***\n***Initializing Fee Calculator List ***");

            Optional<List<FeeCalculatorDto>> listOptional = feeCalculatorOperationService
                    .retrieveFeeCalculatorByRuleId(selectedFeeCalculatorRuleDto.getId());
            this.feeCalculatorDtoList = (listOptional.isPresent())? listOptional.get():new ArrayList<>();
            buildFeeStrategyDropDown();
            showFieldToggle = false;
        }
    }

    /********************************************
     *  Page Action Implementations
     ********************************************/
    public void saveNewEntity(){
        if(feeCalculatorOperationService != null && this.feeCalculatorRuleDto != null){
            try {
                // Save New FeeCalculatorRule Record
                LOGGER.info("*** Saving Fee Calculator Rule***");
                feeCalculatorRuleDto.setPolicyTypeId(EncDec.INSTANCE.decodeAndDecrypt(policyDtoId));
                Optional<FeeCalculatorRuleDto> entity = feeCalculatorOperationService
                        .createFeeCalculatorRule(Optional.of(feeCalculatorRuleDto), getCurrentAppUserDto());

                if(entity.isPresent()){
                    addInfoMessage("The Fee Calculator Rule Details was Successfully Created!");
                    // Re-Initialize the FeeCalculatorRule Object
                    initNew();
                    // Add the new Object to the list
                    this.feeCalculatorRuleDtoList.add(entity.get());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void saveUpdatedEntity(){
        if(feeCalculatorOperationService != null && this.feeCalculatorRuleDto != null){
            try {

                LOGGER.info("*** Updating Fee Calculator Rule ***");
                Optional<FeeCalculatorRuleDto> entity = feeCalculatorOperationService.modifyFeeCalculatorRule(
                        Optional.of(feeCalculatorRuleDto), getCurrentAppUserDto());

                if(entity.isPresent()){
                    addInfoMessage("The Fee Calculator Rule Details was Successfully Updated!");
                    // Re-Initialize the AppRole Object
                    initNew();
                    newAndEditBtn = true;
                }
            } catch (Exception e) {
                e.printStackTrace();
                addErrorMessage("The Fee Calculator Rule's Engine is currently unavailable!");
            }
        }
    }

    public void saveFee(){
        if(feeCalculatorOperationService != null && this.feeCalculatorDto != null){
            try {
                // Save New Fee Record
                feeCalculatorDto.setLabel(buildFeeExpression(feeCalculatorDto));
                LOGGER.info("*** Saving Fee for {} ***", feeCalculatorDto.getLabel());
                Optional<FeeCalculatorDto> entity = feeCalculatorOperationService
                        .addFee(Optional.of(feeCalculatorDto), getCurrentAppUserDto());

                if(entity.isPresent()){
                    addInfoMessage("The Fee Details was Successfully Added!");
                    // Re-Initialize the FeeCalculatorDto Object
                    initNewAndListFee();
                    // Reset the other fields
                    toggle = false;
                    selectedFeeCalculatorStrategyDto = null;
                }else addErrorMessage("The Fee Details could not be Saved!");
            } catch (Exception e) {
                e.printStackTrace();
                addErrorMessage("The Fee Calculator Service is currently unavailable!");
            }
        }
    }

    public void saveUpdatedFee(){
        if(feeCalculatorOperationService != null && this.feeCalculatorDto != null){
            try {
                LOGGER.info("*** Updating Fee ***");
                //Update the the FeeCalculator
                feeCalculatorDto.setLabel(buildFeeExpression(feeCalculatorDto));
                Optional<FeeCalculatorDto> entity = feeCalculatorOperationService.modifyFee(
                        Optional.of(feeCalculatorDto), getCurrentAppUserDto());

                if(entity.isPresent()){
                    addInfoMessage("The Fee Details was Successfully Updated!");
                    // Re-Initialize the FeeCalculator Object
                    initNewAndListFee();
                    newAndEditBtn = true;
                    toggle = true;
                    selectedFeeCalculatorStrategyDto = null;
                }else addErrorMessage("The Fee Update could not be Updated!");
            } catch (Exception e) {
                e.printStackTrace();
                addErrorMessage("The Fee Calculator Service is currently unavailable!");
            }
        }
    }

    /*************************************************
     * Event Handlers
     * @param feeCalculatorRuleDto
     **************************************************/
    public void onEditFeeCalculatorRuleDtoSelected(FeeCalculatorRuleDto feeCalculatorRuleDto) {
        LOGGER.info("*** Editing Fee Calculator Rule with name {} ***", feeCalculatorRuleDto.getRuleName());
        this.feeCalculatorRuleDto = feeCalculatorRuleDto;
        newAndEditBtn = false;
    }

    public void onDeleteFeeCalculatorRuleDtoSelected(FeeCalculatorRuleDto feeCalculatorRuleDto) {

        LOGGER.info("*** About Deleting Fee Calculator Rule with name {} ***", feeCalculatorRuleDto.getRuleName());

        try {
            Optional<FeeCalculatorRuleDto> sa = feeCalculatorOperationService.deleteFeeCalculatorRule(
                    Optional.of(feeCalculatorRuleDto));
            if(sa.isPresent())  {
                // Remove the selected Object from the list
                this.feeCalculatorRuleDtoList.remove(feeCalculatorRuleDto);
                addInfoMessage("The Fee Calculator Rule " + feeCalculatorRuleDto.getRuleName()
                        +" was successfully removed!");
            }
            else addErrorMessage("Selected Fee Calculator Rule COULD NOT be deleted");
        }catch(Exception ex) {
            ex.printStackTrace();
            addErrorMessage("The server cannot process your request at this time!");
        }
    }

    public void onEditFeeCalculatorDtoSelected(FeeCalculatorDto feeCalculatorDto) {
        LOGGER.info("*** Editing Fee with Label {} ***", feeCalculatorDto.getLabel());
        this.feeCalculatorDto = feeCalculatorDto;
        newAndEditBtn = false;
    }

    public void onDeleteFeeCalculatorDtoSelected(FeeCalculatorDto feeCalculatorDto) {

        LOGGER.info("*** About Deleting Fee with Label {} ***", feeCalculatorDto.getLabel());
        try {
            Optional<FeeCalculatorDto> cad = feeCalculatorOperationService
                    .deleteFee(Optional.of(feeCalculatorDto));

            if(cad.isPresent())  {
                // Remove the selected Object from the list
                this.feeCalculatorDtoList.remove(feeCalculatorDto);
                addInfoMessage("The Fee " + feeCalculatorDto.getLabel() +" was successfully removed!");
            }
            else addErrorMessage("Selected Fee COULD NOT be deleted");
        }catch(Exception ex) {
            ex.printStackTrace();
            addErrorMessage("The server cannot process your request at this time!");
        }
    }

    public void onFeeCalculatorRuleSelected(FeeCalculatorRuleDto feeCalculatorRuleDto) {
        this.selectedFeeCalculatorRuleDto = feeCalculatorRuleDto;
        toggle = !toggle;
        if(toggle) return;
        initNewAndListFee();
    }

    public void onFeeStrategySelected() {
        String feeStrategyId = feeCalculatorDto.getFeeCalculatorStrategyId();
        // Fetch the feeStrategy
        Optional<FeeCalculatorStrategyDto> feeCalculatorStrategyDto =
                feeCalculatorOperationService.retrieveOneFeeCalculatorStrategy(feeStrategyId);
        selectedFeeCalculatorStrategyDto = feeCalculatorStrategyDto.get();
        showFieldToggle = (feeCalculatorStrategyDto.isPresent())?feeCalculatorStrategyDto.get().isExtraField():false;
        showFormToggle = (feeCalculatorStrategyDto.isPresent())?feeCalculatorStrategyDto.get().isSelectForm():false;
    }

    public void buildRulesExpression() {
        expression = "input.label " + selectedOperator + " "+ selectedFormLabel;
        LOGGER.info("Expression Built {}", expression);
        feeCalculatorRuleDto.setRuleExpression(expression);
    }

    private void buildFeeStrategyDropDown() {
        feeStrategyMap = new HashMap<>();

        // Retrieve a list of the FeeStrategy
        Optional<List<FeeCalculatorStrategyDto>> feeCalculatorStrategyDtoList =
                feeCalculatorOperationService.retrieveAllFeeCalculatorStrategy();

        for (FeeCalculatorStrategyDto bt : feeCalculatorStrategyDtoList.get())
            feeStrategyMap.put(bt.getFeeLabel(), bt.getId());
    }

    private void initializeForm() {
        LOGGER.info("*** Decrypting Policy Type Id Associated with the Form Type ***");
        Optional<CustomFormDto> customFormDtoOptional = templateOperationService.getFormElementDefinition(
                EncDec.INSTANCE.decodeAndDecrypt(policyDtoId));

        if(!customFormDtoOptional.isPresent()) {
            addErrorMessage("No Form Definition Found!");
            return;
        }else if(customFormDtoOptional.get().isDefaultTemplate()) {
            addErrorMessage("There's no Form Defined. Please Define a Form for this Rule");
            return;
        }

        List<FormGroup> formGroupList = utilOperationService.generateFormGroupObjectFromJson(
                customFormDtoOptional.get().getFormElementDefinitionDto().getTemplateDefinition());

        controlListMap = buildFormControl(formGroupList, 1);
        allFormComponentMap = buildFormControl(formGroupList, 0);
    }

    private String buildFeeExpression(FeeCalculatorDto feeCalculatorDto) {
        return utilOperationService.buildFeeLabel(FeeBuilderDto.builder()
                .actualValue(feeCalculatorDto.getValue())
                .additionalValue(feeCalculatorDto.getAdditionalValue() == null?0:
                        feeCalculatorDto.getAdditionalValue())
                .selectedFormLabel(feeCalculatorDto.getFormFieldLabel())
                .strategyName(selectedFeeCalculatorStrategyDto.getName())
                .strategyExpression(selectedFeeCalculatorStrategyDto.getFeeExpression())
                .build());
    }

    private Map<String,String> buildFormControl(List<FormGroup> formGroupList, int requestType) {
        // Instantiate the FormControl List
        Map<String, String> formFieldList = new HashMap<>();

        if(requestType == 0) {
            // Build form controls for fields type
            formGroupList.stream().forEach(fg -> fg.getFormControls().stream().forEach(fc -> {
                formFieldList.put(fc.getLabel(), fc.getLabel());
            }));
        }else if(requestType == 1) {
            // Build form controls with numeric and currency fields type
            formGroupList.stream().forEach(fg -> fg.getFormControls().stream().forEach(fc -> {
                if(fc.getFieldType().equalsIgnoreCase(AppConstant.FormFieldType.NUMERIC.getFormFieldType())
                        || fc.getFieldType().equalsIgnoreCase(AppConstant.FormFieldType.CURRENCY.getFormFieldType()))
                    formFieldList.put(fc.getLabel(), fc.getLabel());
            }));
        }
        return formFieldList;
    }

    public void filterList() {
        if(searchEntry == null || searchEntry.isEmpty()) {
            initList();
            return;
        }

        Optional<List<FeeCalculatorRuleDto>> feeCalculatorRuleDtos =
                feeCalculatorOperationService.searchForFeeCalculatorRule(searchEntry);
        this.feeCalculatorRuleDtoList = feeCalculatorRuleDtos.get();
    }
}