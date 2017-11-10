package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.PaymentOption;
import com.cwg.egaming.domain.dto.DocumentCycleDto;
import com.cwg.egaming.domain.dto.PaymentMethodDto;
import com.cwg.egaming.domain.dto.PaymentOptionDto;
import com.cwg.egaming.domain.dto.PolicyTypeDto;
import com.cwg.egaming.service.custom.PaymentOperationService;
import com.cwg.egaming.service.custom.PolicyOperationService;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;
import com.cwg.egaming.service.gen.PaymentOptionService;
import com.cwg.egaming.service.gen.PolicyTypeService;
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
 *	PaymentOptionController by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
@Component
@Scope("view")
public class PaymentOptionMB extends BaseBackingBean implements Serializable {

    private static final Logger LOGGER = LoggerFactory.getLogger(PaymentOptionMB.class);
    private static final String ENTITY_URL = "/app/setting/payment/option";

    @Autowired
    PaymentOptionService paymentOptionService;
    @Autowired
    PaymentOperationService paymentOperationService;
    @Autowired
    PolicyOperationService policyOperationService;

    @Getter @Setter private PaymentOption paymentOption;
    @Getter @Setter private PaymentOption selectedPaymentOption;
    @Getter @Setter private List<PaymentOptionDto> paymentOptionList;
    @Getter @Setter private PaymentOptionDto paymentOptionDto;
    @Getter @Setter private String paymentOptionId;
    @Getter @Setter private boolean newAndEditBtn = true;
    @Getter @Setter private String searchEntry;
    @Getter @Setter private Map<String, Object> paymentMethodMap;
    @Getter @Setter private Map<String, Object> policyTypeMap;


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
        if (paymentOperationService != null) {
            LOGGER.info("*** Retrieving Payment Option  ***");
            Optional<List<PaymentOptionDto>> paymentOptionDtos =
                    paymentOperationService.retrieveAllPaymentOption();

            this.paymentOptionList = (paymentOptionDtos.isPresent()) ? paymentOptionDtos.get()
                    : new ArrayList<>();

            LOGGER.info("*** Retrieved {} Payment Option***",
                    this.paymentOptionList.size());
        }
    }

    public void initNew() {
        if (paymentOperationService != null) {
            LOGGER.info("*** Initializing New Payment Object ***");
            this.paymentOptionDto = PaymentOptionDto.builder().build();
            buildDropdown();

            LOGGER.info("*** Finished Initializing New Payment  Object ***");
        }
    }

    public void initEdit() {
//        if (paymentOptionService != null){
//            this.paymentOption = paymentOptionService.findByID(
//            EncDec.INSTANCE.decodeAndDecrypt(paymentOptionId));
//        }
    }

    /********************************************
     *  Page Action Implementations
     ********************************************/
    public void saveNewEntity() {
        if (paymentOperationService != null && this.paymentOptionDto != null) {
            try {
                // Save New Payment Option
                LOGGER.info("Saving Option with the name {}", this.paymentOptionDto.getName());
                Optional<PaymentOptionDto> entity =
                        paymentOperationService.createPaymentOption(Optional.of(paymentOptionDto),
                                getCurrentAppUserDto());
                if (entity.isPresent()) {
                    addInfoMessage("The New Payment Option Details was Successfully saved!");
                    redirectToPage("option");
                } else addErrorMessage("Error Creating new Payment Option!");
            } catch (ModelAlreadyExistException maee) {
                maee.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void saveUpdatedEntity() {
        if (paymentOperationService != null && this.paymentOptionDto != null) {
            try {

                LOGGER.info("*** Updating Payment Option with the name {}", paymentOptionDto.getName());
                Optional<PaymentOptionDto> entity =
                        paymentOperationService.updatePaymentOption(Optional.of(paymentOptionDto),
                                getCurrentAppUserDto());
                if (entity != null) {
                    addInfoMessage("The PaymentOption Details was Successfully Updated!");
                    redirectToPage("option");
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

    public void onRowSelect(SelectEvent event) {
    }


    public void onEditPaymentOptionDtoSelected(PaymentOptionDto paymentOptionDto) {
        LOGGER.info("Editing Payment Option with name {}", paymentOptionDto.getName());
        this.paymentOptionDto = paymentOptionDto;
        newAndEditBtn = false;
    }

    public void onDeletePaymentOptionDtoSelected(PaymentOptionDto paymentOptionDto) {

        LOGGER.info("About Deleting the PaymentOption with name {}", paymentOptionDto.getName());
        try {
            Optional<PaymentOptionDto> ar = paymentOperationService
                    .deletePaymentOption(Optional.of(paymentOptionDto));

            if (ar.isPresent()) {
                // Remove the selected Object from the list
                this.paymentOptionList.remove(paymentOptionDto);
                addInfoMessage("The Payment Option  " + paymentOptionDto.getName() + " was successfully removed!");
            } else addErrorMessage("Selected  Payment Status  COULD NOT be deleted");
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


    public void enableFields() {
        LOGGER.info("Enabling Selected Payment Status Fields for editing {}");
//        readOnlyFlag = false;
    }

    private void buildDropdown() {
        LOGGER.info("*** Build Dropdown for Payment Method ***");
        paymentMethodMap = new HashMap<>();
        policyTypeMap = new HashMap<>();

        // Retrieve a list of the bankType
        Optional<List<PaymentMethodDto>> paymentMethodDtoList = paymentOperationService.retrieveAllPaymentMethod();

        for (PaymentMethodDto pmt : paymentMethodDtoList.get())
            paymentMethodMap.put(pmt.getName(), pmt.getId());

        // Retrieve a list of the document Cycle
        Optional<List<PolicyTypeDto>> policyTypeDtoList = policyOperationService.retrieveAllPolicyType();

        for (PolicyTypeDto bt : policyTypeDtoList.get())
            policyTypeMap.put(bt.getName(), bt.getId());


    }

}