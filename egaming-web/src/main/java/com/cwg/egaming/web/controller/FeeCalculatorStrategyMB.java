package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.dto.FeeCalculatorStrategyDto;
import com.cwg.egaming.service.custom.FeeCalculatorOperationService;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;
import com.cwg.egaming.web.util.BaseBackingBean;
import lombok.Getter;
import lombok.Setter;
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
 *	FeeCalculatorStrategyController by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
@Component
@Scope("view")
public class FeeCalculatorStrategyMB extends BaseBackingBean implements Serializable {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(FeeCalculatorStrategyMB.class);
    private  static final String ENTITY_URL = "/app/setting/fee";

    @Autowired
    FeeCalculatorOperationService feeCalculatorOperationService;

    @Getter@Setter private FeeCalculatorStrategyDto feeCalculatorStrategyDto;
    @Getter@Setter private FeeCalculatorStrategyDto selectedFeeCalculatorStrategyDto;
    @Getter@Setter private List<FeeCalculatorStrategyDto> feeCalculatorStrategyDtoList;
    @Getter@Setter private String  feeCalculatorStrategyDtoId;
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
        if(feeCalculatorOperationService != null) {
            LOGGER.info("*** Retrieving FeeCalculator Strategies ***");
            Optional<List<FeeCalculatorStrategyDto>> feeCalculatorStrategyDtos =
                    feeCalculatorOperationService.retrieveAllFeeCalculatorStrategy();

            this.feeCalculatorStrategyDtoList = (feeCalculatorStrategyDtos.isPresent())?feeCalculatorStrategyDtos.get()
                    :new ArrayList<>();

            LOGGER.info("*** Retrieved {} FeeCalculator Strategies ***",
                    this.feeCalculatorStrategyDtoList.size());
        }
    }

    public void initNew(){
        if (feeCalculatorOperationService != null){
            LOGGER.info("*** Initializing New FeeCalculator Strategy Object ***");
            this.feeCalculatorStrategyDto = FeeCalculatorStrategyDto.builder().build();
            LOGGER.info("*** Finished Initializing New FeeCalculator Strategy  Object ***");
        }
    }

    /********************************************
     *  Page Action Implementations
     ********************************************/
    public void saveNewEntity(){
        if(feeCalculatorOperationService != null && this.feeCalculatorStrategyDto != null){
            try {
                // Save New FeeCalculatorStrategy Record
                LOGGER.info("Saving FeeCalculator Strategy with the name {}", this.feeCalculatorStrategyDto.getName());
                Optional<FeeCalculatorStrategyDto> entity =
                        feeCalculatorOperationService.createFeeCalculatorStrategy(Optional.of(feeCalculatorStrategyDto),
                                getCurrentAppUserDto());
                if(entity.isPresent()){
                    addInfoMessage("The New Fee Calculator Strategy Details was Successfully saved!");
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
        if(feeCalculatorOperationService != null && this.feeCalculatorStrategyDto != null){
            try {

                LOGGER.info("*** Updating FeeCalculator Strategy with the name {}",feeCalculatorStrategyDto.getName());
                Optional<FeeCalculatorStrategyDto> entity =
                        feeCalculatorOperationService.updateFeeCalculatorStrategy(Optional.of(feeCalculatorStrategyDto),
                                getCurrentAppUserDto());
                if(entity != null){
                    addInfoMessage("The Fee Calculator Strategy Details was Successfully Updated!");
                    redirectToPage("strategy");
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /*************************************************
     * Event Handlers
     * @param aFeeCalculatorStrategy
     **************************************************/
    public void onEditFeeCalculatorStrategyDtoSelected(FeeCalculatorStrategyDto aFeeCalculatorStrategy) {
        LOGGER.info("Editing FeeCalculator Strategy with name {}", aFeeCalculatorStrategy.getName());
        this.feeCalculatorStrategyDto = aFeeCalculatorStrategy;
        newAndEditBtn = false;
    }

    public void onDeleteFeeCalculatorStrategyDtoSelected(FeeCalculatorStrategyDto aFeeCalculatorStrategy) {

        LOGGER.info("About Deleting the FeeCalculator Strategy with name {}", aFeeCalculatorStrategy.getName());
        try {
            Optional<FeeCalculatorStrategyDto> ar = feeCalculatorOperationService
                    .deleteFeeCalculatorStrategy(Optional.of(aFeeCalculatorStrategy));

            if(ar.isPresent())  {
                // Remove the selected Object from the list
                this.feeCalculatorStrategyDtoList.remove(aFeeCalculatorStrategy);
                addInfoMessage("The Fee Calculator Strategy  " + aFeeCalculatorStrategy.getName() +" was successfully removed!");
            }
            else addErrorMessage("Selected FeeCalculator Strategy  COULD NOT be deleted");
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
        Optional<List<FeeCalculatorStrategyDto>> calculatorStrategyDtos = feeCalculatorOperationService.searchForFeeCalculatorStrategy(searchEntry);

        this.feeCalculatorStrategyDtoList = calculatorStrategyDtos.get();
    }
}