package com.cwg.egaming.service.custom;

import com.cwg.egaming.domain.dto.*;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.dto.*;
import com.cwg.egaming.service.dto.model.FormField;
import com.cwg.egaming.service.exception.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @author: Fatimah Alayaki
 * @email: medayola@gmail.com, fatimah.alayaki@cwg-plc.com
 * @createdDate: 7/10/2017
 */
public interface PaymentOperationService {



    /**************************************************************************************/
    /*********                    PaymentStatus       *******************/
    /**************************************************************************************/
    Optional<PaymentStatusDto> createPaymentStatus(Optional<PaymentStatusDto> paymentStatusDto,
                                                   CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<PaymentStatusDto> updatePaymentStatus(Optional<PaymentStatusDto> paymentStatusDto,
                                                   CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<PaymentStatusDto> retrieveOnePaymentStatus(String paymentStatusId);

    Optional<List<PaymentStatusDto>> retrieveAllPaymentStatus();

    Optional<PaymentStatusDto> deletePaymentStatus(Optional<PaymentStatusDto> paymentStatusDto)
            throws ModelNotFoundException;




    /**************************************************************************************/
    /*********                    Payment Method Operations       *******************/
    /**************************************************************************************/
    Optional<PaymentMethodDto> createPaymentMethod(Optional<PaymentMethodDto> paymentMethodDto,
                                                   CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<PaymentMethodDto> updatePaymentMethod(Optional<PaymentMethodDto> paymentMethodDto,
                                                   CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<PaymentMethodDto> retrieveOnePaymentMethod(String paymentMethodId);

    Optional<PaymentMethodDto> retrieveOnePaymentMethodByPaymentOption(String paymentOptionId);

    Optional<List<PaymentMethodDto>> retrieveAllPaymentMethod();

    Optional<PaymentMethodDto> deletePaymentMethod(Optional<PaymentMethodDto> paymentMethodDto)
            throws ModelNotFoundException;

//    Optional<PayDirectResponseDto> createPayment(AbstractPayloadDto abstractPayloadDto,
//                                                 CustomUserPaymentDto customUserPaymentDto,CurrentAppUserDto currentAppUserDto) throws ModelNotFoundException;


/**************************************************************************************/
    /*********                    PaymentOption      *******************/
    /**************************************************************************************/
    Optional<PaymentOptionDto> createPaymentOption(Optional<PaymentOptionDto> paymentOptionDto,
                                                   CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<PaymentOptionDto> updatePaymentOption(Optional<PaymentOptionDto> paymentOptionDto,
                                                   CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;

    Optional<PaymentOptionDto> retrieveOnePaymentOption(String paymentOptionId);

    Optional<List<PaymentOptionDto>> retrieveAllPaymentOption();

    Optional<PaymentOptionDto> deletePaymentOption(Optional<PaymentOptionDto> paymentOptionDto)
            throws ModelNotFoundException;

    Optional<CartDto> processCartDetails(Optional<List<PolicyDetails>> policyDetails,
                                         Optional<BigDecimal> totalAmountOptional, CurrentAppUserDto currentAppUserDto)
            throws InvalidCartContentException;

    Optional<List<CartLineItemDto>> getCartDetails(Optional<String> cartId);

    Optional<Map<String, List<FormField>>> processPaymentViaPaymentProcessor(CustomerProductDetailsDto customerProductDetailsDto,
                                                                             PaymentOptionDto selectedPaymentOptionDto,
                                                                             CurrentAppUserDto currentAppUserDto)
            throws InvalidPaymentProcessorException;

    Optional<ResponseStatusDto> processPaymentViaPaymentProcessor(CustomerProductDetailsDto customerProductDetailsDto,
                                                                             PaymentOptionDto selectedPaymentOptionDto,
                                                                             int authCode,
                                                                             CurrentAppUserDto currentAppUserDto)
            throws InvalidPaymentProcessorException;



    Optional<CustomPaymentDto> retrieveUserDetails(Optional<CustomPaymentDto> customPaymentDto)
    throws  ModelNotFoundException;

    Optional<List<PaymentOptionDto>> retrievePaymentOptionByPaymentMethod(String paymentMethodId)
        throws  ModelNotFoundException;

    Optional<List<PaymentOptionDto>> retrievePaymentOptionByPaymentMethod(String paymentMethodId, String documentTypeId)
        throws  ModelNotFoundException;



    Optional<PaymentInvoiceDto> findPaymentInvoiceBySwitchId(String switchId);

    Optional<PaymentDto> findPaymentByInvoiceId(String invoiceId);

    Optional<PaymentInvoiceDto> findOnePaymentInvoiceById(String invoiceId);

    /**
     *
     * @param paymentInvoiceDto
     * @param amount_paid
     * @param parameterMap
     * @param currentAppUserDto
     * @return
     */
    Optional<PaymentDto> processAndSaveSuccessfulSwitchResponse(Optional<PaymentInvoiceDto> paymentInvoiceDto,
                                                                String amount_paid,
                                                                Map<String, String> parameterMap,
                                                                CurrentAppUserDto currentAppUserDto) throws PaymentException;
    /**
     *
     * @param paymentInvoiceDto
     * @param updateRequestDto
     * @param currentAppUserDto
     * @return
     */
    Optional<PaymentDto> processAndSaveSuccessfulSwitchResponse(Optional<PaymentInvoiceDto> paymentInvoiceDto,
                                                                PaymentUpdateRequestDto updateRequestDto,
                                                                CurrentAppUserDto currentAppUserDto) throws PaymentException;



    Optional<PaymentDto> generatePolicy(Optional<PaymentInvoiceDto> paymentInvoiceDto,
                                        CurrentAppUserDto currentAppUserDto) throws ModelAlreadyExistException;

    Optional<ResponseStatusDto> getTransactionStatus(final String strategyType, Map<String, String> parameterMap);

    boolean checkPaymentExistenceByInvoiceId(String paymentOptionId);

    boolean checkPaymentExistenceByInvoiceId(String applicationFormId, String paymentStatus);

    Optional<PaymentInvoiceDto> getPaymentInvoiceByUserId(String userId);

    BigDecimal calculatePremium(List<FormGroup> formGroupList, String policyTypeId);



//
//
//    /**************************************************************************************/
//    /*********                    PaymentItem      *******************/
//    /**************************************************************************************/
//    Optional<PaymentItemDto> createPaymentItem(Optional<PaymentItemDto> paymentItemDto,
//                                                   CurrentAppUserDto currentAppUserDto)
//            throws ModelAlreadyExistException;
//
//    Optional<PaymentItemDto> updatePaymentItem(Optional<PaymentItemDto> paymentItemDto,
//                                                   CurrentAppUserDto currentAppUserDto)
//            throws ModelAlreadyExistException;
//
//    Optional<PaymentItemDto> retrieveOnePaymentItem(String paymentItemId);
//
//    Optional<List<PaymentItemDto>> retrieveAllPaymentItem();
//
//    Optional<PaymentItemDto> deletePaymentItem(Optional<PaymentItemDto> paymentItemDto)
//            throws ModelNotFoundException;

}


















