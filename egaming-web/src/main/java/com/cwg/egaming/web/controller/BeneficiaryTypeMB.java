package com.cwg.egaming.web.controller;

import com.cwg.egaming.domain.dto.BeneficiaryTypeDto;
import com.cwg.egaming.service.custom.PayeeSharingFormulaOperationService;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 *	BeneficiaryTypeController by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
@Component
@Scope("view")
public class BeneficiaryTypeMB extends BaseBackingBean implements Serializable {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(BeneficiaryTypeMB.class);
    private  static final String ENTITY_URL = "/app/setting/settlement";

    @Autowired
    PayeeSharingFormulaOperationService sharingFormulaOperationService;

    @Getter@Setter private BeneficiaryTypeDto beneficiaryTypeDto;
    @Getter@Setter private BeneficiaryTypeDto selectedBeneficiaryTypeDto;
    @Getter@Setter private List<BeneficiaryTypeDto> beneficiaryTypeDtoList;
    @Getter@Setter private String  beneficiaryTypeId;
    @Getter@Setter private boolean newAndEditBtn = true;
    @Getter@Setter private String searchEntry;


    /***********************************************
    * Programmatic Page Flow Implementation
    * @param pageType
    ***********************************************/

    public void redirectToPage( final String pageType ){

        redirect(ENTITY_URL + "/" + pageType);
    }



    /***************************************************
    * Page Initialization Activity
    **************************************************/

    public void initList(){
        if(sharingFormulaOperationService != null) {
            LOGGER.info("*** Retrieving Beneficiary Types ***");
            Optional<List<BeneficiaryTypeDto>> beneficiaryTypeDtos =
                    sharingFormulaOperationService.retrieveAllBeneficiaryType();

            this.beneficiaryTypeDtoList = (beneficiaryTypeDtos.isPresent())?beneficiaryTypeDtos.get()
                    :new ArrayList<>();

            LOGGER.info("*** Retrieved {} beneficiary types ***",
                    this.beneficiaryTypeDtoList.size());
        }
    }

    public void initNew(){
        if (sharingFormulaOperationService != null){
            LOGGER.info("*** Initializing New Beneficiary Type Object ***");
            this.beneficiaryTypeDto = BeneficiaryTypeDto.builder().build();
            LOGGER.info("*** Finished Initializing New Beneficiary Type Object***");
        }
    }

    public void initEdit(){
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

    public void saveNewEntity(){
        if(sharingFormulaOperationService != null && this.beneficiaryTypeDto != null){
            try {
                // Save New BeneficiaryType Record
                LOGGER.info("Saving Beneficiary Type with the name {}", this.beneficiaryTypeDto.getName());
                Optional<BeneficiaryTypeDto> entity =
                        sharingFormulaOperationService.createBeneficiaryType(Optional.of(beneficiaryTypeDto),
                                getCurrentAppUserDto());
                if(entity.isPresent()){
                    addInfoMessage("The New Beneficiary Type Details was Successfully saved!");
                    redirectToPage("payee-type");
                }else addErrorMessage("Error Creating new type!");
            } catch (ModelAlreadyExistException maee) {
                maee.printStackTrace();
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void saveUpdatedEntity(){
        if(sharingFormulaOperationService != null && this.beneficiaryTypeDto != null){
            try {

                LOGGER.info("*** Updating Beneficiary Type with the name {}",beneficiaryTypeDto.getName());
                Optional<BeneficiaryTypeDto> entity =
                        sharingFormulaOperationService.updateBeneficiaryType(Optional.of(beneficiaryTypeDto),
                                getCurrentAppUserDto());
                if(entity != null){
                    addInfoMessage("The Beneficiary Type Details was Successfully Updated!");
                    redirectToPage("payee-type");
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

    public void onRowSelect(SelectEvent event) {}

    /*public void onRowUnselect(UnselectEvent event) {}*/

    public void onEditBeneficiaryTypeDtoSelected(BeneficiaryTypeDto aBeneficiaryType) {
        LOGGER.info("Editing BeneficiaryType with name {}", aBeneficiaryType.getName());
        this.beneficiaryTypeDto = aBeneficiaryType;
        newAndEditBtn = false;
    }

    public void onDeleteBeneficiaryTypeDtoSelected(BeneficiaryTypeDto aBeneficiaryType) {

        LOGGER.info("About Deleting the Beneficiary Type with name {}", aBeneficiaryType.getName());
        try {
            Optional<BeneficiaryTypeDto> ar = sharingFormulaOperationService
                    .deleteBeneficiaryType(Optional.of(aBeneficiaryType));

            if(ar.isPresent())  {
                // Remove the selected Object from the list
                this.beneficiaryTypeDtoList.remove(aBeneficiaryType);
                addInfoMessage("The BeneficiaryType  " + aBeneficiaryType.getName() +" was successfully removed!");
            }
            else addErrorMessage("Selected Beneficiary Type  COULD NOT be deleted");
        }catch(Exception ex) {
            ex.printStackTrace();
            addErrorMessage("The server cannot process your request at this time!");
        }
    }

    public void filterList() {

        if(searchEntry == null || searchEntry.isEmpty()) {
            initList();
            return;
        }

        /*Optional<List<PolicyTypeDto>> aPolicyTypeDto = policyTypeService.searchForPolicyType(searchEntry);
        this.policyTypeList = aPolicyTypeDto.get();*/
    }
}