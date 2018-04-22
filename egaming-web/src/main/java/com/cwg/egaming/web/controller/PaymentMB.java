package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.dto.PaymentDto;
import com.cwg.egaming.domain.dto.PaymentInvoiceDto;
import com.cwg.egaming.domain.dto.PaymentMethodDto;
import com.cwg.egaming.domain.dto.PaymentOptionDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.domain.util.EncDec;
import com.cwg.egaming.service.custom.PaymentOperationService;
import com.cwg.egaming.service.custom.SettlementAndSplittingOperationService;
import com.cwg.egaming.service.custom.UtilOperationService;
import com.cwg.egaming.service.dto.CustomPaymentDto;
import com.cwg.egaming.service.dto.CustomPaymentOptionDto;
import com.cwg.egaming.service.dto.CustomerProductDetailsDto;
import com.cwg.egaming.service.dto.ResponseStatusDto;
import com.cwg.egaming.service.dto.model.FormField;
import com.cwg.egaming.service.exception.DuplicateApplicationReferenceException;
import com.cwg.egaming.service.exception.InvalidPaymentProcessorException;
import com.cwg.egaming.service.exception.ModelNotFoundException;
import com.cwg.egaming.web.util.BaseBackingBean;
import lombok.Getter;
import lombok.Setter;
import org.primefaces.event.SelectEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import javax.faces.context.FacesContext;
import java.io.Serializable;
import java.util.*;

/**
 * @author: Fatimah Alayaki
 * @email: medayola@gmail.com, fatimah.alayaki@cwg-plc.com
 * @createdDate: 7/12/2017
 */
@Component
@Scope("view")
public class PaymentMB extends BaseBackingBean implements Serializable {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(PaymentMB.class);
    private  static final String ENTITY_URL = "/pay";

    private PaymentOperationService paymentOperationService;
    private UtilOperationService utilOperationService;
    private SettlementAndSplittingOperationService splittingOperationService;

    @Autowired
    public PaymentMB(PaymentOperationService paymentOperationService,
                     UtilOperationService utilOperationService,
                     SettlementAndSplittingOperationService splittingOperationService) {

        this.paymentOperationService = paymentOperationService;
        this.utilOperationService = utilOperationService;
        this.splittingOperationService = splittingOperationService;
    }

    @Getter@Setter private CustomPaymentDto customPaymentDto;
    @Getter@Setter private CustomPaymentDto selectedCustomPaymentDto;

    @Getter@Setter private CustomerProductDetailsDto customerProductDetailsDto;
    @Getter@Setter private List<CustomPaymentDto> paymentMethodList;
    @Getter@Setter private List<CustomPaymentOptionDto> customPaymentOptionDtos;
    @Getter@Setter private List<PaymentMethodDto> paymentMethodListDto;
    @Getter@Setter private List<PaymentOptionDto> paymentOptionDtoList;
    @Getter@Setter private PaymentMethodDto selectedPaymentMethodListDto;
    @Getter@Setter private PaymentOptionDto selectedPaymentOptionDto;
    @Getter@Setter private String cartCode;
    @Getter@Setter private String  paymentId;
    @Getter@Setter private String  paymentProcessorUrl;
    @Getter@Setter private List<FormField> formFields;
    @Getter@Setter private String transRef;
    @Getter@Setter private Map<String, List<FormField>> field;

    @Getter @Setter private boolean newAndEditBtn = true;
    @Getter @Setter private String searchEntry;

    /************************************************
        * Programmatic Page Flow Implementation
        * @param pageType
        ************************************************/
    public void redirectToPage(final String pageType) {
    redirect(ENTITY_URL + "/" + pageType);
}


    /***************************************************
    * Page Initialization Activity
    **************************************************/

   public void initPaymentProcessor () {
       if (paymentOperationService != null) {
           LOGGER.info("*** Retrieving Payment Method  ***");


           customerProductDetailsDto = (CustomerProductDetailsDto) getFromSession(cartCode);
           LOGGER.info("Policy {}", customerProductDetailsDto);

           try {
               Optional<List<CustomPaymentOptionDto>> customPaymentDtoOptional =
                       paymentOperationService.retrievePaymentOptionByAllPaymentMethod(
                               customerProductDetailsDto.getProductDetails().getProductCode());

               customPaymentOptionDtos = (customPaymentDtoOptional.isPresent()) ? customPaymentDtoOptional.get()
                       : new ArrayList<>();

           }catch (ModelNotFoundException mnf){
               addErrorMessage(mnf.getArgumentSupplied());
           }catch (Exception ex){
               redirect(DEFAULT_URL);
           }

       }
   }

    /********************************************
    *  Event Action Implementations
    ********************************************/
   public void onPaymentOptionSelected(PaymentOptionDto paymentOptionDto) {
       if (Optional.ofNullable(paymentOperationService).isPresent()) {
           selectedPaymentOptionDto = paymentOptionDto;
           LOGGER.info("*** Initializing New Payment Object *** {}", selectedPaymentOptionDto);

           try {
               // Check if the application has already been invoiced for payment
//               paymentOperationService.validatePaymentDuplicateEntry(customerProductDetailsDto);
//               paymentOperationService.findPaymentInvoiceByApplicatinFormId(customerProductDetailsDto.getProductDetails().getProductCode())

               if(selectedPaymentOptionDto.getCategory().equalsIgnoreCase(AppConstant.PaymentCategory.API_LEVEL)) {

                   Optional<ResponseStatusDto> responseStatusDto = paymentOperationService
                           .processPaymentViaPaymentProcessor(customerProductDetailsDto,selectedPaymentOptionDto,
                                   0,getCurrentAppUserDTO());
                   //LOGGER.info(" am here {} ", getCurrentAppUserDTO());
                   if(!responseStatusDto.isPresent()) {
                       addErrorMessage("The Selected Payment Processing Channel could not complete the transaction");
                       return;
                   }
                   LOGGER.info("Found objectMap {}", responseStatusDto.get());
//                   addToSession(getCurrentSession(), responseStatusDto.get());

                   redirect("/pay/customer-reference?transactionId=" +
                           responseStatusDto.get().getPayDirectResponseDto().getResponseEntity().getBody().getServiceNumber());

               }else if(selectedPaymentOptionDto.getCategory().equalsIgnoreCase(AppConstant.PaymentCategory.WEB_LEVEL)) {
                   // Update the Payment with the item Code
                   customerProductDetailsDto.getProductDetails().setProductCode(selectedPaymentOptionDto.getName());

                   // Process the payment
                   Optional<Map<String, List<FormField>>> objectMap = paymentOperationService
                           .processPaymentViaPaymentProcessor(customerProductDetailsDto,
                                   selectedPaymentOptionDto, getCurrentAppUserDTO());

                   if(!objectMap.isPresent()) {
                       addErrorMessage("The Selected Payment Processing Channel could not complete the transaction");
                       return;
                   }
                   LOGGER.info("Found objectMap {}", objectMap);
                   addToSession(getCurrentSession(), objectMap);
                   redirect(PUBLIC_PAYMENT_PROCESSOR);

               }

           } catch (InvalidPaymentProcessorException e) {
               e.printStackTrace();
               addErrorMessage("The Chosen Payment Processor Service is currently unavailable");
           } catch (DuplicateApplicationReferenceException e) {
               //e.printStackTrace();
               addErrorMessage(e.getMessage());
           }

       }
   }


    /*************************************************
    * Event Handlers
    * @param event
    **************************************************/
    public void onRowSelect(SelectEvent event) {}

    public void onPaymentMethodSelected(PaymentMethodDto paymentMethodDto) {
            LOGGER.info("*** Retrieving Payment Option for  *** {}",paymentMethodDto );
        try {
            Optional<List<PaymentOptionDto>> paymentOptionDtoListOptional =
                    paymentOperationService.retrievePaymentOptionByPaymentMethod(
                            paymentMethodDto.getId(), customerProductDetailsDto.getProductDetails().getProductCode());

            this.paymentOptionDtoList = (paymentOptionDtoListOptional.isPresent())?paymentOptionDtoListOptional.get()
                    : new ArrayList<>();

            LOGGER.info("*** Retrieved {} Payment Option ***", this.paymentOptionDtoList.size());
            LOGGER.info("the payment Option retrieved {}:" ,paymentOptionDtoListOptional.get());
        } catch (ModelNotFoundException e) {
            e.printStackTrace();
            addErrorMessage("Expired Session");
            redirect(DEFAULT_URL);
        }catch (NullPointerException e) {
            e.printStackTrace();
            redirect(DEFAULT_URL);
        }

    }

    public void enableFields() {
        LOGGER.info("Enabling Selected Payment Status Fields for editing {}");
//        readOnlyFlag = false;
    }

    public void computeProcessorRequestForViewAction() {
        Optional<Map<String, List<FormField>>> fields =
                (Optional<Map<String, List<FormField>>>) getFromSession(getCurrentSession());

        field = fields.isPresent()?fields.get():new HashMap<>();

        for (String key : field.keySet()) {
            paymentProcessorUrl = key;
            formFields = field.get(key);
        }

        LOGGER.info("Payment ProcessorURL {}", paymentProcessorUrl);
        LOGGER.info("Payment FormField {}", formFields);
    }

    public void processResponseFromPaymentProcessor() {
        LOGGER.info("*** start callback response ***");

        FacesContext facesContext = FacesContext.getCurrentInstance();
        Map<String, String> parameterMap = facesContext.getExternalContext().getRequestParameterMap();

        //internal transaction id sent out
        String switch_trans_id = parameterMap.get("tn"); //Get this from the switch response
        LOGGER.info("Retrieve the Encrypted Payment Details from Switch {}", switch_trans_id);

        try {
            if (switch_trans_id == null) {
                LOGGER.error("invalid application call");
                redirect(DEFAULT_URL);
                return;
            }

            LOGGER.debug("decoding transaction id");
            switch_trans_id = EncDec.INSTANCE.decodeAndDecrypt(switch_trans_id);

            LOGGER.info("*** Retrieved Decrypted Payment Details {} ***", switch_trans_id);
            // Retrieve the actual transaction id
            String[] retValue = switch_trans_id.split(":");

            if (retValue.length != 2) {
                LOGGER.error("invalid application call, invalid reference decoded");
                redirect("/");
                return;
            }

            String trans_id = retValue[0];// Get the transaction id
            LOGGER.info("*** Retrieve the selected Transaction ID {} ***", trans_id);
            // Retrieve the paid amount
            String amount_paid = retValue[1];
            //if any parameter is null redirect to home page
            if (amount_paid == null || trans_id == null) {

                LOGGER.error("invalid transaction");
                redirect("/");
                return;
            }

            // Retrieve the selected SwitchBillPayment
            LOGGER.info("*** Retrieve the selected Payment amount {} ***", amount_paid);
            Optional<PaymentInvoiceDto> paymentInvoice = paymentOperationService
                    .findPaymentInvoiceBySwitchId(trans_id);

            if (!paymentInvoice.isPresent()) {
                LOGGER.error("Transaction not found in  the system, thank u for trying to hack me");
                redirect("/");
                return;
            }

            String switchResponseParams = utilOperationService.buildSwitchResponseJson(parameterMap);
            // update the SwitchBillDto Details
            PaymentInvoiceDto paymentInvoiceDto = paymentInvoice.get();
            paymentInvoiceDto.setSwitchResponse(switchResponseParams);

            Optional<PaymentMethodDto> paymentMethodDto = paymentOperationService
                    .retrieveOnePaymentMethodByPaymentOption(paymentInvoiceDto.getPaymentOptionId());
            LOGGER.info("Payment method {}", paymentMethodDto);
            if(!paymentMethodDto.isPresent()) return;

            //validate payment if it went through
            String strippedAmount = amount_paid.replace(".", "");
            LOGGER.info("*** Amount paid is {} ***", strippedAmount);
            LOGGER.info("about to validate switch call back");

            boolean switchResponseStatus = utilOperationService.selectSwitchResponseStrategy(
                    Optional.of(paymentInvoiceDto), paymentMethodDto,
                    strippedAmount, paymentInvoiceDto.getRequestSwitch(), parameterMap);
            LOGGER.debug("check if the response was successful");

            if (switchResponseStatus) {

                // Get the status response
                Optional<ResponseStatusDto> responseStatusDto = paymentOperationService.getTransactionStatus(
                        paymentMethodDto.get().getName().toLowerCase(), parameterMap);

                if(!responseStatusDto.isPresent()) return;
                else if(!responseStatusDto.get().isResponseCodeFlag()) {
                    LOGGER.info("Status Response {}", responseStatusDto.get().getResponseCode());
                    return;
                }

                //fix make sure payment has not already been logged in the system
                //causes double records on use refresh
                boolean doesPaymentExist = paymentOperationService
                        .checkPaymentExistenceByInvoiceId(paymentInvoiceDto.getId());

                if (!doesPaymentExist) {
                    paymentInvoiceDto.setPaymentStatusId(AppConstant.PaymentStatus.PAID);
                    paymentInvoiceDto.setSwitchResponse(responseStatusDto.get().getFullResponseFromPaymentProcessor());

                    Optional<PaymentDto> payment = paymentOperationService.processAndSaveSuccessfulSwitchResponse(
                            Optional.of(paymentInvoiceDto),
                            amount_paid, parameterMap, getCurrentAppUserDTO());

                    if (payment.isPresent()) {
                        processSettlementDetails(Optional.ofNullable(paymentInvoiceDto), payment);
                        redirect("/pay/payment-receipt?transactionId=" + paymentInvoiceDto.getSwitchTransactionId());
                    } else {
                        redirect("/failed");
                        return;
                    }
//                        redirect("/");

                } else {
                    LOGGER.debug("payment has already been logged redirecting to receipt page");

                }

            } else {

                redirect("/failed");

            }
        }catch(Exception exc) {
            exc.printStackTrace();
            redirect("/failed");
        }

    }

    @Async
    protected void processSettlementDetails(Optional<PaymentInvoiceDto> paymentInvoiceDto,
                                            Optional<PaymentDto> paymentDto) {

        if(!paymentInvoiceDto.isPresent() || !paymentDto.isPresent()) {
            LOGGER.error("*** No matching Invoice for the Payment {} or {} ***", paymentInvoiceDto, paymentDto);
            return;
        }

        String paymentReference = paymentInvoiceDto.get().getBillTransactionRef();

        LOGGER.info("*** Registering the settlement details ***");
        splittingOperationService
                .performSplit(paymentDto.get().getAmountPaid(), paymentReference,
                        AppConstant.SettlementOptions.SPLIT_AND_SETTLE, getCurrentAppUserDTO());
        LOGGER.info("*** Finished registering the settlement details ***");
    }


}
