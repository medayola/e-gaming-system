package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.PaymentItem;
import com.cwg.egaming.domain.dto.PaymentItemDto;
import com.cwg.egaming.domain.util.EncDec;
import com.cwg.egaming.service.custom.PaymentOperationService;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;
import com.cwg.egaming.service.gen.PaymentItemService;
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

import org.primefaces.event.SelectEvent;
import org.primefaces.event.UnselectEvent;



/**
 *	PaymentItemController by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
@Component
@Scope("view")
public class PaymentItemMB extends BaseBackingBean implements Serializable {

    private static final Logger LOGGER = LoggerFactory.getLogger(PaymentItemMB.class);
    private static final String ENTITY_URL = "/app/setting/payment/item";

    @Autowired
    PaymentItemService paymentItemService;
    @Autowired
    PaymentOperationService paymentOperationService;

    @Getter @Setter private PaymentItem paymentItem;
    @Getter @Setter private PaymentItem selectedPaymentItem;
    @Getter @Setter private List<PaymentItemDto> paymentItemList;
    @Getter @Setter private String paymentItemId;
    @Getter @Setter private PaymentItemDto paymentItemDto;
    @Getter @Setter private boolean newAndEditBtn = true;
    @Getter @Setter private String searchEntry;
    /************************************************
     * Programmatic Page Flow Implementation
     * @param pageType
     ************************************************/
    public void redirectToPage(final String pageType) {
        switch (pageType) {
            case "LIST":
                redirect(ENTITY_URL + "/list");
                break;
            case "NEW":
                redirect(ENTITY_URL + "/new");
                break;
            case "EDIT": {
                String entityId = (selectedPaymentItem != null)
                        ? selectedPaymentItem.getIde()
                        : "";
                redirect(ENTITY_URL + "/edit/" + entityId);
            }
            break;
        }
    }


    /****************************************************
     * Page Initialization Activity
     ***************************************************/
    public void initList() {
        if (paymentOperationService != null) {
            LOGGER.info("*** Retrieving Payment Item  ***");
            Optional<List<PaymentItemDto>> paymentItemDtos =
                    paymentOperationService.retrieveAllPaymentItem();

            this.paymentItemList = (paymentItemDtos.isPresent()) ? paymentItemDtos.get()
                    : new ArrayList<>();

            LOGGER.info("*** Retrieved {} Payment Item***",
                    this.paymentItemList.size());
        }
    }

    public void initNew() {
        if (paymentOperationService != null) {
            LOGGER.info("*** Initializing New Payment Object ***");
            this.paymentItemDto = PaymentItemDto.builder().build();

            LOGGER.info("*** Finished Initializing New Payment  Object ***");
        }
    }

    public void initEdit() {
        if (paymentItemService != null) {
            this.paymentItem = paymentItemService.findByID(
                    EncDec.INSTANCE.decodeAndDecrypt(paymentItemId));
        }
    }

    /********************************************
     *  Page Action Implementations
     ********************************************/
    public void saveNewEntity() {
        if (paymentOperationService != null && this.paymentItemDto != null) {
            try {
                // Save New Payment Item
                LOGGER.info("Saving Item with the name {}", this.paymentItemDto.getPaymentCode());
                Optional<PaymentItemDto> entity =
                        paymentOperationService.createPaymentItem(Optional.of(paymentItemDto),
                                getCurrentAppUserDto());
                if (entity.isPresent()) {
                    addInfoMessage("The New Payment Item Details was Successfully saved!");
                    redirectToPage("item");
                } else addErrorMessage("Error Creating new Payment Item!");
            } catch (ModelAlreadyExistException maee) {
                maee.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void saveUpdatedEntity() {
        if (paymentOperationService != null && this.paymentItemDto != null) {
            try {

                LOGGER.info("*** Updating Payment Item with the name {}", paymentItemDto.getPaymentCode());
                Optional<PaymentItemDto> entity =
                        paymentOperationService.updatePaymentItem(Optional.of(paymentItemDto),
                                getCurrentAppUserDto());
                if (entity != null) {
                    addInfoMessage("The Payment Item Details was Successfully Updated!");
                    redirectToPage("item");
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
    public void onRowSelect(SelectEvent event) { }

    public void onEditPaymentItemDtoSelected(PaymentItemDto paymentItemDto) {
        LOGGER.info("Editing PaymentItem with name {}", paymentItemDto.getPaymentCode());
        this.paymentItemDto = paymentItemDto;
        newAndEditBtn = false;
    }

    public void onDeletePaymentItemDtoSelected(PaymentItemDto paymentStatusDto) {

        LOGGER.info("About Deleting the PaymentItem with name {}", paymentItemDto.getPaymentCode());
        try {
            Optional<PaymentItemDto> ar = paymentOperationService
                    .deletePaymentItem(Optional.of(paymentItemDto));

            if (ar.isPresent()) {
                // Remove the selected Object from the list
                this.paymentItemList.remove(paymentStatusDto);
                addInfoMessage("The Payment Item  " + paymentStatusDto.getPaymentCode() + " was successfully removed!");
                } else addErrorMessage("Selected  Payment Item  COULD NOT be deleted");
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