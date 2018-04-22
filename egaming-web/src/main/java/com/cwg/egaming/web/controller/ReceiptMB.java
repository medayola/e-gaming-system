package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.dto.*;
import com.cwg.egaming.service.custom.DocumentOperationService;
import com.cwg.egaming.service.custom.PaymentOperationService;
import com.cwg.egaming.service.custom.UtilOperationService;
import com.cwg.egaming.service.dto.CustomApplicationDto;
import com.cwg.egaming.service.dto.CustomPaymentDto;
import com.cwg.egaming.service.dto.CustomerProductDetailsDto;
import com.cwg.egaming.service.dto.model.FormField;
import com.cwg.egaming.service.dto.paydirect.PayDirectResponseDto;
import com.cwg.egaming.web.dto.PremiumDetailsDto;
import com.cwg.egaming.web.dto.ReceiptDto;
import com.cwg.egaming.web.util.BaseBackingBean;
import com.google.gson.Gson;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.*;

/**
 * @author: Fatimah Alayaki
 * @email: medayola@gmail.com, fatimah.alayaki@cwg-plc.com
 * @createdDate: 7/12/2017
 */
@Component
@Scope("view")
public class ReceiptMB extends BaseBackingBean implements Serializable {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(ReceiptMB.class);
    private  static final String ENTITY_URL = "/pay";

    private PaymentOperationService paymentOperationService;
    private UtilOperationService utilOperationService;
    private DocumentOperationService documentOperationService;

    @Autowired Gson gson;

    @Getter@Setter private CustomPaymentDto customPaymentDto;
    @Getter@Setter private CustomApplicationDto customApplicationDto;
    @Getter@Setter private ReceiptDto receiptDto;

    @Getter@Setter private CustomerProductDetailsDto customerProductDetailsDto;
    @Getter@Setter private List<CustomPaymentDto> paymentMethodList;
    @Getter@Setter private List<PaymentMethodDto> paymentMethodListDto;
    @Getter@Setter private List<PaymentOptionDto> paymentOptionDtoList;
    @Getter@Setter private PaymentMethodDto selectedPaymentMethodListDto;
    @Getter@Setter private PaymentOptionDto selectedPaymentOptionDto;
    @Getter@Setter private String transactionId;
    @Getter@Setter private String  paymentId;
    @Getter@Setter private String  paymentProcessorUrl;
    @Getter@Setter private List<FormField> formFields;
    @Getter@Setter private String transRef;
    @Getter@Setter private Map<String, List<FormField>> field;

    @Getter @Setter private boolean newAndEditBtn = true;
    @Getter @Setter private String searchEntry;

    @Autowired
    public ReceiptMB(PaymentOperationService paymentOperationService,
                     UtilOperationService utilOperationService,
                     DocumentOperationService documentOperationService) {
        this.paymentOperationService = paymentOperationService;
        this.utilOperationService = utilOperationService;
        this.documentOperationService = documentOperationService;
    }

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
   public void initCustomerReference () {

       //removeFromSession(getCurrentSession());

       if (paymentOperationService != null) {
           LOGGER.info("*** Retrieving Payment Receipt {} ***", transactionId);
           Optional<PaymentInvoiceDto> paymentInvoiceDto = paymentOperationService
                   .findPaymentInvoiceBySwitchId(transactionId);

           if(!paymentInvoiceDto.isPresent()){redirect("/"); return;}
           LOGGER.info("*** Retrieving Generated Customer Reference {} ***", paymentInvoiceDto.get());

           PayDirectResponseDto payDirectResponseDto=gson.fromJson(paymentInvoiceDto.get().getSwitchResponse()
                   ,PayDirectResponseDto.class);

           try {
               LOGGER.info("************** custom application dto ****************");


               Optional<CustomApplicationDto> customApplicationDto = documentOperationService.
                       getApplicationFormById(paymentInvoiceDto.get().getBillTransactionRef());

               LOGGER.info(" amount {} ", customApplicationDto.get().getApplicationFormDto().getAmount());

               receiptDto = ReceiptDto.builder()
                       .receiptNo(payDirectResponseDto.getResponseEntity().getBody().getCustomerReference())
                       .receiptDate((ZonedDateTime.now()))
                       .recipientName(payDirectResponseDto.getResponseEntity().getBody().getFirstName())
                      // .recipientAddress(customApplicationDto.get().getAddress())
                       .recipientPhone(payDirectResponseDto.getResponseEntity().getBody().getEmail())
                      // .subTotalAmount(subTotal)
                       .totalAmount(customApplicationDto.get().getApplicationFormDto().getAmount())
                      // .charges(new BigDecimal(0))
                       //.premiumDetailsDtoList(premiumDetailsDtos)
                       .build();

               LOGGER.info("Invoice {}", paymentInvoiceDto);
           }catch (Exception exx){
               exx.printStackTrace();
               redirect("/");
           }
       }
   }

    public void initReceipt () {

        if (paymentOperationService != null) {
            LOGGER.info("*** Retrieving Payment Invoice {} ***", transactionId);
            Optional<PaymentInvoiceDto> paymentInvoiceDto = paymentOperationService
                    .findPaymentInvoiceBySwitchId(transactionId);

            if(!paymentInvoiceDto.isPresent()){redirect("/"); return;}
            LOGGER.info("*** Retrieving Payment Invoice {} ***", paymentInvoiceDto.get());
           Optional<PaymentDto> paymentDto = paymentOperationService
                   .findPaymentByInvoiceId(paymentInvoiceDto.get().getId());

           LOGGER.info("*** Retrieving Payment Receipt {} ***", paymentDto.get());
            Optional<CustomApplicationDto> applicationFormDto = documentOperationService.getApplicationFormById(
                    paymentInvoiceDto.get().getBillTransactionRef());

            if(!applicationFormDto.isPresent()) {redirect(DEFAULT_URL); return;}
            this.customApplicationDto = applicationFormDto.get();

            buildReceipt(applicationFormDto.get().getApplicationFormDto(),
                    paymentDto.get(),
                    paymentInvoiceDto.get().getBillTransactionRef().replaceAll("[^\\d]", ""));

        }
    }

    private void buildReceipt(ApplicationFormDto applicationFormDto, PaymentDto paymentDto, String receiptNo) {

        List<PremiumDetailsDto> premiumDetailsDtos = buildPremiumDetails(applicationFormDto);

        BigDecimal totalAmount = premiumDetailsDtos
                .stream()
                .map(PremiumDetailsDto::getAmount)
                .reduce(BigDecimal::add)
                .get();

        // This for demo please
        BigDecimal subTotal = totalAmount;

        try {
            receiptDto = ReceiptDto.builder()
                    .receiptNo(receiptNo)
                    .receiptDate(paymentDto.getPaymentDate())
                    .recipientName(customApplicationDto.getFirstName()+ " " + customApplicationDto.getLastName())
                    .recipientAddress(customApplicationDto.getAddress())
                    .recipientEmail((customApplicationDto.getEmail() != null
                            && customApplicationDto.getEmail().contains("@"))? customApplicationDto.getEmail() : "")
                    .recipientPhone(customApplicationDto.getPhoneNumber())
                    .subTotalAmount(subTotal)
                    .totalAmount(totalAmount)
                    .charges(new BigDecimal(0))
                    .premiumDetailsDtoList(premiumDetailsDtos)
                    .build();
        }catch (Exception exx){
            exx.printStackTrace();
            redirect("/");
        }
    }

    /*private List<PremiumDetailsDto> buildPremiumDetails(String id) {
        Optional<List<CartLineItemDto>> cartLineItemDtos = paymentOperationService.getCartDetails(Optional.of(id));
        // Iterate through the list an build the PremiumDetails
        if(!cartLineItemDtos.isPresent() || cartLineItemDtos.get().isEmpty()) return new ArrayList<>();
        List<PremiumDetailsDto> premiumDetailsDtos = new ArrayList<>();

        cartLineItemDtos.get().stream().forEach(cartLineItemDto -> premiumDetailsDtos.add(PremiumDetailsDto.builder()
                .productType(cartLineItemDto.getProductName())
                .productionDate(new Date())
                .productNo(cartLineItemDto.getPolicyTypeId().replaceAll("[^\\d]", "").substring(0, 7))
                .duration(1)
                .expiryDate(ZonedDateTime.now().plusYears(1).toLocalDate() )
                .amount(cartLineItemDto.getProductPrice())
                .build()));

        return premiumDetailsDtos;
    }*/

    private List<PremiumDetailsDto> buildPremiumDetails(ApplicationFormDto applicationFormDto) {
        if(applicationFormDto == null) return new ArrayList<>();
        List<PremiumDetailsDto> premiumDetailsDtos = new ArrayList<>();

        premiumDetailsDtos.add(PremiumDetailsDto.builder()
                .productType(applicationFormDto.getDocumentTypeName())
                .productionDate(new Date())
                .productNo(applicationFormDto.getReferenceCode())
                .amount(applicationFormDto.getAmount())
                .build());

        return premiumDetailsDtos;
    }



}
