package com.cwg.egaming.web.controller;

import com.cwg.egaming.domain.dto.PolicyTypeDto;
import com.cwg.egaming.domain.dto.SettlementSchemeRevenueTypeDto;
import com.cwg.egaming.service.custom.PayeeSharingFormulaOperationService;
import com.cwg.egaming.service.custom.PolicyOperationService;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;
import com.cwg.egaming.web.util.BaseBackingBean;
import lombok.Getter;
import lombok.Setter;
import org.primefaces.event.SelectEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.*;



/**
 * @author: Fatimah Alayaki
 * @email: medayola@gmail.com, fatimah.alayaki@cwg-plc.com
 * @createdDate: 10/18/2017
 */
@Component
@Scope("view")
public class SettlementSchemeRevenueTypeMB extends BaseBackingBean implements Serializable {
    private static final Logger LOGGER = LoggerFactory.getLogger(SettlementSchemeRevenueTypeMB.class);

    private static final String ENTITY_URL = "/app/setting/settlement";

    @Autowired
    PayeeSharingFormulaOperationService sharingFormulaOperationService;
    @Autowired
    PolicyOperationService policyOperationService;


    @Getter
    @Setter
    private SettlementSchemeRevenueTypeDto settlementSchemeRevenueTypeDto;
    @Getter
    @Setter
    private SettlementSchemeRevenueTypeDto selectedSchemeRevenueTypeDto;
    @Getter
    @Setter
    private List<SettlementSchemeRevenueTypeDto> schemeRevenueTypeDtoList;
    @Getter
    @Setter
    private String schemeRevenueTypeId;
    @Getter
    @Setter
    private boolean newAndEditBtn = true;
    @Getter
    @Setter
    private String searchEntry;

    @Getter@Setter private Map<String, Object> policyTypeMap;


    /***********************************************
     * Programmatic Page Flow Implementation
     * @param pageType
     ***********************************************/

    public void redirectToPage(final String pageType) {

        redirect(ENTITY_URL + "/" + pageType);
    }


    /***************************************************
     * Page Initialization Activity
     **************************************************/

    public void initList() {
        if (sharingFormulaOperationService != null) {
            LOGGER.info("*** Retrieving Settlement Revenue  Types ***");
            Optional<List<SettlementSchemeRevenueTypeDto>> schemeRevenueTypeDtos =
                    sharingFormulaOperationService.retrieveAllSettlementSchemeRevenue();

            this.schemeRevenueTypeDtoList = (schemeRevenueTypeDtos.isPresent()) ? schemeRevenueTypeDtos.get()
                    : new ArrayList<>();

            LOGGER.info("*** Retrieved {} Settlement Scheme Revenue types ***",
                    this.schemeRevenueTypeDtoList.size());
        }
    }

    public void initNew() {
        if (sharingFormulaOperationService != null) {
            LOGGER.info("*** Initializing New Settlement Scheme Revenue Type Object ***");
            this.settlementSchemeRevenueTypeDto = SettlementSchemeRevenueTypeDto.builder().build();
            buildDropdown();
            LOGGER.info("*** Finished Initializing Settlement  Revenue Type Object***");
        }
    }

    public void initEdit() {
       /* if (beneficiaryTypeService != null){
            LOGGER.info("*** Retrieving Beneficiary Type for Edit ***");
            this.beneficiaryType = beneficiaryTypeService.findByID(
            EncDec.INSTANCE.decodeAndDecrypt(beneficiaryTypeId));
            LOGGER.info("*** Retrieved {} Beneficiary Type for Edit ***",
                    this.beneficiaryType.getName());
        }*/
    }

    /*******************************************
     *  Page Action Implementations
     *******************************************/

    public void saveNewEntity() {
        if (sharingFormulaOperationService != null && this.settlementSchemeRevenueTypeDto != null) {
            try {
                // Save New SchemeRevenueType Record
                LOGGER.info("Saving Scheme Revenue Type with the name {}", this.settlementSchemeRevenueTypeDto.getRevenueSourceName());
                Optional<SettlementSchemeRevenueTypeDto> entity =
                        sharingFormulaOperationService.createSettlementSchemeRevenueType(Optional.of(settlementSchemeRevenueTypeDto),
                                getCurrentAppUserDto());
                if (entity.isPresent()) {
                    addInfoMessage("The New Settlement Revenue Type Details was Successfully saved!");
                    redirectToPage("scheme-revenue");
                } else addErrorMessage("Error Creating new type!");
            } catch (ModelAlreadyExistException maee) {
                maee.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void saveUpdatedEntity() {
        if (sharingFormulaOperationService != null && this.settlementSchemeRevenueTypeDto != null) {
            try {

                LOGGER.info("*** Updating Settlement  Scheme Revenue  Type with the name {}", settlementSchemeRevenueTypeDto.getRevenueSourceName());
                Optional<SettlementSchemeRevenueTypeDto> entity =
                        sharingFormulaOperationService.updateSettlementSchemeRevenueType(Optional.of(settlementSchemeRevenueTypeDto),
                                getCurrentAppUserDto());
                if (entity != null) {
                    addInfoMessage("The Scheme Revenue Type Details was Successfully Updated!");
                    redirectToPage("scheme-revenue");
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /************************************************
     * Event Handlers
     * @param event
     *************************************************/

    public void onRowSelect(SelectEvent event) {
    }

    /*public void onRowUnselect(UnselectEvent event) {}*/

    public void onEditSettlementSchemeDtoSelected(SettlementSchemeRevenueTypeDto revenueTypeDto) {
        LOGGER.info("Editing Settlement Scheme Revenue with name {}", revenueTypeDto.getRevenueSourceName());
        this.settlementSchemeRevenueTypeDto = revenueTypeDto;
        newAndEditBtn = false;
    }

    public void onDeleteSettlementSchemeTypeDtoSelected(SettlementSchemeRevenueTypeDto revenueTypeDto) {

        LOGGER.info("About Deleting the Settlement Scheme Revenue Type with name {}", revenueTypeDto.getRevenueSourceName());
        try {
            Optional<SettlementSchemeRevenueTypeDto> ar = sharingFormulaOperationService
                    .deleteSettlementSchemeRevenue(Optional.of(revenueTypeDto));

            if (ar.isPresent()) {
                // Remove the selected Object from the list
                this.schemeRevenueTypeDtoList.remove(revenueTypeDto);
                addInfoMessage("The Settlement Revenue Type  " + revenueTypeDto.getRevenueSourceName() + " was successfully removed!");
            } else addErrorMessage("Settlement Revenue Type  COULD NOT be deleted");
        } catch (Exception ex) {
            ex.printStackTrace();
            addErrorMessage("The server cannot process your request at this time!");
        }
    }

    public void filterList() {

        if (searchEntry == null || searchEntry.isEmpty()) {
            initList();
            return;
        }


    }

    private void buildDropdown() {
        LOGGER.info("*** Build Dropdown for Policy Type ***");
        policyTypeMap = new HashMap<>();

        // Retrieve a list of the bankType
        Optional<List<PolicyTypeDto>> policyTypeDtoList = policyOperationService.retrieveAllPolicyType();

        for (PolicyTypeDto bt : policyTypeDtoList.get())
            policyTypeMap.put(bt.getName(), bt.getId());

    }

}
