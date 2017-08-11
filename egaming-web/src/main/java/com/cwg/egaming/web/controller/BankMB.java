package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.dto.BankDto;
import com.cwg.egaming.domain.util.EncDec;
import com.cwg.egaming.service.custom.BankOperationService;
import com.cwg.egaming.web.util.BaseBackingBean;
import lombok.Getter;
import lombok.Setter;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.UnselectEvent;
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
 *	BankController by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
@Component
@Scope("view")
public class BankMB extends BaseBackingBean implements Serializable {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(BankMB.class);
    private  static final String ENTITY_URL = "/app/bank";


    @Autowired
    BankOperationService bankOperationService;

    @Getter@Setter private BankDto bankDto;
    @Getter@Setter private BankDto selectedBankDto;
    @Getter@Setter private List<BankDto> bankDtoList;
    @Getter@Setter private List<BankDto> selectedBankListDtoList;
    @Getter@Setter private String  bankId;
    @Getter@Setter private boolean newAndEditBtn = true;
    @Getter@Setter private String searchEntry;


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
                String entityId = (selectedBankDto != null)
                ?selectedBankDto.getId()
                :"";
                redirect(ENTITY_URL + "/edit/" + entityId);
            }
            break;
        }
    }


    /****************************************************
    * Page Initialization Activity
    ***************************************************/
    public void initList(){
        if(bankOperationService != null) {
            Optional<List<BankDto>> bankDtoOptional = bankOperationService.retrieveAllBanks();

            this.bankDtoList = (bankDtoOptional.isPresent())?
                    bankDtoOptional.get()
                    :new ArrayList<>();
        }
    }

    public void initNew(){
        if (bankOperationService != null){
            LOGGER.info("Created New State  Object");
            this.bankDto = BankDto.builder().build();
        }
    }

    public void initEdit(){
        if (bankOperationService != null){
            Optional<BankDto> bankDto2 = bankOperationService.retrieveBankById(
                    EncDec.INSTANCE.decodeAndDecrypt(bankId));

            this.bankDto = (bankDto2.isPresent())?
                    bankDto2.get()
                    :BankDto.builder().build();
        }
    }

    /********************************************
    *  Page Action Implementations
    ********************************************/
    public void saveNewEntity(){
        if(bankOperationService != null && this.bankDto != null){
            try {
                // Save New Bank Record
                LOGGER.info("[{}]: Saving Bank ");
                Optional<BankDto> entity = bankOperationService
                        .createNewBank(bankDto, getCurrentAppUserDto());
                if(entity != null){
                    addInfoMessage("The New Bank Details was Successfully Created!");
                    redirectToPage("LIST");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void saveUpdatedEntity(){
        if(bankOperationService != null && this.bankDto != null){
            try {

                LOGGER.info("[{}]: Updating Bank ");
                Optional<BankDto> entity = bankOperationService.modifyBank(
                        bankDto,
                        getCurrentAppUserDto());
                if(entity != null){
                    addInfoMessage("The Bank Details was Successfully Updated!");
                    redirectToPage("LIST");
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /*************************************************
    * Event Handlers
    * @param
    **************************************************/

    public void onEditBankSelected(BankDto bankDto) {
        LOGGER.info("Editing Bank with name {}", bankDto.getName());
        this.bankDto = bankDto;
        newAndEditBtn = false;
    }

    public void onDeleteBankSelected(BankDto bankDto) {

        LOGGER.info("About Deleting the bank with name {}", bankDto.getName());
        try {
            Optional<BankDto> bkdto = bankOperationService.deleteBank(
                    bankDto);
            if(bkdto.isPresent())  {
                // Remove the selected Object from the list
                this.bankDtoList.remove(bankDto);
                addInfoMessage("The Bank " + bankDto.getName() +" was successfully removed!");
            }
            else addErrorMessage("Selected Bank COULD NOT be deleted");
        }catch(Exception ex) {
            ex.printStackTrace();
            addErrorMessage("The server cannot process your request at this time!");
        }
    }

    public void onRowSelect(SelectEvent event) {
        BankDto object = (BankDto) event.getObject();
        selectedBankDto = object;
        redirectToPage("EDIT");
    }

    public void onRowUnselect(UnselectEvent event) {
        selectedBankDto = null;
    }

    public void filterList() {

        if(searchEntry == null || searchEntry.isEmpty()) {
            initList();
            return;
        }

        Optional<List<BankDto>> banks = bankOperationService.searchForBank(searchEntry);

        this.bankDtoList = banks.get();
    }
}