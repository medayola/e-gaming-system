package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.dto.BankDto;
import com.cwg.egaming.domain.dto.BeneficiaryDto;
import com.cwg.egaming.domain.dto.PreAgentRegDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.custom.AgentOperationService;
import com.cwg.egaming.service.custom.BankOperationService;
import com.cwg.egaming.service.custom.PayeeSharingFormulaOperationService;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;
import com.cwg.egaming.web.util.BaseBackingBean;
import lombok.Getter;
import lombok.Setter;
import org.primefaces.event.DragDropEvent;
import org.primefaces.event.SelectEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.*;

/**
 *	BeneficiaryController by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 *
 */

@Component
@Scope("view")
public class BeneficiaryMB extends BaseBackingBean implements Serializable {

    private static final Logger LOGGER = LoggerFactory.getLogger(BeneficiaryMB.class);
    private static final String ENTITY_URL = "/app/setting/settlement";

    @Autowired
    PayeeSharingFormulaOperationService sharingFormulaOperationService;
    @Autowired
    BankOperationService bankOperationService;
    @Autowired
    AgentOperationService agentOperationService;

    @Getter@Setter private BeneficiaryDto beneficiaryDto;
    @Getter@Setter private List<BeneficiaryDto> beneficiaryDtoList;
    @Getter@Setter private BeneficiaryDto selectedBeneficiaryDto;
    @Getter @Setter private String beneficaryId;
    @Getter @Setter private List<PreAgentRegDto> agentRegDtoList;

    @Getter @Setter private boolean newAndEditBtn = true;
    @Getter @Setter private String searchEntry;
    @Getter@Setter private Map<String, Object> bankTypeMap;


    /************************************************
     * Programmatic Page Flow Implementation
     * @param pageType
     ************************************************/

    public void redirectToPage(final String pageType) {
        redirect(ENTITY_URL + "/" + pageType);
    }


    /****************************************************
     * Page Initialization Activity
     ***************************************************/
    public void initList() {
        if (sharingFormulaOperationService != null) {
            LOGGER.info("*** Retrieving Beneficiary  ***");
            Optional<List<BeneficiaryDto>> beneficiaryDtos =
                    sharingFormulaOperationService.retrieveAllBeneficiary();

            this.beneficiaryDtoList = (beneficiaryDtos.isPresent()) ? beneficiaryDtos.get()
                    : new ArrayList<>();

            LOGGER.info("*** Retrieving Approved Agent List***");
            Optional<List<PreAgentRegDto>> agentRegDtos = agentOperationService.retrieveAllAgentRegistrationByStatus(
                    AppConstant.RegistrationStatus.APPROVE);
            this.agentRegDtoList = (agentRegDtos.isPresent())?agentRegDtos.get():new ArrayList<>();
            LOGGER.info("*** Completed Beneficiary and Approved Agent Retrieval ***");
        }
    }



    public void initNew() {
        if (sharingFormulaOperationService != null) {
            LOGGER.info("*** Initializing New Beneficiary Object ***");
            this.beneficiaryDto = BeneficiaryDto.builder().build();
            buildDropdown();
            LOGGER.info("*** Finished Initializing New Beneficiary Object ***");
        }
    }



    public void initEdit(){
       /* if (beneficiaryService != null){
            LOGGER.info("*** Retrieving Beneficiary Object for Edit ***");
            this.beneficiary = beneficiaryService.findByID(
                    EncDec.INSTANCE.decodeAndDecrypt(beneficiaryId));
            LOGGER.info("*** Retrieved {} Beneficiary Object for Edit ***",
                    this.beneficiary.getName());
        }*/
    }


    /********************************************
     *  Page Action Implementations
     ********************************************/
    public void saveNewEntity(){
        if(sharingFormulaOperationService != null && this.beneficiaryDto != null){
            try {
                // Save New Beneficary  Record
                LOGGER.info("Saving Beneficiary with the name {}", this.beneficiaryDto.getName());
                Optional<BeneficiaryDto> entity =
                        sharingFormulaOperationService.createBeneficiary(Optional.of(beneficiaryDto),
                                getCurrentAppUserDto());
                if(entity.isPresent()){
                    addInfoMessage("The New Beneficiary Details was Successfully saved!");
                    redirectToPage("payee");
                }else addErrorMessage("Error Creating new Beneficiary!");
            } catch (ModelAlreadyExistException maee) {
                maee.printStackTrace();
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    public void saveUpdatedEntity(){
        if(sharingFormulaOperationService != null && this.beneficiaryDto != null){
            try {

                LOGGER.info("*** Updating Beneficiary with the name {}",beneficiaryDto.getName());
                Optional<BeneficiaryDto> entity =
                        sharingFormulaOperationService.updateBeneficiary(Optional.of(beneficiaryDto),
                                getCurrentAppUserDto());
                if(entity != null){
                    addInfoMessage("The Beneficiary Details was Successfully Updated!");
                    redirectToPage("payee");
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


    public void onEditBeneficiaryDtoSelected(BeneficiaryDto abeneficiaryDto) {
        LOGGER.info("Editing Beneficiary with name {}", beneficiaryDto.getName());
        this.beneficiaryDto = abeneficiaryDto;
        newAndEditBtn = false;
    }

    public void onDeleteBeneficiaryDtoSelected(BeneficiaryDto abeneficiaryDto) {

        LOGGER.info("About Deleting the Beneficiary with name {}", abeneficiaryDto.getName());
        try {
            Optional<BeneficiaryDto> ar = sharingFormulaOperationService
                    .deleteBeneficiary(Optional.of(abeneficiaryDto));

            if(ar.isPresent())  {
                // Remove the selected Object from the list
                this.beneficiaryDtoList.remove(abeneficiaryDto);
                addInfoMessage("The Settlement Strategy  " + abeneficiaryDto.getName() +" was successfully removed!");
            }
            else addErrorMessage("Selected Settlement Strategy  COULD NOT be deleted");
        }catch(Exception ex) {
            ex.printStackTrace();
            addErrorMessage("The server cannot process your request at this time!");
        }
    }

    public void onAgentRecordDrop(DragDropEvent dndEvent) {
        PreAgentRegDto preAgentRegDto = (PreAgentRegDto) dndEvent.getData();

        // Check if the selected agent is already a beneficiary
        if(checkAgentExistInDatatable(preAgentRegDto)){
            agentRegDtoList.remove(preAgentRegDto);
            addErrorMessage("The Agent is already a Beneficiary!");
            return;
        }

        // Builder the new Beneficiary for saving
        this.beneficiaryDto = BeneficiaryDto.builder()
                .name(preAgentRegDto.getProfileName())
                .bankName(preAgentRegDto.getBankName())
                .bankId(preAgentRegDto.getBankId())
                .bankCode(preAgentRegDto.getBankCode())
                .accountNumber(preAgentRegDto.getAccntNumber())
                .bvn(preAgentRegDto.getBvn())
                .build();
        //Save the new Beneficiary Details
        saveNewEntity();
    }

    private boolean checkAgentExistInDatatable(PreAgentRegDto preAgentRegDto) {
        return this.beneficiaryDtoList.stream().anyMatch(beneficiaryDto1 -> beneficiaryDto1.getName()
                .equalsIgnoreCase(preAgentRegDto.getProfileName()));
    }

    public void filterList() {

        if (searchEntry == null || searchEntry.isEmpty()) {
            initList();
            return;
        }
    }


    public void enableFields() {
        LOGGER.info("Enabling Selected Beneficiary Fields for editing {}");
//        readOnlyFlag = false;
    }

    private void buildDropdown() {
        LOGGER.info("*** Build Dropdown for Bank Type ***");
        bankTypeMap = new HashMap<>();

        // Retrieve a list of the bankType
        Optional<List<BankDto>> bankDtoList = bankOperationService.retrieveAllBanks();

        for (BankDto bt : bankDtoList.get())
            bankTypeMap.put(bt.getName(), bt.getId());

    }


}
