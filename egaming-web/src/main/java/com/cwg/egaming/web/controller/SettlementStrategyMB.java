package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.dto.SettlementStrategyDto;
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
 *	SettlementStrategyController by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
@Component
@Scope("view")
public class SettlementStrategyMB extends BaseBackingBean implements Serializable {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(SettlementStrategyMB.class);
    private  static final String ENTITY_URL = "/app/setting/settlement";

    @Autowired
    PayeeSharingFormulaOperationService sharingFormulaOperationService;

    @Getter@Setter private SettlementStrategyDto settlementStrategyDto;
    @Getter@Setter private SettlementStrategyDto selectedSettlementStrategyDto;
    @Getter@Setter private List<SettlementStrategyDto> settlementStrategyDtoList;
    @Getter@Setter private String  settlementStrategyId;
    @Getter@Setter private boolean newAndEditBtn = true;
    @Getter@Setter private String searchEntry;

    /************************************************
    * Programmatic Page Flow Implementation
    * @param pageType
    ************************************************/
    public void redirectToPage( final String pageType ){

        redirect(ENTITY_URL + "/" + pageType);
    }


    /****************************************************
    * Page Initialization Activity
    ***************************************************/
    public void initList(){
        if(sharingFormulaOperationService != null) {
            LOGGER.info("*** Retrieving Settlement Strategies ***");
            Optional<List<SettlementStrategyDto>>  settlementStrategyDtos =
                    sharingFormulaOperationService.retrieveAllSettlementStrategy();

            this.settlementStrategyDtoList = (settlementStrategyDtos.isPresent())?settlementStrategyDtos.get()
                    :new ArrayList<>();

            LOGGER.info("*** Retrieved {} Settlement Strategies ***",
                    this.settlementStrategyDtoList.size());
        }
    }

    public void initNew(){
        if (sharingFormulaOperationService != null){
            LOGGER.info("*** Initializing New Settlement Strategy Object ***");
            this.settlementStrategyDto = SettlementStrategyDto.builder().build();
            LOGGER.info("*** Finished Initializing New Settlement Strategy  Object ***");
        }
    }

    public void initEdit(){
       /* if (settlementStrategyService != null){
            LOGGER.info("*** Retrieving Settlement Strategy Object for Edit ***");
            this.settlementStrategy = settlementStrategyService.findByID(
            EncDec.INSTANCE.decodeAndDecrypt(settlementStrategyId));
            LOGGER.info("*** Retrieved {} Settlement Strategy Object for Edit ***",
                    this.settlementStrategy.getName());
        }*/
    }

    /********************************************
    *  Page Action Implementations
    ********************************************/
    public void saveNewEntity(){
        if(sharingFormulaOperationService != null && this.settlementStrategyDto != null){
            try {
                // Save New SettlementStrategy Record
                LOGGER.info("Saving Settlement Strategy with the name {}", this.settlementStrategyDto.getName());
                Optional<SettlementStrategyDto> entity =
                        sharingFormulaOperationService.createSettlementStrategy(Optional.of(settlementStrategyDto),
                                getCurrentAppUserDto());
                if(entity.isPresent()){
                    addInfoMessage("The New Settlement Strategy Details was Successfully saved!");
                    redirectToPage("strategy");
                }else addErrorMessage("Error Creating new Strategy!");
            } catch (ModelAlreadyExistException maee) {
                maee.printStackTrace();
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void saveUpdatedEntity(){
        if(sharingFormulaOperationService != null && this.settlementStrategyDto != null){
            try {

                LOGGER.info("*** Updating Settlement Strategy with the name {}",settlementStrategyDto.getName());
                Optional<SettlementStrategyDto> entity =
                        sharingFormulaOperationService.updateSettlementStrategy(Optional.of(settlementStrategyDto),
                                getCurrentAppUserDto());
                if(entity != null){
                    addInfoMessage("The Settlement Strategy Details was Successfully Updated!");
                    redirectToPage("strategy");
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
    public void onRowSelect(SelectEvent event) {}

   /* public void onRowUnselect(UnselectEvent event) { }
*/

    public void onEditSettlementStrategyDtoSelected(SettlementStrategyDto aSettlementStrategy) {
        LOGGER.info("Editing Settlement Strategy with name {}", aSettlementStrategy.getName());
        this.settlementStrategyDto = aSettlementStrategy;
        newAndEditBtn = false;
    }

    public void onDeleteSettlementStrategyDtoSelected(SettlementStrategyDto aSettlementStrategy) {

        LOGGER.info("About Deleting the Settlement Strategy with name {}", aSettlementStrategy.getName());
        try {
            Optional<SettlementStrategyDto> ar = sharingFormulaOperationService
                    .deleteSettlementStrategy(Optional.of(aSettlementStrategy));

            if(ar.isPresent())  {
                // Remove the selected Object from the list
                this.settlementStrategyDtoList.remove(aSettlementStrategy);
                addInfoMessage("The Settlement Strategy  " + aSettlementStrategy.getName() +" was successfully removed!");
            }
            else addErrorMessage("Selected Settlement Strategy  COULD NOT be deleted");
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