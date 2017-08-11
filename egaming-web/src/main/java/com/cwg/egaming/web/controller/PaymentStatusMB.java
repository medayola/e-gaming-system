package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.PaymentStatus;
import com.cwg.egaming.domain.dto.PaymentStatusDto;
import com.cwg.egaming.domain.util.EncDec;
import com.cwg.egaming.service.custom.PaymentOperationService;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;
import com.cwg.egaming.service.gen.PaymentStatusService;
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
 *	PaymentStatusController by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
@Component
@Scope("view")
public class PaymentStatusMB extends BaseBackingBean implements Serializable {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(PaymentStatusMB.class);
    private  static final String ENTITY_URL = "/app/setting/payment/paymentStatus";

    @Autowired
    PaymentStatusService paymentStatusService;
    @Autowired
    PaymentOperationService paymentOperationService;

    @Getter@Setter private PaymentStatus paymentStatus;
    @Getter@Setter private PaymentStatus selectedPaymentStatus;
    @Getter@Setter private List<PaymentStatusDto> paymentStatusList;
    @Getter@Setter private String  paymentStatusId;
    @Getter@Setter private PaymentStatusDto paymentStatusDto;
    @Getter @Setter private boolean newAndEditBtn = true;
    @Getter @Setter private String searchEntry;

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
    public void initList(){
        if (paymentOperationService != null) {
            LOGGER.info("*** Retrieving Payment Status  ***");
            Optional<List<PaymentStatusDto>> paymentStatusDtos =
                    paymentOperationService.retrieveAllPaymentStatus();

            this.paymentStatusList = (paymentStatusDtos.isPresent()) ? paymentStatusDtos.get()
                    : new ArrayList<>();

            LOGGER.info("*** Retrieved {} Payment Status***",
                    this.paymentStatusList.size());
        }
    }

    public void initNew(){
        if (paymentOperationService != null) {
            LOGGER.info("*** Initializing New Payment Object ***");
            this.paymentStatusDto = PaymentStatusDto.builder().build();

            LOGGER.info("*** Finished Initializing New Payment  Object ***");
        }
    }
    public void initEdit(){
        if (paymentStatusService != null){
            this.paymentStatus = paymentStatusService.findByID(
            EncDec.INSTANCE.decodeAndDecrypt(paymentStatusId));
        }
    }

    /********************************************
     *  Page Action Implementations
     ********************************************/
    public void saveNewEntity(){
        if(paymentOperationService != null && this.paymentStatusDto != null){
            try {
                // Save New Payment Status
                LOGGER.info("Saving Status with the name {}", this.paymentStatusDto.getType());
                Optional<PaymentStatusDto> entity =
                        paymentOperationService.createPaymentStatus(Optional.of(paymentStatusDto),
                                getCurrentAppUserDto());
                if(entity.isPresent()){
                    addInfoMessage("The New Payment Status Details was Successfully saved!");
                    redirectToPage("strategy");
                }else addErrorMessage("Error Creating new Payment Status!");
            } catch (ModelAlreadyExistException maee) {
                maee.printStackTrace();
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    public void saveUpdatedEntity(){
        if(paymentOperationService != null && this.paymentStatusDto != null){
            try {

                LOGGER.info("*** Updating Payment Status with the name {}",paymentStatusDto.getType());
                Optional<PaymentStatusDto> entity =
                        paymentOperationService.updatePaymentStatus(Optional.of(paymentStatusDto),
                                getCurrentAppUserDto());
                if(entity != null){
                    addInfoMessage("The PaymentStatus Details was Successfully Updated!");
                    redirectToPage("paymentstatus");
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


    public void onEditPaymentStatusDtoSelected(PaymentStatusDto paymentStatusDto) {
        LOGGER.info("Editing PaymentStatus with name {}", paymentStatusDto.getType());
        this.paymentStatusDto = paymentStatusDto;
        newAndEditBtn = false;
    }

    public void onDeletePaymentStatusDtoSelected(PaymentStatusDto paymentStatusDto) {

        LOGGER.info("About Deleting the PaymentStatus with name {}", paymentStatusDto.getType());
        try {
            Optional<PaymentStatusDto> ar = paymentOperationService
                    .deletePaymentStatus(Optional.of(paymentStatusDto));

            if(ar.isPresent())  {
                // Remove the selected Object from the list
                this.paymentStatusList.remove(paymentStatusDto);
                addInfoMessage("The Payment Status  " + paymentStatusDto.getType() +" was successfully removed!");
            }
            else addErrorMessage("Selected  Payment Status  COULD NOT be deleted");
        }catch(Exception ex) {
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

//    private void buildDropdown() {
//        LOGGER.info("*** Build Dropdown for Bank Type ***");
//        bankTypeMap = new HashMap<>();
//
//        // Retrieve a list of the bankType
//        Optional<List<BankDto>> bankDtoList = bankOperationService.retrieveAllBanks();
//
//        for (BankDto bt : bankDtoList.get())
//            bankTypeMap.put(bt.getName(), bt.getId());
//
//    }


}