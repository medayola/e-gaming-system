package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.PaymentMethod;
import com.cwg.egaming.domain.dto.PaymentDto;
import com.cwg.egaming.domain.dto.PaymentMethodDto;
import com.cwg.egaming.service.custom.PaymentOperationService;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;
import com.cwg.egaming.service.gen.PaymentMethodService;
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
 *	PaymentMethodController by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
@Component
@Scope("view")
public class PaymentMethodMB extends BaseBackingBean implements Serializable {

    private static final Logger LOGGER = LoggerFactory.getLogger(PaymentMethodMB.class);
    private static final String ENTITY_URL = "/app/setting/payment/paymentMethod";

    @Autowired
    PaymentMethodService paymentMethodService;
    @Autowired
    PaymentOperationService paymentOperationService;

    @Getter @Setter private PaymentMethod paymentMethod;
    @Getter @Setter private PaymentMethod selectedPaymentMethod;
    @Getter @Setter private List<PaymentMethodDto> paymentMethodList;
    @Getter @Setter private PaymentMethodDto paymentMethodDto;
    @Getter @Setter private String paymentMethodId;
    @Getter @Setter private boolean newAndEditBtn = true;
    @Getter @Setter private String searchEntry;
    @Getter@Setter private PaymentDto paymentDto;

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
            LOGGER.info("*** Retrieving Payment Status  ***");
            Optional<List<PaymentMethodDto>> paymentMethodDtos =
                    paymentOperationService.retrieveAllPaymentMethod();

            this.paymentMethodList = (paymentMethodDtos.isPresent()) ? paymentMethodDtos.get()
                    : new ArrayList<>();

            LOGGER.info("*** Retrieved {} Payment Method***",
                    this.paymentMethodList.size());
        }
    }

    public void initNew() {
        if (paymentOperationService != null) {
            LOGGER.info("*** Initializing New Payment Object ***");
            this.paymentMethodDto = PaymentMethodDto.builder().build();

            LOGGER.info("*** Finished Initializing New Payment  Object ***");
        }
    }

    public void initEdit() {
//        if (paymentMethodService != null){
//            this.paymentMethod = paymentMethodService.findByID(
//            EncDec.INSTANCE.decodeAndDecrypt(paymentMethodId));
//        }
    }

    /********************************************
     *  Page Action Implementations
     ********************************************/
    public void saveNewEntity() {
        if (paymentOperationService != null && this.paymentMethodDto != null) {
            try {
                // Save New Payment Method
                LOGGER.info("Saving Method with the name {}", this.paymentMethodDto.getName());
                Optional<PaymentMethodDto> entity =
                        paymentOperationService.createPaymentMethod(Optional.of(paymentMethodDto),
                                getCurrentAppUserDto());
                if (entity.isPresent()) {
                    addInfoMessage("The New Payment Method Details was Successfully saved!");
                    redirectToPage("strategy");
                } else addErrorMessage("Error Creating new Payment Method!");
            } catch (ModelAlreadyExistException maee) {
                maee.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    public void saveUpdatedEntity() {
        if (paymentOperationService != null && this.paymentMethodDto != null) {
            try {

                LOGGER.info("*** Updating Payment Method with the name {}", paymentMethodDto.getName());
                Optional<PaymentMethodDto> entity =
                        paymentOperationService.updatePaymentMethod(Optional.of(paymentMethodDto),
                                getCurrentAppUserDto());
                if (entity.isPresent()) {
                    addInfoMessage("The Payment Method Details was Successfully Updated!");
                    redirectToPage("paymentMethod");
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


    public void onEditPaymentMethodDtoSelected(PaymentMethodDto paymentMethodDto) {
        LOGGER.info("Editing PaymentMethod with name {}", paymentMethodDto.getName());
        this.paymentMethodDto = paymentMethodDto;
        newAndEditBtn = false;
    }

    public void onDeletePaymentMethodDtoSelected(PaymentMethodDto paymentMethodDto) {

        LOGGER.info("About Deleting the PaymentMethod with name {}", paymentMethodDto.getName());
        try {
            Optional<PaymentMethodDto> ar = paymentOperationService
                    .deletePaymentMethod(Optional.of(paymentMethodDto));

            if (ar.isPresent()) {
                // Remove the selected Object from the list
                this.paymentMethodList.remove(paymentMethodDto);
                addInfoMessage("The Payment Method  " + paymentMethodDto.getName() + " was successfully removed!");
            } else addErrorMessage("Selected  Payment Method  COULD NOT be deleted");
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


}