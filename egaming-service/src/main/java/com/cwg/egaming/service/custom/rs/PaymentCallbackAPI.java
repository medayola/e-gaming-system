package com.cwg.egaming.service.custom.rs;

import com.cwg.egaming.domain.dto.PaymentDto;
import com.cwg.egaming.domain.dto.PaymentInvoiceDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.custom.PaymentOperationService;
import com.cwg.egaming.service.custom.SettlementAndSplittingOperationService;
import com.cwg.egaming.service.dto.PaymentUpdateRequestDto;
import com.cwg.egaming.service.dto.SettlementRequestDto;
import com.cwg.egaming.service.dto.api.ApiError;
import com.cwg.egaming.service.dto.api.ApiErrors;
import com.cwg.egaming.service.dto.api.ApiResponse;
import org.apache.commons.lang.WordUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import javax.ws.rs.Consumes;
import javax.ws.rs.Produces;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 11/2/17
 */

@RestController
@Produces(MediaType.APPLICATION_JSON_VALUE)
@Consumes(MediaType.APPLICATION_JSON_VALUE)
@RequestMapping(ApiBase.BASE_PATH)
public class PaymentCallbackAPI extends ApiBase {

    private static final Logger LOGGER = LoggerFactory.getLogger(PaymentCallbackAPI.class);

    private PaymentOperationService paymentOperationService;
    private SettlementAndSplittingOperationService splittingOperationService;

    @Autowired
    public PaymentCallbackAPI(PaymentOperationService paymentOperationService,
                              SettlementAndSplittingOperationService splittingOperationService) {
        this.paymentOperationService = paymentOperationService;
        this.splittingOperationService = splittingOperationService;
    }

    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(value = ApiBase.UPDATE_PAYMENT_REFERENCE)
    public ResponseEntity<ApiResponse> processAndUpdatePaymentReference(
            @RequestBody PaymentUpdateRequestDto requestDto) {

        LOGGER.info("\n*********** UPDATE PENDING CUSTOMER PAYMENT TRANSACTION ************");
        LOGGER.info(" **** Payment Update Request Payload {} ***", requestDto);

        ApiResponse response = null;
        List<ApiError> apiErrors = new ArrayList<>();

        LOGGER.info("**** Validating the Request Payload ***");
        apiErrors = validateEntries(requestDto);

        if(!apiErrors.isEmpty()) {
            LOGGER.error("Invalid Request {}", apiErrors);
            response = ApiResponse.builder()
                    .statusCode(HttpStatus.NO_CONTENT.value())
                    .apiErrors(new ApiErrors(apiErrors.size(), apiErrors))
                    .build();
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        Optional<PaymentDto> paymentDto;

        try {
            //internal transaction id sent out
            String switch_trans_id = requestDto.getTransactionId(); //Get this from the switch response
            LOGGER.info("*** CallBack: Retrieve the selected Switch Transaction Id {}", switch_trans_id);

            // Retrieve the selected SwitchBillPayment
            LOGGER.info("Retrieve the selected PaymentInvoice {}", switch_trans_id, requestDto.getAmount());
            Optional<PaymentInvoiceDto> paymentInvoiceDto =
                    paymentOperationService.findPaymentInvoiceBySwitchId(switch_trans_id);

            if(!paymentInvoiceDto.isPresent()) {
                apiErrors.add(new ApiError(HttpStatus.NOT_FOUND.value()+"",
                        "Transaction Id does not exist"));

                LOGGER.error("Invalid Request {}", apiErrors);
                return new ResponseEntity<>(ApiResponse.builder()
                        .statusCode(HttpStatus.NOT_FOUND.value())
                        .apiErrors(new ApiErrors(apiErrors.size(), apiErrors))
                        .build(),
                        HttpStatus.BAD_REQUEST);
            }


            paymentDto = paymentOperationService.processAndSaveSuccessfulSwitchResponse(
                        paymentInvoiceDto, requestDto, null);

            // Make a call to process the settlement details
            processSettlementDetails(paymentDto);

        }catch (Exception ex) {
            ex.printStackTrace();
            apiErrors.add(new ApiError(HttpStatus.NOT_FOUND.value()+"", ex.getMessage()));

            LOGGER.error("Error: Invalid Request {}", apiErrors);
            return new ResponseEntity<>(ApiResponse.builder()
                    .statusCode(HttpStatus.NOT_FOUND.value())
                    .apiErrors(new ApiErrors(apiErrors.size(), apiErrors))
                    .build(),
                    HttpStatus.BAD_REQUEST);
        }


        //Process the success
        if(apiErrors.isEmpty()) {
            response = ApiResponse.builder()
                    .statusCode(0)
                    .requestedCommand(ApiBase.UPDATE_PAYMENT_REFERENCE)
                    .requestSuccessful(true)
                    .build();
        }

        LOGGER.info("Request Processed Successfully with status Ok {}", response);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }



    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(value = ApiBase.PEFORM_OUTSTANDING_SETTLEMENT)
    public ResponseEntity<ApiResponse> performOutstandingSettlement(
            @RequestBody List<SettlementRequestDto> requestDtoList) {

        LOGGER.info("\n*********** UPDATING PENDING SETTLEMENT TRANSACTION ************");
        LOGGER.info(" **** Settlement Request Payload {} ***", requestDtoList);

        ApiResponse response = null;
        List<ApiError> apiErrors = new ArrayList<>();

        LOGGER.info("**** Validating the Request Payload ***");
        apiErrors = validateEntries(requestDtoList);

        if(!apiErrors.isEmpty()) {
            LOGGER.error("Invalid Request {}", apiErrors);
            response = ApiResponse.builder()
                    .statusCode(HttpStatus.NO_CONTENT.value())
                    .apiErrors(new ApiErrors(apiErrors.size(), apiErrors))
                    .build();
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }


        List<PaymentDto> paymentDtoList = new ArrayList<>();

        try {

            for(SettlementRequestDto requestDto : requestDtoList) {
                //internal transaction id sent out
                String switch_trans_id = requestDto.getTransactionId(); //Get this from the switch response
                LOGGER.info("*** CallBack: Retrieve the selected Switch Transaction Id {}", switch_trans_id);

                // Retrieve the selected SwitchBillPayment
                LOGGER.info("Retrieve the selected PaymentInvoice {}", switch_trans_id, requestDto.getAmountPaid());
                Optional<PaymentInvoiceDto> paymentInvoiceDto =
                        paymentOperationService.findPaymentInvoiceBySwitchId(switch_trans_id);

                if(!paymentInvoiceDto.isPresent()) {
                    apiErrors.add(new ApiError(HttpStatus.NOT_FOUND.value() + "",
                            "Transaction Id does not exist"));

                    LOGGER.error("Invalid Request {}", apiErrors);
                    return new ResponseEntity<>(ApiResponse.builder()
                            .statusCode(HttpStatus.NOT_FOUND.value())
                            .apiErrors(new ApiErrors(apiErrors.size(), apiErrors))
                            .build(),
                            HttpStatus.BAD_REQUEST);
                }

                Optional<PaymentDto> paymentDto
                        = paymentOperationService.findPaymentByInvoiceId(paymentInvoiceDto.get().getId());

                if(paymentDto.isPresent()) paymentDtoList.add(paymentDto.get());
            }

            paymentDtoList.forEach( paymentDto -> {
                // Make a call to process the settlement details
                processSettlementDetails(Optional.ofNullable(paymentDto));
            });

        }catch (Exception ex) {
            ex.printStackTrace();
            apiErrors.add(new ApiError(HttpStatus.NOT_FOUND.value()+"", ex.getMessage()));

            LOGGER.error("Error: Invalid Request {}", apiErrors);
            return new ResponseEntity<>(ApiResponse.builder()
                    .statusCode(HttpStatus.NOT_FOUND.value())
                    .apiErrors(new ApiErrors(apiErrors.size(), apiErrors))
                    .build(),
                    HttpStatus.BAD_REQUEST);
        }


        //Process the success
        if(apiErrors.isEmpty()) {
            response = ApiResponse.builder()
                    .statusCode(0)
                    .requestedCommand(ApiBase.PEFORM_OUTSTANDING_SETTLEMENT)
                    .requestSuccessful(true)
                    .build();
        }

        LOGGER.info("Request Processed Successfully with status Ok {}", response);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }




    private List<ApiError> validateEntries(Object object) {
        // Declared the ApiError List Class
        List<ApiError> apiErrorList = new ArrayList<>();

        // Iterate through the supplied parameter
        for (Field field : object.getClass().getDeclaredFields()) {
            try {
                field.setAccessible(true);
                LOGGER.info("{}: {}", field.getName(), field.get(object));
                isContentEmpty(WordUtils.capitalize(splitCamelCase(field.getName())), field.get(object), apiErrorList);
                field.setAccessible(false);
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        }

        return apiErrorList;
    }

    private boolean isContentEmpty(String title, Object object, List<ApiError> apiErrors) {
        boolean isEmpty = !Optional.ofNullable(object).isPresent();
        if(isEmpty) apiErrors.add(new ApiError(EMPTY_MESSAGE_CODE, String.format(EMPTY_MESSAGE, title) ));
        return isEmpty;
    }

    private String splitCamelCase(String s) {
        return s.replaceAll(
                String.format("%s|%s|%s",
                        "(?<=[A-Z])(?=[A-Z][a-z])",
                        "(?<=[^A-Z])(?=[A-Z])",
                        "(?<=[A-Za-z])(?=[^A-Za-z])"),
                " "
        );
    }

    @Async
    protected void processSettlementDetails(Optional<PaymentDto> paymentDto) {

        if(!paymentDto.isPresent()) {
            LOGGER.error("*** Please do reconciliation for the above payment as it's not found! ***");
            return;
        }

        String paymentReference = getPaymentReference(paymentDto);

        if(paymentReference.isEmpty()){
            LOGGER.error("*** No matching Invoice for the Payment {} ***", paymentDto);
            return;
        }

        LOGGER.info("*** Registering the settlement details ***");
        splittingOperationService
                .performSplit(paymentDto.get().getAmountPaid(), paymentReference,
                        AppConstant.SettlementOptions.SPLIT_AND_SETTLE, null);
        LOGGER.info("*** Finished registering the settlement details ***");
    }

    private String getPaymentReference(Optional<PaymentDto> paymentDto){
        if(!paymentDto.isPresent()) {
            LOGGER.error("Please do reconciliation for the above payment as it's not found!");
            return "";
        }

        Optional<PaymentInvoiceDto> paymentInvoiceDto
                = paymentOperationService.findOnePaymentInvoiceById(paymentDto.get().getPaymentInvoiceId());

        return paymentInvoiceDto.isPresent()?paymentInvoiceDto.get().getBillTransactionRef() : "";
    }
}
