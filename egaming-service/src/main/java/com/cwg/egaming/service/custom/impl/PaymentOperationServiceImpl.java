package com.cwg.egaming.service.custom.impl;

import ch.maxant.rules.*;
import com.cwg.egaming.domain.*;
import com.cwg.egaming.domain.dto.*;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.domain.util.EncDec;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.custom.FeeCalculatorOperationService;
import com.cwg.egaming.service.custom.PaymentOperationService;
import com.cwg.egaming.service.custom.UtilOperationService;
import com.cwg.egaming.service.custom.WorkflowOperationService;
import com.cwg.egaming.service.custom.impl.payment.PaydirectPaymentProcessorStrategy;
import com.cwg.egaming.service.custom.payment.PaymentProcessorPayLoadBuilder;
import com.cwg.egaming.service.custom.payment.factory.FeeCalculationServiceFactory;
import com.cwg.egaming.service.custom.payment.factory.PaymentProcessorServiceFactory;
import com.cwg.egaming.service.dto.*;
import com.cwg.egaming.service.dto.model.AbstractPayloadDto;
import com.cwg.egaming.service.dto.model.FormField;
import com.cwg.egaming.service.dto.request.FeeCalculatorRequest;
import com.cwg.egaming.service.exception.*;
import com.cwg.egaming.service.gen.*;
import com.google.gson.Gson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.inject.Inject;
import java.math.BigDecimal;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.*;

/**
 * @author: Fatimah Alayaki
 * @email: medayola@gmail.com, fatimah.alayaki@cwg-plc.com
 * @createdDate: 7/10/2017
 */

@Service
public class PaymentOperationServiceImpl implements PaymentOperationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PaymentOperationServiceImpl.class);

    //inject all neccessary classes
    @Autowired PaymentStatusService paymentStatusService;
    @Autowired PaymentInvoiceService paymentInvoiceService;
    @Autowired PaymentMethodService paymentMethodService;
    @Autowired PaymentOptionService paymentOptionService;
    @Autowired PaymentService paymentService;
    @Autowired UtilOperationService utilOperationService;
    @Autowired ApplicationFormService applicationFormService;
    @Autowired WorkflowOperationService workflowOperationService;

    @Inject PaydirectPaymentProcessorStrategy paydirectPaymentProcessorStrategy;
    @Autowired PaymentProcessorPayLoadBuilder paymentProcessorPayLoadBuilder;
    @Autowired private PaymentProcessorServiceFactory paymentProcessorServiceFactory;
    //-----------------------------------------------------------------------//
    @Autowired CartService cartService;
    @Autowired CartLineItemService cartLineItemService;

    @Autowired Gson gson;
    @Autowired FeeCalculatorOperationService feeCalculatorOperationService;
    //-----------------------------------------------------------------------//
    @Autowired PolicyTypeService policyTypeService;
    @Autowired FormDataService formDataService;
    @Autowired FormElementDefinitionService formElementDefinitionService;
    //--------------------------------------------------------------------//
    @Autowired FeeCalculationServiceFactory feeCalculationServiceFactory;
  //-----------------------------------------------------------------------//

    private List<FormField> formFields;

    @Override
    public Optional<PaymentStatusDto> createPaymentStatus(Optional<PaymentStatusDto> paymentStatusDto,
                                                          CurrentAppUserDto currentAppUserDto) throws ModelAlreadyExistException {
        if(!paymentStatusDto.isPresent())
            throw new ModelAlreadyExistException("Invalid Status Entry", "Invalid Status was selected!");

        LOGGER.info("trying to fetch the paymentStatus:{}"+ paymentStatusDto.get().getId());
        LOGGER.info("trying to fetch the PaymentStatus :{}"+ paymentStatusDto.get().getType());
        PaymentStatus paymentStatus = PaymentStatus.builder()
                .type(paymentStatusDto.get().getType())
                .build();
        LOGGER.info("***** About Saving Payment Status ******");
        PaymentStatus b = null;
        try {
            b = paymentStatusService.saveNew(paymentStatus, currentAppUserDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
        LOGGER.info("*** Finished Saving Payment Status  Details ***");

        return (b != null)?Optional.of(paymentStatusService.entity2DTO(b)):Optional.empty();
    }

    @Override
    public Optional<PaymentStatusDto> updatePaymentStatus(Optional<PaymentStatusDto> paymentStatusDto, CurrentAppUserDto currentAppUserDto) throws ModelAlreadyExistException {
        if(!paymentStatusDto.isPresent()) throw new ModelAlreadyExistException("", "Invalid Payment Status was selected!");

        PaymentStatus updatedPaymentS = paymentStatusService.dto2Entity(paymentStatusDto.get());
        updatedPaymentS.setType(paymentStatusDto.get().getType());

        LOGGER.info("***** About Updating Payment Status Details ******");
        PaymentStatus paymentStatus = null;
        try {
            paymentStatus = paymentStatusService.saveUpdate(updatedPaymentS, currentAppUserDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
        LOGGER.info("*** Finished Updating Payment Status  ***");

        return (paymentStatus != null)?Optional.of(paymentStatusService.entity2DTO(paymentStatus)):Optional.empty();
    }

    @Override
    public Optional<PaymentStatusDto> retrieveOnePaymentStatus(String paymentStatusId) {
        if (paymentStatusId == null) return Optional.empty();

        LOGGER.info("*** Retrieving PaymentStatus ***");
        PaymentStatus foundPaymentS = paymentStatusService.findByID(paymentStatusId);
        LOGGER.info("*** Finished Beneficiary ***");

        return (foundPaymentS == null) ? Optional.empty() :
                Optional.of(paymentStatusService.entity2DTO(foundPaymentS));
    }

    @Override
    public Optional<List<PaymentStatusDto>> retrieveAllPaymentStatus() {
        LOGGER.info("*** Retrieving Payment Status (ies) ***");
        List<PaymentStatus> paymentStatusList = paymentStatusService.findAll();
        LOGGER.info("*** Finished Retrieving Payment Status (ies) {} ***", paymentStatusList.size());

        if(paymentStatusList.isEmpty()) return Optional.empty();

        return Optional.of((List<PaymentStatusDto>)paymentStatusService.entities2DTOs(paymentStatusList));
    }

    @Override
    public Optional<PaymentStatusDto> deletePaymentStatus(Optional<PaymentStatusDto> paymentStatusDto) throws ModelNotFoundException {
        if (!paymentStatusDto.isPresent()) throw new ModelNotFoundException("", "Invalid PaymentStatus!");

        PaymentStatus paymentStatus = paymentStatusService.dto2Entity(paymentStatusDto.get());

        LOGGER.info("**** About Deleting Chosen PaymentStatus ****");
        PaymentStatus deletePaymentS = paymentStatusService.delete(paymentStatus);
        LOGGER.info("**** Completed Deleting the Chosen PaymentStatus ****");

        return (deletePaymentS == null) ? Optional.of(paymentStatusService.entity2DTO(paymentStatus)) :
                Optional.empty();
    }

//    @Override
//    public Optional<List<PaymentStatusDto>> searchPaymentStatus(String searchValue) {
//       // List<PaymentStatus> paymentStatusList = paymentStatusService.getRepository().searchForEntityList(searchValue);
//        List<PaymentStatus> paymentStatusList= paymentStatusService.getRepository().findByNameContaining(searchValue);
//
//        return (paymentStatusList.isEmpty())?Optional.empty():
//                Optional.of((List<PaymentStatusDto>) paymentStatusService.entities2DTOs(paymentStatusList));
//    }


    @Override
    public Optional<PaymentMethodDto> createPaymentMethod(Optional<PaymentMethodDto> paymentMethodDto, CurrentAppUserDto currentAppUserDto) throws ModelAlreadyExistException {
        if(!paymentMethodDto.isPresent() )
            throw new ModelAlreadyExistException("", "Invalid Method was selected!");

        LOGGER.info("trying to fetch the payment Method:{}"+ paymentMethodDto.get().getId());
        LOGGER.info("trying to fetch the Payment Method :{}"+ paymentMethodDto.get().getName());
        PaymentMethod paymentMethod = PaymentMethod.builder()

                .name(paymentMethodDto.get().getName())
                .description(paymentMethodDto.get().getDescription())
                .callBackUrl(paymentMethodDto.get().getCallBackUrl())
                .clientId(paymentMethodDto.get().getClientId())
                .clientSecret(paymentMethodDto.get().getClientSecret())
                .paymentProcessorUrl(paymentMethodDto.get().getPaymentProcessorUrl())
                .processingFeeFlatRateAmount(paymentMethodDto.get().getProcessingFeeFlatRateAmount())
                .switchLogo(paymentMethodDto.get().getSwitchLogo())
                .additionalProcessingFeeFlag(paymentMethodDto.get().getAdditionalProcessingFeeFlag())
                .processingFeePercentage(paymentMethodDto.get().getProcessingFeePercentage())
                .build();
        LOGGER.info("***** About Saving Payment Method ******");
        PaymentMethod PM = null;
        try {
            PM = paymentMethodService.saveNew(paymentMethod, currentAppUserDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
        LOGGER.info("*** Finished Saving Payment Method  Details ***");

        return (PM != null)?Optional.of(paymentMethodService.entity2DTO(PM)):Optional.empty();
    }


    @Override
    public Optional<PaymentMethodDto> updatePaymentMethod(Optional<PaymentMethodDto> paymentMethodDto, CurrentAppUserDto currentAppUserDto) throws ModelAlreadyExistException {
        if(!paymentMethodDto.isPresent()) throw new ModelAlreadyExistException("", "Invalid Payment Method was selected!");

        PaymentMethod updatedPaymentM = paymentMethodService.dto2Entity(paymentMethodDto.get());
        updatedPaymentM.setCallBackUrl(paymentMethodDto.get().getCallBackUrl());
        updatedPaymentM.setId(paymentMethodDto.get().getId());
        updatedPaymentM.setName(paymentMethodDto.get().getName());
        updatedPaymentM.setDescription(paymentMethodDto.get().getDescription());
        updatedPaymentM.setClientId(paymentMethodDto.get().getClientId());
        updatedPaymentM.setClientSecret(paymentMethodDto.get().getClientSecret());
        updatedPaymentM.setPaymentProcessorUrl(paymentMethodDto.get().getPaymentProcessorUrl());
        updatedPaymentM.setProcessingFeePercentage(paymentMethodDto.get().getProcessingFeePercentage());
        LOGGER.info("***** About Updating Payment Method Details ******");
        PaymentMethod paymentMethod = null;
        try {
            paymentMethod = paymentMethodService.saveUpdate(updatedPaymentM, currentAppUserDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
        LOGGER.info("*** Finished Updating Payment Method  ***");

        return (paymentMethod != null)?Optional.of(paymentMethodService.entity2DTO(paymentMethod)):Optional.empty();
    }

    @Override
    public Optional<PaymentMethodDto> retrieveOnePaymentMethod(String paymentMethodId) {
        if (paymentMethodId == null) return Optional.empty();

        LOGGER.info("*** Retrieving PaymentMethod ***");
        PaymentMethod foundPaymentM = paymentMethodService.findByID(paymentMethodId);
        LOGGER.info("*** Finished Payment Method ***");

        return (foundPaymentM == null) ? Optional.empty() :
                Optional.of(paymentMethodService.entity2DTO(foundPaymentM));
    }

    @Override
    public Optional<PaymentMethodDto> retrieveOnePaymentMethodByPaymentOption(String paymentOptionId) {
        if (paymentOptionId == null) return Optional.empty();

        LOGGER.info("*** Retrieving Payment Method by Payment Option ***");
        PaymentOption paymentOption = paymentOptionService.findByID(paymentOptionId);
        if(paymentOption == null) return Optional.empty();
        PaymentMethod foundPaymentM = paymentOption.getPaymentMethod();
        LOGGER.info("*** Finished Payment Method by Payment Option ***");

        return (foundPaymentM == null) ? Optional.empty() :
                Optional.of(paymentMethodService.entity2DTO(foundPaymentM));
    }

    @Override
    public Optional<List<PaymentMethodDto>> retrieveAllPaymentMethod() {
        LOGGER.info("*** Retrieving Payment Method (s) ***");
        List<PaymentMethod> paymentMethodList = paymentMethodService.findAll();
        LOGGER.info("*** Finished Retrieving Payment Method (ies) {} ***", paymentMethodList.size());

        if(paymentMethodList.isEmpty()) return Optional.empty();

        return Optional.of((List<PaymentMethodDto>)paymentMethodService.entities2DTOs(paymentMethodList));
    }

    @Override
    public Optional<PaymentMethodDto> deletePaymentMethod(Optional<PaymentMethodDto> paymentMethodDto) throws ModelNotFoundException {
        if (!paymentMethodDto.isPresent()) throw new ModelNotFoundException("", "Invalid Payment Method!");

        PaymentMethod paymentMethod = paymentMethodService.dto2Entity(paymentMethodDto.get());

        LOGGER.info("**** About Deleting Chosen PaymentMethod ****");
        PaymentMethod deletePaymentM = paymentMethodService.delete(paymentMethod);
        LOGGER.info("**** Completed Deleting the Chosen PaymentMethod ****");

        return (deletePaymentM == null) ? Optional.of(paymentMethodService.entity2DTO(paymentMethod)) :
                Optional.empty();
    }



    @Override
    public Optional<PaymentOptionDto> createPaymentOption(Optional<PaymentOptionDto> paymentOptionDto, CurrentAppUserDto currentAppUserDto) throws ModelAlreadyExistException {
        if(!paymentOptionDto.isPresent() )
            throw new ModelAlreadyExistException("", "Invalid Option was selected!");

        LOGGER.info("*** Selected Payment Option: {}, {}"+ paymentOptionDto.get().getId(),
                paymentOptionDto.get().getName());

        PaymentOption paymentOption = PaymentOption.builder()
                .name(paymentOptionDto.get().getName())
                .description(paymentOptionDto.get().getDescription())
                .category(paymentOptionDto.get().getCategory())
                .logo(paymentOptionDto.get().getLogo())
                .faIcon(paymentOptionDto.get().getFaIcon())
                .paymentMethod(paymentMethodService.findByID(paymentOptionDto.get().getPaymentMethodId()))
                .documentTypeId(paymentOptionDto.get().getPolicyTypeId())
                .build();
        LOGGER.info("***** About Saving Payment Option ******");
        PaymentOption PO = null;
        try {
            PO = paymentOptionService.saveNew(paymentOption, currentAppUserDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
        LOGGER.info("*** Finished Saving Payment Method  Details ***");

        return (PO != null)?Optional.of(paymentOptionService.entity2DTO(PO)):Optional.empty();
    }


    @Override
    public Optional<PaymentOptionDto> updatePaymentOption(Optional<PaymentOptionDto> paymentOptionDto, CurrentAppUserDto currentAppUserDto) throws ModelAlreadyExistException {
        if(!paymentOptionDto.isPresent()) throw new ModelAlreadyExistException("", "Invalid Payment Option was selected!");

        PaymentOption updatedPayment = paymentOptionService.dto2Entity(paymentOptionDto.get());

        updatedPayment.setName(paymentOptionDto.get().getName());
        updatedPayment.setDescription(paymentOptionDto.get().getDescription());
        updatedPayment.setCategory(paymentOptionDto.get().getCategory());
        updatedPayment.setFaIcon(paymentOptionDto.get().getFaIcon());
        updatedPayment.setLogo(paymentOptionDto.get().getLogo());
        updatedPayment.setDocumentTypeId(paymentOptionDto.get().getPolicyTypeId());
        updatedPayment.setPaymentMethod(paymentMethodService.findByID(paymentOptionDto.get().getPaymentMethodId()));

        LOGGER.info("***** About Updating Payment Option Details ******");
        PaymentOption paymentOption = null;
        try {
            paymentOption = paymentOptionService.saveUpdate(updatedPayment, currentAppUserDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
        LOGGER.info("*** Finished Updating Payment Method  ***");

        return (paymentOption != null)?Optional.of(paymentOptionService.entity2DTO(paymentOption)):Optional.empty();
    }

    @Override
    public Optional<PaymentOptionDto> retrieveOnePaymentOption(String paymentOptionId) {
        if (paymentOptionId == null) return Optional.empty();

        LOGGER.info("*** Retrieving PaymentOption***");
        PaymentOption foundPaymentO = paymentOptionService.findByID(paymentOptionId);
        LOGGER.info("*** Finished Payment Option ***");

        return (foundPaymentO == null) ? Optional.empty() :
                Optional.of(paymentOptionService.entity2DTO(foundPaymentO));
    }

    @Override
    public Optional<PaymentOptionDto> retrieveOnePaymentOptionByNameAndCategory(String paymentOptionName, String category) {
        if (!Optional.ofNullable(paymentOptionName).isPresent()) return Optional.empty();

        LOGGER.info("*** Retrieving PaymentOption by Name {}***", paymentOptionName);
        Optional<List<PaymentOption>> foundPaymentOption = paymentOptionService.getRepository()
                .findByNameAndAndCategory(paymentOptionName, category);
        LOGGER.info("*** Finished Payment Option retrieval by name ***");

        return (foundPaymentOption.isPresent() && !foundPaymentOption.get().isEmpty()) ?
                Optional.of(paymentOptionService.entity2DTO(foundPaymentOption.get().get(0))) : Optional.empty();
    }

    @Override
    public Optional<List<PaymentOptionDto>> retrieveAllPaymentOption() {
        LOGGER.info("*** Retrieving Payment Option (s) ***");
        List<PaymentOption> paymentOptionList = paymentOptionService.findAll();
        LOGGER.info("*** Finished Retrieving Payment Option (s) {} ***", paymentOptionList.size());

        if(paymentOptionList.isEmpty()) return Optional.empty();

        return Optional.of((List<PaymentOptionDto>)paymentOptionService.entities2DTOs(paymentOptionList));
    }

    @Override
    public Optional<List<PaymentOptionDto>> searchForPolicyType(String searchValue) {
        List<PaymentOption> paymentOptionList= paymentOptionService.getRepository().searchForEntityList(searchValue);

        return (paymentOptionList.isEmpty()) ? Optional.empty() :
                Optional.of((List<PaymentOptionDto>) paymentOptionService.entities2DTOs(paymentOptionList));

    }

    @Override
    public Optional<PaymentOptionDto> deletePaymentOption(Optional<PaymentOptionDto> paymentOptionDto) throws ModelNotFoundException {
        if (!paymentOptionDto.isPresent()) throw new ModelNotFoundException("", "Invalid Payment Option!");

        PaymentOption paymentOption = paymentOptionService.dto2Entity(paymentOptionDto.get());

        LOGGER.info("**** About Deleting Chosen PaymentOption****");
        PaymentOption deletePaymentO = paymentOptionService.delete(paymentOption);
        LOGGER.info("**** Completed Deleting the Chosen PaymentOption ****");

        return (deletePaymentO == null) ? Optional.of(paymentOptionService.entity2DTO(paymentOption)) :
                Optional.empty();
    }

    @Override
    public Optional<List<PaymentOptionDto>> retrievePaymentOptionByPaymentMethod (String paymentMethodId) throws ModelNotFoundException {
        if (paymentMethodId == null) return Optional.empty();

        LOGGER.info("*** Retrieving  all Payment Option***");
        Optional<List<PaymentOption>> foundPaymentO = paymentOptionService.getRepository().findByPaymentMethod_Id(paymentMethodId);
        LOGGER.info("*** Finished Payment Option ***");

        return Optional.of((List<PaymentOptionDto>)paymentOptionService.entities2DTOs(foundPaymentO.get()));


    }

    @Override
    public Optional<List<PaymentOptionDto>> retrievePaymentOptionByPaymentMethod(
            String paymentMethodId, String documentTypeId) throws ModelNotFoundException {

        if (paymentMethodId == null || documentTypeId == null) return Optional.empty();

        LOGGER.info("*** Retrieving  all Payment Options  ***");
        Optional<List<PaymentOption>> foundPaymentO
                = paymentOptionService.getRepository().findByPaymentMethod_IdAndDocumentTypeId(
                        paymentMethodId, documentTypeId);
        LOGGER.info("*** Finished Payment Options Retrieval ***");

        return Optional.of((List<PaymentOptionDto>)paymentOptionService.entities2DTOs(foundPaymentO.get()));
    }

    @Override
    public Optional<List<CustomPaymentOptionDto>> retrievePaymentOptionByAllPaymentMethod(String itemCode)
            throws ModelNotFoundException {
        LOGGER.info("*** Fetching using itemcode {} ***", itemCode);

        if (itemCode == null) return Optional.empty();

        LOGGER.info("*** Retrieving  all Payment Methods  ***");
        Optional<List<PaymentMethodDto>> paymentMethodDto = retrieveAllPaymentMethod();
        LOGGER.info("*** Retrieved Payment Methods {} ***", paymentMethodDto);

        if(!paymentMethodDto.isPresent() || paymentMethodDto.get().isEmpty())
            throw new ModelNotFoundException("No Payment Gateway was found","No Payment Gateway was found");

        List<CustomPaymentOptionDto> customPaymentOptionDtoList = new ArrayList<>();
        LOGGER.info("*** Retrieving  all Payment Options  ***");
        paymentMethodDto.get().forEach(paymentMethodDto1 -> {
            Optional<List<PaymentOption>> foundPaymentOption
                    = paymentOptionService.getRepository().findByPaymentMethod_IdAndDocumentTypeId(
                    paymentMethodDto1.getId(), itemCode);

            customPaymentOptionDtoList.add(CustomPaymentOptionDto.builder()
                    .paymentMethodDto(paymentMethodDto1)
                    .paymentOptionDtos((List<PaymentOptionDto>) paymentOptionService.entities2DTOs(foundPaymentOption.get()))
                    .build());
        });
        LOGGER.info("*** Finished Payment Options Retrieval ***");


        return Optional.of(customPaymentOptionDtoList);
    }

    @Override
    public Optional<CustomPaymentDto> retrieveUserDetails(Optional<CustomPaymentDto> customPaymentDto) throws ModelNotFoundException {

        LOGGER.info("trying to fetch the user details:{}"+ customPaymentDto.get().getFirstName());
        LOGGER.info("trying to fetch the user details :{}"+ customPaymentDto.get().getAmount());
        CustomPaymentDto customPaymentDto1 = CustomPaymentDto.builder()
                .firstName(customPaymentDto.get().getFirstName())
                .lastName(customPaymentDto.get().getLastName())
                .policyName(customPaymentDto.get().getPolicyName())
                .amount(customPaymentDto.get().getAmount())
                .build();
        LOGGER.info("***** About Saving User Details******");
        CustomPaymentDto b = null;

        LOGGER.info("*** Finished Saving User  Details ***");

        return (b != null)?Optional.of(customPaymentDto1):Optional.empty();
    }

    @Override
    public Optional<CartDto> processCartDetails(Optional<List<PolicyDetails>> policyDetails,
                                                Optional<BigDecimal> totalAmountOptional,
                             CurrentAppUserDto currentAppUserDto) throws InvalidCartContentException {
        if(!policyDetails.isPresent() || policyDetails.get().isEmpty() || !totalAmountOptional.isPresent())
            throw new InvalidCartContentException("Cart Content is empty or Invalid!");
        else if(currentAppUserDto == null)
            throw new InvalidCartContentException("Cart Content has No User Attached!");

        // Build the cart object
        Cart cart = Cart.builder()
                .cartCode(utilOperationService.generateReferenceNumber(2))
                .totalAmount(totalAmountOptional.get())
                .totalItemInCart((short)policyDetails.get().size())
                .userId(currentAppUserDto.getCurrentUserId())
                .build();
        // Save Cart information
        Optional<Cart> createdCart = saveCart(cart, currentAppUserDto);
        if(!createdCart.isPresent()) return Optional.empty();
        // Build and Save Cart Line Items
        createdCart = buildAndSaveCartLineItem(createdCart, policyDetails, currentAppUserDto);

        return (createdCart.isPresent())?Optional.of(cartService.entity2DTO(createdCart.get())):Optional.empty();
    }

    @Override
    public Optional<List<CartLineItemDto>> getCartDetails(Optional<String> cartId) {
        if(!cartId.isPresent() || cartId.get().isEmpty() ) return Optional.empty();

        Optional<List<CartLineItem>> cartLineItem = cartLineItemService.getRepository().findByCart_Id(cartId.get());
        LOGGER.info("PaymentOperations {}", cartLineItem.get());
        return (cartLineItem.isPresent() || !cartLineItem.get().isEmpty())?
                Optional.of((List<CartLineItemDto>)cartLineItemService.entities2DTOs(cartLineItem.get()))
                :Optional.empty();
    }

    /*************************************************************************************
     * Payment Processor
     * @author Josiah Adetayo
     * @param customerProductDetailsDto
     * @param selectedPaymentOptionDto
     * @param currentAppUserDto
     * @return
     * @throws InvalidPaymentProcessorException
     */
    @Override
    public Optional<Map<String, List<FormField>>> processPaymentViaPaymentProcessor(CustomerProductDetailsDto customerProductDetailsDto,
                                                                         PaymentOptionDto selectedPaymentOptionDto,
                                                                         CurrentAppUserDto currentAppUserDto)
            throws InvalidPaymentProcessorException, DuplicateApplicationReferenceException {


        LOGGER.info("*** Current AppUser {} ***", currentAppUserDto);

        if(!Optional.ofNullable(customerProductDetailsDto).isPresent()||
                !Optional.ofNullable(selectedPaymentOptionDto).isPresent() ) return Optional.empty();

        LOGGER.info("Name {} ", customerProductDetailsDto.getCustomerDetails().getCustomerName());
        LOGGER.info("Email {}", customerProductDetailsDto.getCustomerDetails().getCustomerEmail());
        LOGGER.info("Payment Name {} ", selectedPaymentOptionDto.getName());

        // Generate the transaction ID
        String trans_id = utilOperationService.generateReferenceNumber(1);
        PaymentOption paymentOption = paymentOptionService.dto2Entity(selectedPaymentOptionDto);
        if(!Optional.ofNullable(paymentOption).isPresent()) return Optional.empty();

        LOGGER.info("*************ONLINE INVOICING PROCESSING STARTED ***************");

        try {
            PaymentMethod paymentMethod = paymentOption.getPaymentMethod();
            String transName = paymentMethod.getSwitchTransactionResponseFieldName();

            BigDecimal amount = customerProductDetailsDto.getProductDetails().getProductPrice();
            LOGGER.info("total amount is {} ", amount);

            String paymentProcName = paymentMethod.getName();
            LOGGER.info("Payment Method Name {}", paymentProcName);

            // Build the AbstractPayLoad
            AbstractPayloadDto abstractPayloadDto = AbstractPayloadDto.builder()
                    .transactionId(trans_id)
                    .productId(customerProductDetailsDto.getProductDetails().getProductCode()) //6204
                    .paymentProcessorType(paymentMethod.getName())
                    .payerEmail(customerProductDetailsDto.getCustomerDetails().getCustomerEmail()) // Will get this from the consumer details
                    .payerName(customerProductDetailsDto.getCustomerDetails().getCustomerName()) // Will get this from the consumer details
                    .payerPhone(customerProductDetailsDto.getCustomerDetails().getCustomerPhone()) // Will get this from the consumer details
                    .paymentType(paymentOption.getName()) // Would get this from the Bill Name
                    .clientId(paymentMethod.getClientId())
                    .clientSecret(paymentMethod.getClientSecret())
                    .macKey(paymentMethod.getMacKey())
                    .extras(paymentMethod.getExtraRequirement())
                    .amount(amount)
                    .currencyCode("566")
                    .callbackURL(paymentMethod.getCallBackUrl()
                            + "?tn=" + EncDec.INSTANCE.encryptAndEncode(trans_id + ":" + amount))
                    .build();

            LOGGER.info("payload generated {} ", abstractPayloadDto);
            // Build the complete payload here
            formFields = paymentProcessorPayLoadBuilder
                    .buildFormFieldPayLoad(abstractPayloadDto, paymentMethod.getName().toLowerCase());

            // Build a mapping of the processor url and formfields
            Map<String, List<FormField>> urlAndFieldsMap = new HashMap<>();
            urlAndFieldsMap.put(paymentMethod.getPaymentProcessorUrl(), formFields);


            //Create and store the Switch Selected, as well as, some necessary details
            PaymentInvoice paymentInvoice = buildInvoice(trans_id, paymentOption, paymentMethod,
                    customerProductDetailsDto, currentAppUserDto);

            // Save the SwitchBillPayment - I'm coming back
            return (paymentInvoice != null) ? Optional.of(urlAndFieldsMap) : Optional.empty();


        }catch (Exception ex){
            LOGGER.debug("Failed Transaction {}", ex.getMessage());

            String message = (ex != null)?
                    (ex instanceof DuplicateApplicationReferenceException) ? ex.getMessage()
                            : "We could not process this transaction for some reasons."
                    : "It seems the payment processing service is offline";

            throw new DuplicateApplicationReferenceException(message);
        }
//        return Optional.empty();
    }

    @Override
    public Optional<ResponseStatusDto> processPaymentViaPaymentProcessor(CustomerProductDetailsDto customerProductDetailsDto,
                                                                         PaymentOptionDto selectedPaymentOptionDto,
                                                                         int authCode, CurrentAppUserDto currentAppUserDto)
            throws InvalidPaymentProcessorException, DuplicateApplicationReferenceException {


        LOGGER.info(" am here {} ", currentAppUserDto);

        if(customerProductDetailsDto == null || selectedPaymentOptionDto == null ) return Optional.empty();
        LOGGER.info("Name {} ", customerProductDetailsDto.getCustomerDetails().getCustomerName());
        LOGGER.info("Email {}", customerProductDetailsDto.getCustomerDetails().getCustomerEmail());
        LOGGER.info("Payment Name {} ", selectedPaymentOptionDto.getName());

        // Generate the transaction ID
        String trans_id = utilOperationService.generateReferenceNumber(1);
        PaymentOption paymentOption = paymentOptionService.dto2Entity(selectedPaymentOptionDto);
        if(paymentOption == null) return Optional.empty();

        LOGGER.info("\n************* PREPARING EXTERNAL CALL TO PAYDIRECT ***************\n");

        try {
            PaymentMethod paymentMethod = paymentOption.getPaymentMethod();
            String transName = paymentMethod.getSwitchTransactionResponseFieldName();

            BigDecimal amount = customerProductDetailsDto.getProductDetails().getProductPrice();
            LOGGER.info("Total Amount is {} ", amount);

            String paymentProcName = paymentMethod.getName();
            LOGGER.info("Payment Method Name {}", paymentProcName);

            String email = customerProductDetailsDto.getCustomerDetails().getCustomerEmail();
            String address = customerProductDetailsDto.getCustomerDetails().getCustomerAddress();

            LOGGER.info("Email 1: {}", email.length());

            email = (email != null && !email.isEmpty())? email : "NA";
            address = (address != null && !address.isEmpty())? address : "Not Supplied";

            LOGGER.info("Email 2: {}", email);
            LOGGER.info("Address After {}", address);

            // Build the AbstractPayLoad
            AbstractPayloadDto abstractPayloadDto = AbstractPayloadDto.builder()
                    .transactionId(trans_id)
                    .payerEmail(email) // Will get this from the consumer details
                    .payerName(customerProductDetailsDto.getCustomerDetails().getCustomerName()) // Will get this from the consumer details
                    .payerPhone(customerProductDetailsDto.getCustomerDetails().getCustomerPhone()) // Will get this from the consumer details
                   // .paymentType(paymentOption.getName()) // Would get this from the Bill Name
                    .clientId(paymentMethod.getClientId())
                    .payerDescription(customerProductDetailsDto.getProductDetails().getProductDescription())
                    .channelName(paymentOption.getCategory())
                    .payerAddress(address)
                    .itemCode(paymentOption.getName())
                    .clientSecret(paymentMethod.getClientSecret())
                    .amount(amount)
                    .callbackURL(paymentMethod.getPaymentProcessorUrl())
                    .build();

            // Prevent duplicate invoicing
           PaymentInvoice paymentInvoice1 = buildInvoice(trans_id, paymentOption, paymentMethod,
                    customerProductDetailsDto, currentAppUserDto);

            LOGGER.info("\n***payload generated {} \n", abstractPayloadDto);
            // Build the complete payload here

            if(paymentInvoice1 != null){
                // Set the Transaction ID to the most saved one
                abstractPayloadDto.setTransactionId(paymentInvoice1.getSwitchTransactionId());

                ResponseStatusDto responseStatusDto = paydirectPaymentProcessorStrategy
                        .getTransactionStatus(abstractPayloadDto);

                LOGGER.info("\n*** Response status dto {} ***\n\n", responseStatusDto.getPayDirectResponseDto());

                if(responseStatusDto != null &&
                        Boolean.parseBoolean(responseStatusDto.getPayDirectResponseDto().getRequestSuccessful())){

                    paymentInvoice1.setSwitchResponse(gson.toJson(responseStatusDto.getPayDirectResponseDto()));

                    return (paymentInvoiceService.saveUpdate(paymentInvoice1, currentAppUserDto) != null) ?
                            Optional.of(responseStatusDto) : Optional.empty();
                }

            }else throw new DuplicateApplicationReferenceException("No Transaction to be processed");

        }catch (Exception ex){
            LOGGER.info("Failed Transaction {}", ex.getMessage());
            String message = (ex.getMessage() != null)?
                    ((ex instanceof DuplicateApplicationReferenceException) ? ex.getMessage()
                            : "We could not process this transaction for some reasons.")
                    : "It seems the payment processing service is offline";

            throw new DuplicateApplicationReferenceException(message);
        }
        return Optional.empty();
    }

    private PaymentInvoice buildInvoice(String trans_id, PaymentOption paymentOption, PaymentMethod paymentMethod,
                                        CustomerProductDetailsDto customerProductDetailsDto,
                                        CurrentAppUserDto currentAppUserDto) throws DuplicateApplicationReferenceException {

        //Check for empty entries
        if(trans_id == null || customerProductDetailsDto == null )
            throw new DuplicateApplicationReferenceException("No Transaction to Process");


        // Prevent duplicate invoicing
        // Retrieve any previous transaction
        Optional<PaymentInvoice> foundPaymentInvoice = paymentInvoiceService.getRepository()
                .findByBillTransactionRefOrderByCreatedDate(
                        customerProductDetailsDto.getProductDetails().getProductId());

        LOGGER.info("Is this a New Transaction? {}", foundPaymentInvoice.isPresent()?"No, It Isn't":"Yes, It's");

        // Check for the existence and paid status of this transaction
        if(foundPaymentInvoice.isPresent()
                && foundPaymentInvoice.get().getPaymentStatus().getId().equals(AppConstant.PaymentStatus.PAID))
            throw new DuplicateApplicationReferenceException("This transaction has a paid status");

        // Check for the existence and processed status of this transaction
        if(foundPaymentInvoice.isPresent() && foundPaymentInvoice.get().getSwitchResponse() != null
                    && foundPaymentInvoice.get().getSwitchResponse()
                .matches("(?s).*\\b(true|successfully|responseCode:00|Success).*"))
                throw new DuplicateApplicationReferenceException("This transaction has already been processed");

        // Build a new Invoice Object
        PaymentInvoice paymentInvoice = PaymentInvoice.builder()
                .billTransactionRef(customerProductDetailsDto.getProductDetails().getProductId()) // This will be gotten from the Bill Reference passed
                .paymentOption(paymentOption)
                .requestSwitch(paymentMethod.getName())
                .switchTransactionId(trans_id)
                .paymentStatus(paymentStatusService.findByID(AppConstant.PaymentStatus.NOT_PAID))
                .build();

        try {
            // Give back the Saved (New)/Existing (Not Processed) Invoice
            return (foundPaymentInvoice.isPresent())? foundPaymentInvoice.get():
                    paymentInvoiceService.saveNew(paymentInvoice, currentAppUserDto);

        } catch (Exception e) {
            LOGGER.error("*** I could not save the new Invoice *** [{}]", e.getMessage());
            throw new DuplicateApplicationReferenceException("This Transaction cannot be processed");
        }

    }

    @Override
    public Optional<PaymentInvoiceDto> findPaymentInvoiceBySwitchId(String switchId) {
        if(switchId == null) return Optional.empty();

        Optional<PaymentInvoice> paymentInvoice = paymentInvoiceService.getRepository().findBySwitchTransactionId(switchId);

        return (paymentInvoice.isPresent())?
                Optional.of(paymentInvoiceService.entity2DTO(paymentInvoice.get())):Optional.empty();
    }

    @Override
    public Optional<PaymentInvoiceDto> findPaymentInvoiceByApplicatinFormId(String applicationFormId) {

        if(applicationFormId == null) return Optional.empty();

        Optional<List<PaymentInvoice>> paymentInvoice
                = paymentInvoiceService.getRepository().findByBillTransactionRef(applicationFormId);

        //LOGGER.info("findByBillTransactionRef {}", paymentInvoice);

        return (paymentInvoice.isPresent() && !paymentInvoice.get().isEmpty())?
                Optional.of(paymentInvoiceService.entity2DTO(paymentInvoice.get().get(0))):Optional.empty();
    }

    @Override
    public Optional<PaymentTransactionDto> findPaymentByApplicationFormId(String applicationFormId) {
        if(applicationFormId == null) return Optional.empty();

        PaymentTransactionDto paymentTransactionDto = PaymentTransactionDto.builder().build();

        Optional<List<Payment>> payment = paymentService.getRepository()
                                        .findByPaymentInvoice_BillTransactionRef(applicationFormId);

        boolean isFound = (payment.isPresent() && !payment.get().isEmpty());

        if(isFound) {
            Payment payment1 = payment.get().get(0);

            paymentTransactionDto = PaymentTransactionDto.builder()
                    .paymentInvoiceDto(paymentInvoiceService.entity2DTO(payment1.getPaymentInvoice()))
                    .paymentDto(paymentService.entity2DTO(payment1))
                    .build();
        }

        return (isFound)? Optional.of(paymentTransactionDto) : Optional.empty();
    }

    @Override
    public Optional<PaymentDto> findPaymentByInvoiceId(String invoiceId) {
        if(invoiceId == null) return Optional.empty();

        Optional<Payment> payment = paymentService.getRepository().findByPaymentInvoiceId (invoiceId);
        return (payment.isPresent())?
                Optional.of(paymentService.entity2DTO(payment.get())):Optional.empty();
    }

    @Override
    public Optional<PaymentInvoiceDto> findOnePaymentInvoiceById(String invoiceId) {
        if(invoiceId == null) return Optional.empty();

        PaymentInvoice paymentInvoice = paymentInvoiceService.findByID(invoiceId);

//        Optional<PaymentInvoice> paymentInvoice = paymentInvoiceService.getRepository().findBySwitchTransactionId(invoiceId);

        return (Optional.ofNullable(paymentInvoice).isPresent())?
                Optional.of(paymentInvoiceService.entity2DTO(paymentInvoice)):Optional.empty();
    }

    @Override
    public Optional<PaymentDto> processAndSaveSuccessfulSwitchResponse(Optional<PaymentInvoiceDto> paymentInvoiceDto,
                                                                       String amount_paid,
                                                                       Map<String, String> parameterMap,
                                                                       CurrentAppUserDto currentAppUserDto)
            throws PaymentException {
        if(!paymentInvoiceDto.isPresent() || amount_paid == null || amount_paid.isEmpty())
            throw new PaymentException("Wrong Payment Invoice or No Actual Payment Amount");

        Optional<PaymentInvoice> paymentInvoice = updatePaymentInvoice(paymentInvoiceDto, currentAppUserDto);
        if(!paymentInvoice.isPresent()) throw new PaymentException("Saving Processed Payment was Cancelled " +
                "due to a failed Payment Invoice Update");

        //Build the Payment Details and Save the payment details
        Payment payment = Payment.builder()
                .amountPaid(new BigDecimal(Double.parseDouble(amount_paid)))
                .paymentDate(ZonedDateTime.now())
                .narration("Payment of " + amount_paid + " was paid") // Will be externalized
                .paymentInvoice(paymentInvoice.get())
                .paymentOption(paymentInvoice.get().getPaymentOption())
                .paymentReference(paymentInvoice.get().getBillTransactionRef())
                .build();

        try {
            // Save the payment details
            Payment payment1 = paymentService.saveNew(payment, currentAppUserDto);
            //send mail to user to acknowledge payment
            //xPaymentService.sendConsumerPaidAlert(payment1);
            //LOGGER.debug("finished sending alert to user for bill payment");

            LOGGER.debug("Payment Record created {}");
            for (Map.Entry<String, String> entry : parameterMap.entrySet()) {
                String key = entry.getKey();
                String value = entry.getValue().toString();
                // do stuff
                LOGGER.debug(" key -> {}, value -> {}", key, value);
            }
            if(Optional.ofNullable(payment1).isPresent()) invokeWorkflow(payment1, currentAppUserDto);

            return (payment1 != null)?Optional.of(paymentService.entity2DTO(payment1)):Optional.empty();

        } catch (Exception e) {
            throw new PaymentException("Error Occurred Saving Payment Details "+e.getLocalizedMessage());
        }
    }

    @Override
    public Optional<PaymentDto> processAndSaveSuccessfulSwitchResponse(Optional<PaymentInvoiceDto> paymentInvoiceDto,
                                                                       PaymentUpdateRequestDto updateRequestDto,
                                                                       CurrentAppUserDto currentAppUserDto)
            throws PaymentException {
        if(!paymentInvoiceDto.isPresent())
            throw new PaymentException("Wrong Payment Invoice/Transaction Id");

        PaymentInvoice paymentInvoice = paymentInvoiceService.dto2Entity(paymentInvoiceDto.get());
        if(!Optional.ofNullable(paymentInvoice).isPresent()) throw new PaymentException("Could not process the " +
                "Payment Invoice Update");

        //fix make sure payment has not already been logged in the system
        //causes double records on use refresh
        Optional<Payment> paymentOptional = paymentService.getRepository()
                .findByPaymentInvoiceId(paymentInvoice.getId());

        if (paymentOptional.isPresent())
            throw new PaymentException("Duplicate Payment: This payment already exists!");

        //Build the Payment Details and Save the payment details
        Payment payment = Payment.builder()
                .amountPaid(updateRequestDto.getAmount())
                .paymentDate(updateRequestDto.getPaymentDate().atStartOfDay(ZoneOffset.UTC))
                .narration(updateRequestDto.getPaymentDescription()) // Will be externalized
                .paymentInvoice(paymentInvoice)
                .paymentOption(paymentInvoice.getPaymentOption())
                .paymentReference(gson.toJson(updateRequestDto))
                .build();

        try {
            // Save the payment details
            Payment savedPayment = paymentService.saveNew(payment, currentAppUserDto);
            // Update the payment status of the payment  invoice
            LOGGER.info("Updating the payment status to PAID");
            paymentInvoice.setPaymentStatus(paymentStatusService.findByID(AppConstant.PaymentStatus.PAID));
            paymentInvoiceService.saveUpdate(paymentInvoice, currentAppUserDto);
            LOGGER.info("Finished updating the payment status to PAID");
            //send mail to user to acknowledge payment
            //LOGGER.debug("finished sending alert to user for bill payment");

            LOGGER.debug("Payment Record successfully created");
            if(Optional.ofNullable(savedPayment).isPresent()) invokeWorkflow(savedPayment, currentAppUserDto);

            return (savedPayment != null)?Optional.of(paymentService.entity2DTO(savedPayment)):Optional.empty();
        } catch (Exception e) {
            throw new PaymentException("Payment Update Error Occurred Saving Payment Details "
                    +e.getLocalizedMessage());
        }
    }

    @Override
    public Optional<PaymentDto> generatePolicy(Optional<PaymentInvoiceDto> paymentInvoiceDto, CurrentAppUserDto currentAppUserDto) throws ModelAlreadyExistException {
        return null;
    }

    private Optional<PaymentInvoice> updatePaymentInvoice(Optional<PaymentInvoiceDto> paymentInvoiceDto, CurrentAppUserDto currentAppUserDto) {
        if(!paymentInvoiceDto.isPresent()) return Optional.empty();

        PaymentInvoice paymentInvoice = paymentInvoiceService.dto2Entity(paymentInvoiceDto.get());
        // Update the payment invoice object
        paymentInvoice.setPaymentStatus(paymentStatusService.findByID(paymentInvoiceDto.get().getPaymentStatusId()));
        paymentInvoice.setSwitchResponse(paymentInvoiceDto.get().getSwitchResponse());

        try {
            paymentInvoice = paymentInvoiceService.saveUpdate(paymentInvoice, currentAppUserDto);
            LOGGER.info("Finished Saving updated Payment Invoice{}", paymentInvoice);
            return (paymentInvoice != null)?Optional.of(paymentInvoice):Optional.empty();
        } catch (Exception e) {
            LOGGER.error("***Error occurred updating the payment invoice ***");
            return Optional.empty();
        }
    }

    @Override
    public Optional<ResponseStatusDto> getTransactionStatus(String strategyType, Map<String, String> parameterMap) {
        ResponseStatusDto responseStatusDto = paymentProcessorServiceFactory
                .getPaymentStrategyService(strategyType)
                .getTransactionStatus(parameterMap);
        return (responseStatusDto != null)?Optional.of(responseStatusDto):Optional.empty();
    }

    @Override
    public boolean checkPaymentExistenceByInvoiceId(String paymentOptionId) {
        if(paymentOptionId == null) return false;

        Optional<Payment> payment = paymentService
                .getRepository().findByPaymentInvoiceId(paymentOptionId);
        return (payment.isPresent());
    }

    @Override
    public boolean checkPaymentExistenceByInvoiceId(String applicationFormId, String paymentStatus) {
        if(applicationFormId == null) return true;

        Optional<Payment> payment = paymentService.getRepository()
                .findByPaymentInvoice_BillTransactionRefAndPaymentInvoice_PaymentStatus_Id(
                        applicationFormId,paymentStatus);
        return (payment.isPresent());
    }

    @Override
    public Optional<PaymentInvoiceDto> getPaymentInvoiceByUserId(String userId) {
        PaymentInvoice invoice = paymentInvoiceService.fetchPaymentInvoiceByUserId(userId);
        if (invoice == null)
            Optional.empty();

        PaymentInvoiceDto paymentInvoiceDto = paymentInvoiceService.entity2DTO(invoice);
        return Optional.of(paymentInvoiceDto);
    }

    @Override
    public BigDecimal calculatePremium(List<FormGroup> formGroupList, String policyTypeId) {
        if(formGroupList == null || formGroupList.isEmpty()) return new BigDecimal(0.0);
        // Extract the FormControls
        Map<String, String> formControlList = new HashMap<>();
        formGroupList.stream().forEach(fg -> {
            fg.getFormControls().stream().forEach(fc ->
                    formControlList.put(fc.getLabel(), ""+fc.getValue()));
        });

        for(Map.Entry<String, String> entry : formControlList.entrySet()) {
            LOGGER.info("{} - {}", entry.getKey(), entry.getValue());
        }

        //Fetch the rules associated with the selected policy type
        Optional<List<FeeCalculatorRuleDto>> ruleList = feeCalculatorOperationService
                .retrieveFeeCalculatorRuleByPolicyType(policyTypeId);

        if(!ruleList.isPresent()) return new BigDecimal(0.0);
        FeeCalculatorRuleDto fcrd = ruleList.get().get(0);
        String tempLabel = formControlList.get(fcrd.getFormLabel());
        tempLabel = (tempLabel != null)?tempLabel.replaceAll("_|\""," "):"";
        LOGGER.info("Value: {}", tempLabel.trim());
        // build the feeCalculatorRequest
        FeeCalculatorRequest fcr = FeeCalculatorRequest.builder()
                .label(tempLabel.trim())
                .build();

        return computeFee(executeFeeCalculatorRulesEngine(ruleList.get(), fcr), formGroupList);
    }



    @Async
    protected void invokeWorkflow(Payment payment1, CurrentAppUserDto currentAppUserDto) {
        // Retrieve the application Form
        ApplicationForm applicationForm = applicationFormService.findByID(
                payment1.getPaymentInvoice().getBillTransactionRef());

        if(applicationForm != null)
            try {
            // Execute the workflow task
                workflowOperationService.runWorkflow(Optional.of(applicationFormService.entity2DTO(applicationForm)),
                        currentAppUserDto);
            } catch (Exception e) { LOGGER.error("Exception Occured: {}", e.getMessage()); }

    }

    private String executeFeeCalculatorRulesEngine(List<FeeCalculatorRuleDto> feeCalculatorRuleDtos,
                                                   FeeCalculatorRequest feeCalculatorRequest) {
        try {
            List<Rule> rules = new ArrayList<>();
            feeCalculatorRuleDtos.stream().forEach(fcr -> {
                rules.add(new Rule(fcr.getRuleName(), rebuildExpression(fcr.getRuleExpression()), fcr.getRuleOutcome(),
                        (int)fcr.getRulePriority(), fcr.getRuleNamespace(), fcr.getRuleDescription()));
            });

            LOGGER.info("feeCalculatorRequest {}", feeCalculatorRequest);

            Engine engine = new Engine(rules, true);
            String outcome = engine.getBestOutcome(feeCalculatorRequest);

            for(FeeCalculatorRuleDto fcrd : feeCalculatorRuleDtos)
                if(fcrd.getRuleOutcome().equalsIgnoreCase(outcome))
                    return fcrd.getId();

            return "";

        }catch (CompileException ce) {
            LOGGER.error("CompileException {}", ce.getLocalizedMessage());
        }catch (ParseException ce) {
            LOGGER.error("ParseException {}", ce.getLocalizedMessage());
        }catch (DuplicateNameException ce) {
            LOGGER.error("DuplicateNameException {}", ce.getLocalizedMessage());
        }catch (NoMatchingRuleFoundException ce) {
            LOGGER.error("NoMatchingRuleFoundException {}", ce.getLocalizedMessage());
        }
        return "";
    }

    private BigDecimal computeFee(String rulesId, List<FormGroup> formGroupList) {
        if(rulesId == null || rulesId.isEmpty()) return new BigDecimal(0.0);

        Optional<List<FeeCalculatorDto>> feeCalculatorDtos = feeCalculatorOperationService
                .retrieveFeeCalculatorByRuleId(rulesId);

        if(!feeCalculatorDtos.isPresent()) return new BigDecimal(0.0);
        double totalAmountPayable = 0.0;
        for(FeeCalculatorDto fcd : feeCalculatorDtos.get()) {
            Optional<FeeCalculatorStrategyDto> fcs = feeCalculatorOperationService
                    .retrieveOneFeeCalculatorStrategy(fcd.getFeeCalculatorStrategyId());
            if(!fcs.isPresent()) continue;

            double amount  = computeByFeeType(fcs.get().getName(),
                    fcd.getValue() != null?fcd.getValue().doubleValue():0,
                    fcd.getAdditionalValue() != null?fcd.getAdditionalValue().longValue():0l,
                    getFormValue(fcd.getFormFieldLabel(), formGroupList));

            totalAmountPayable += amount;
        }

        LOGGER.info("Total Amount Payable {}", totalAmountPayable);
        return new BigDecimal(totalAmountPayable);
    }

    private long getFormValue(final String formLabel, List<FormGroup> formGroupList) {
        if(formLabel == null || formLabel.isEmpty())
            return 0;

        for(FormGroup f: formGroupList) {
            for(FormControl fc: f.getFormControls())
                if (fc.getLabel().contains(formLabel))
                    return Long.parseLong(fc.getValue().toString().replace("\"",""));
        }

        return 0;
    }

    private String rebuildExpression(String expression) {
        String[] operator = expression.split(" ");
        if(operator.length > 1) {
            String replaceableOperator = operator[1].trim();
            return expression.replaceAll(replaceableOperator,
                    utilOperationService.getRelationalOperatorType(replaceableOperator));
        }
        return expression;
    }

    /****** Implemented as factory *****/
    private double computeByFeeType(final String fType, final double amount,
                                    final long divisor, final long value) {
        LOGGER.info("Compute By: {}", fType);
        try {
            return feeCalculationServiceFactory.
                    getPaymentCalculator(fType).
                    computePaymentByFeeStrategy(amount, divisor, value);
        }catch(Exception ex) {
            LOGGER.error("****** Error: "+ex.getMessage());
            ex.printStackTrace();
        }
        return 0.0;
    }

    private Optional<Cart> buildAndSaveCartLineItem(Optional<Cart> createdCart,
                                                    Optional<List<PolicyDetails>> policyDetails,
                                                    CurrentAppUserDto currentAppUserDto)
            throws InvalidCartContentException {
        if(!createdCart.isPresent() || !policyDetails.isPresent() || policyDetails.get().isEmpty())
            throw new InvalidCartContentException("Could not process Cart line items");

        // Create a list object to hold the cart line item
        List<CartLineItem> cartLineItemList = new ArrayList<>();
        try {
            policyDetails.get().stream().forEach(pd -> {
                LOGGER.info("== {}", pd.getSelectedPolicyId());
                Optional<FormElementDefinition> elementDefinition = formElementDefinitionService.getRepository()
                        .findByPolicyType_Id(pd.getSelectedPolicyId());

                FormData formData = saveFormData(FormData.builder()
                        .formReferenceNumber(utilOperationService.generateReferenceNumber(7L))
                        .formDataEntry(utilOperationService.generateJsonObjectFromFormGroup(pd.getFormGroups()))
                        .formElementDefinition(elementDefinition.get())
                        .build(), currentAppUserDto);

                cartLineItemList.add(CartLineItem.builder()
                        .cart(createdCart.get())
                        .formData(formData)
                        .policyType(policyTypeService.findByID(pd.getSelectedPolicyId()))
                        .productName(pd.getPolicyName())
                        .productPrice(pd.getPolicyAmount())
                        .quantity(pd.getQuantity())
                        .build());
            });
            // Save the cart line item List
            LOGGER.info("*** Saving Cart Line Item ****");
            cartLineItemService.saveNew(cartLineItemList, currentAppUserDto);
            LOGGER.info("*** Successfully created Cart Line Item(s) ***");
        }catch (Exception ex){
            LOGGER.error("Problem encountered while processing cart line items {}", ex.getMessage());
            ex.printStackTrace();
            throw new InvalidCartContentException("Could not process Cart Line Item");
        }
        return createdCart;
    }

    private FormData saveFormData(FormData entity, CurrentAppUserDto currentAppUserDto) {
        try {
            return formDataService.saveNew(entity, currentAppUserDto);
        } catch (Exception e) {
            LOGGER.error("Problem encountered while processing form data {}", e.getMessage());
        }
        return null;
    }

    private Optional<Cart> saveCart(Cart cart, CurrentAppUserDto currentAppUserDto) throws InvalidCartContentException {
        if(cart == null) throw new InvalidCartContentException("The Cart Could not be built successfully!");
        Cart cart1; // Create an empty cart object
        try {
            cart1 = cartService.saveNew(cart,currentAppUserDto);
        } catch (Exception e) {
            LOGGER.error("*** Saving Cart details failed ***");
            throw new InvalidCartContentException("Could not process cart details");
        }
        return Optional.of(cart1);
    }

}
