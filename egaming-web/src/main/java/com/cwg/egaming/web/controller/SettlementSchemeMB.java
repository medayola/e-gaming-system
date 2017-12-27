package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.dto.*;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.domain.util.EncDec;
import com.cwg.egaming.service.custom.PayeeSharingFormulaOperationService;
import com.cwg.egaming.service.custom.SettlementAndSplittingOperationService;
import com.cwg.egaming.service.gen.BeneficiarySettlementService;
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
 *	SystemAttachmentController by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
@Component
@Scope("view")
public class SettlementSchemeMB extends BaseBackingBean implements Serializable {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(SettlementSchemeMB.class);
    private  static final String ENTITY_URL = "/app/setting/settlement";

    @Autowired PayeeSharingFormulaOperationService payeeSharingFormulaOperationService;
    @Autowired SettlementAndSplittingOperationService splittingOperationService;

    @Getter@Setter private SettlementSchemeDto settlementScheme;
    @Getter@Setter private SettlementSchemeDto selectedSettlementScheme;
    @Getter@Setter private List<SettlementSchemeDto> settlementSchemeList;
    @Getter@Setter private String  settlementSchemeId;
    // Payee Settlement Scheme Specification
    @Getter@Setter private BeneficiarySettlementSchemeDto beneficiarySettlementSchemeDto;
    @Getter@Setter private List<BeneficiarySettlementSchemeDto> beneficiarySettlementSchemeDtoList;

    @Getter@Setter private double settlementBoundaryValue;
    @Getter@Setter private String searchEntry;
    @Getter@Setter private boolean newAndEditBtn = true;
    @Getter@Setter private boolean readOnlyFlag = true;
    @Getter@Setter private boolean toggle = true;

    @Getter@Setter private Map<String, Object> strategyMap;
    @Getter@Setter private Map<String, Object> beneficiaryMap;
    @Getter@Setter private Map<String, Object> beneficiaryTypeMap;
    @Getter@Setter private Map<String, Object> beneficiaryStatusMap;
    @Getter@Setter private Map<String, Object> revenueSourceMap;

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
        if(payeeSharingFormulaOperationService != null) {
            Optional<List<SettlementSchemeDto>> settlementSchemeOptional =
                    payeeSharingFormulaOperationService.retrieveAllSettlementScheme();

            this.settlementSchemeList = (settlementSchemeOptional.isPresent())?settlementSchemeOptional.get()
                    :new ArrayList<>();
        }
    }

    public void initNew(){
        if (payeeSharingFormulaOperationService != null){
            LOGGER.info("*** Initializing Settlement Scheme Object ***");
            this.settlementScheme = SettlementSchemeDto.builder().build();
            LOGGER.info("*** Settlement Scheme Initialized ***");
            buildDropdown();
        }
    }

    public void initEdit() {
        if (payeeSharingFormulaOperationService != null) {
            Optional<SettlementSchemeDto> settlementSchemeDto =
                    payeeSharingFormulaOperationService.retrieveOneSettlementScheme(
                            EncDec.INSTANCE.decodeAndDecrypt(settlementSchemeId));

            this.settlementScheme = (settlementSchemeDto.isPresent()) ?settlementSchemeDto.get()
                    : SettlementSchemeDto.builder().build();
        }
    }

    public void initNewAndListBeneficiarySettlementScheme(){
        if (payeeSharingFormulaOperationService != null){
            LOGGER.info("*** Initializing Beneficiary Settlement Scheme Object ***");
            this.beneficiarySettlementSchemeDto = BeneficiarySettlementSchemeDto.builder()
                    .settlementSchemeId(selectedSettlementScheme.getId())
                    .settlementSchemeName(selectedSettlementScheme.getName())
                    .build();
            LOGGER.info("*** Beneficiary Settlement Scheme Initialized ***\n" +
                    "***Initializing Beneficiary Settlement Scheme List ***");

            Optional<List<BeneficiarySettlementSchemeDto>> listOptional = payeeSharingFormulaOperationService
                    .retrieveBeneficiarySettlementSchemeBySchemeId(selectedSettlementScheme.getId());

            this.beneficiarySettlementSchemeDtoList = (listOptional.isPresent())?listOptional.get():new ArrayList<>();
            // Set the maximum/upper boundary for the beneficiary list
            setBoundaryValue(this.beneficiarySettlementSchemeDtoList, this.selectedSettlementScheme);
        }
    }

    /********************************************
     *  Page Action Implementations
     ********************************************/
    public void saveNewEntity(){
        if(payeeSharingFormulaOperationService != null && this.settlementScheme != null){
            try {
                // Save New SettlementScheme Record
                LOGGER.info("*** Saving Settlement Scheme Type ***");
                Optional<SettlementSchemeDto> entity = payeeSharingFormulaOperationService
                        .createSettlementScheme(Optional.of(settlementScheme), getCurrentAppUserDto());

                if(entity.isPresent()){
                    addInfoMessage("The Settlement Scheme Details was Successfully Created!");
                    // Re-Initialize the Settlement Scheme Object
                    initNew();
                    // Add the new Object to the list
                    this.settlementSchemeList.add(entity.get());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void saveUpdatedEntity(){
        if(payeeSharingFormulaOperationService != null && this.settlementScheme != null){
            try {

                LOGGER.info("*** Updating Settlement Scheme ***");
                Optional<SettlementSchemeDto> entity = payeeSharingFormulaOperationService.updateSettlementScheme(
                        Optional.of(settlementScheme),  getCurrentAppUserDto());

                if(entity.isPresent()){
                    addInfoMessage("The Settlement Scheme Details was Successfully Updated!");
                    // Re-Initialize the Settlement Scheme Object
                    initNew();
                    newAndEditBtn = true;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void saveSettlementConfig(){
        if(payeeSharingFormulaOperationService != null && this.beneficiarySettlementSchemeDto != null){
            try {
                // Save New Attachment Record
                LOGGER.info("*** Saving Beneficiary Settlement Scheme for {} ***", beneficiarySettlementSchemeDto.getBeneficiaryName());

                Optional<BeneficiarySettlementSchemeDto> entity = payeeSharingFormulaOperationService
                        .createBeneficiarySettlementScheme(Optional.of(beneficiarySettlementSchemeDto),
                                getCurrentAppUserDto());

                if(entity.isPresent()){
                    addInfoMessage("The Beneficiary Settlement Scheme Details was Successfully Added!");
                    this.selectedSettlementScheme = SettlementSchemeDto.builder()
                            .id(entity.get().getSettlementSchemeId())
                            .name(entity.get().getSettlementSchemeName())
                            .build();
                    // Re-Initialize the BeneficiarySettlementScheme Object
                    initNewAndListBeneficiarySettlementScheme();
                    // Add the new Object to the list
                    //this.settlementSchemeList.add(entity.get());
                    toggle = false;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void saveUpdatedSettlementConfig(){
        if(payeeSharingFormulaOperationService != null && this.beneficiarySettlementSchemeDto != null){
            try {

                LOGGER.info("*** Updating Beneficiary Settlement Scheme for ***");

                Optional<BeneficiarySettlementSchemeDto> entity = payeeSharingFormulaOperationService
                        .updateBeneficiarySettlementScheme(Optional.of(beneficiarySettlementSchemeDto),
                                getCurrentAppUserDto());

                if(entity.isPresent()){
                    addInfoMessage("The Beneficiary Settlement Scheme Details was Successfully Updated!");
                    this.selectedSettlementScheme = SettlementSchemeDto.builder()
                            .id(entity.get().getSettlementSchemeId())
                            .name(entity.get().getSettlementSchemeName())
                            .build();
                    // Re-Initialize the Attachment Object
                    initNewAndListBeneficiarySettlementScheme();
                    newAndEditBtn = true;
                    toggle = true;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /*************************************************
     * Event Handlers
     * @param settlementScheme
     **************************************************/
    public void onEditSettlementSchemeDtoSelected(SettlementSchemeDto settlementScheme) {
        LOGGER.info("*** Editing Settlement Scheme with name {} ***", settlementScheme.getName());
        this.settlementScheme = settlementScheme;
        newAndEditBtn = false;
    }

    public void onDeleteSettlementSchemeDtoSelected(SettlementSchemeDto settlementScheme) {

        LOGGER.info("*** About Deleting Settlement Scheme with name {} ***", settlementScheme.getName());

        if(settlementScheme.getId().equals(AppConstant.AttachmentType.SYSTEM)) {
            addErrorMessage("The Attachment Type CANNOT be deleted");
            return;
        }

        try {
            Optional<SettlementSchemeDto> sa = payeeSharingFormulaOperationService.deleteSettlementScheme(
                    Optional.of(settlementScheme));
            if(sa.isPresent())  {
                // Remove the selected Object from the list
                this.settlementSchemeList.remove(settlementScheme);
                addInfoMessage("The Settlement Scheme " + settlementScheme.getName() +" was successfully removed!");
            }
            else addErrorMessage("Selected Settlement Scheme COULD NOT be deleted");
        }catch(Exception ex) {
            ex.printStackTrace();
            addErrorMessage("The server cannot process your request at this time!");
        }
    }

    public void onEditBeneficiarySettlementSchemeDtoSelected(BeneficiarySettlementSchemeDto bSettlementSchemeDto) {
        LOGGER.info("*** Editing Beneficiary Settlement Scheme with name {} ***",
                bSettlementSchemeDto.getBeneficiaryName());
        this.beneficiarySettlementSchemeDto = bSettlementSchemeDto;

        setBoundaryValue(this.beneficiarySettlementSchemeDtoList, this.selectedSettlementScheme);

        settlementBoundaryValue += beneficiarySettlementSchemeDto.getSettlementRatio().doubleValue();
        newAndEditBtn = false;

    }

    public void onDeleteBeneficiarySettlementSchemeDtoSelected(BeneficiarySettlementSchemeDto bSettlementSchemeDto) {

        LOGGER.info("*** About Deleting BeneficiarySettlementScheme with name {} ***",
                bSettlementSchemeDto.getBeneficiaryName());
        try {
            Optional<BeneficiarySettlementSchemeDto> cad = payeeSharingFormulaOperationService
                    .deleteBeneficiarySettlementScheme(Optional.of(bSettlementSchemeDto));

            if(cad.isPresent())  {
                // Remove the selected Object from the list
                this.beneficiarySettlementSchemeDtoList.remove(bSettlementSchemeDto);
                addInfoMessage("The Beneficiary " + bSettlementSchemeDto.getBeneficiaryName()
                        +" was successfully removed from the scheme!");
            }
            else addErrorMessage("Selected Beneficiary Settlement Scheme COULD NOT be deleted");
        }catch(Exception ex) {
            ex.printStackTrace();
            addErrorMessage("The server cannot process your request at this time!");
        }
    }

    public void onSelectBeneficiarySettlementSchemeType(SettlementSchemeDto settlementSchemeDto) {
        this.selectedSettlementScheme = settlementSchemeDto;

        toggle = !toggle;
        if(toggle) return;

        initNewAndListBeneficiarySettlementScheme();
    }

    private void buildDropdown() {
        LOGGER.info("*** Build Dropdown for Settlement Strategy, Beneficiary, Beneficiary Type, Beneficiary Status ***");
        strategyMap = new HashMap<>();
        beneficiaryMap = new HashMap<>();
        beneficiaryTypeMap = new HashMap<>();
        beneficiaryStatusMap = new HashMap<>();
        revenueSourceMap = new HashMap<>();

        // Retrieve a list of the settlement strategy
        Optional<List<SettlementStrategyDto>> strategyDtoList = payeeSharingFormulaOperationService
                .retrieveAllSettlementStrategy();

        Optional<List<BeneficiaryDto>> beneficiaryDtoList = payeeSharingFormulaOperationService
                .retrieveAllBeneficiary();

        Optional<List<BeneficiaryTypeDto>> beneficiaryTypeDtoList = payeeSharingFormulaOperationService
                .retrieveAllBeneficiaryType();

        Optional<List<BeneficiarySettlementSchemeStatusDto>> beneficiaryStatusDtoList
                = payeeSharingFormulaOperationService.retrieveAllBeneficiarySettlementStatus();

        Optional<List<SettlementSchemeRevenueTypeDto>> settlementSchemeStatusDtoList
                = payeeSharingFormulaOperationService.retrieveAllSettlementSchemeRevenue();



        // Building the drop down for SettlementStrategy
        for (SettlementStrategyDto bt : strategyDtoList.get()) strategyMap.put(bt.getName(), bt.getId());
        // Building the drop down for Beneficiary
        for (BeneficiaryDto bt : beneficiaryDtoList.get()) beneficiaryMap.put(bt.getName(), bt.getId());
        // Building the drop down for Beneficiary Type
        for (BeneficiaryTypeDto bt : beneficiaryTypeDtoList.get()) beneficiaryTypeMap.put(bt.getName(), bt.getId());
        // Building the drop down for Settlement Status
        for (BeneficiarySettlementSchemeStatusDto bt : beneficiaryStatusDtoList.get())
            beneficiaryStatusMap.put(bt.getName(), bt.getId());
        // Building the drop down for Settlement Revenue Source
        for (SettlementSchemeRevenueTypeDto bt : settlementSchemeStatusDtoList.get())
            revenueSourceMap.put(bt.getRevenueSourceName(), bt.getId());


    }

    private void setBoundaryValue(List<BeneficiarySettlementSchemeDto> beneficiarySettlementSchemeDtos,
                                  SettlementSchemeDto ss) {

        if(!Optional.ofNullable(ss).isPresent()) return;

        LOGGER.info("Requesting beneficiary settlement allocation computation");
        settlementBoundaryValue = splittingOperationService
                .computeSettlementAllocationValue(beneficiarySettlementSchemeDtos,
                        ss.getSettlementStrategyId());

        LOGGER.info("Got Response for beneficiary settlement allocation computation {}",
                settlementBoundaryValue);
    }

    public void filterList() {
        if(searchEntry == null || searchEntry.isEmpty()) {
            initList();
            return;
        }

        Optional<List<SettlementSchemeDto>> settlementSchemeDtos =
                payeeSharingFormulaOperationService.searchForSettlementScheme(searchEntry);
        this.settlementSchemeList = settlementSchemeDtos.isPresent()?settlementSchemeDtos.get():settlementSchemeList;
    }
}