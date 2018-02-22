package com.cwg.egaming.service.custom.impl;

import com.cwg.egaming.domain.dto.*;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.custom.*;
import com.cwg.egaming.service.dto.*;
import com.cwg.egaming.service.exception.BillGenerationException;
import com.cwg.egaming.service.exception.DataUploadException;
import com.cwg.egaming.service.exception.InvalidCartContentException;
import com.cwg.egaming.service.exception.InvalidPaymentProcessorException;
import com.itextpdf.text.DocumentException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.*;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 12/13/17
 */
@Service
public class DemandNoticeOperationServiceImpl implements DemandNoticeOperationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DemandNoticeOperationServiceImpl.class);
    private static final String DEMAND_NOTICE[] = {"name","address","phone","mobile","email","company","code"};

    private FeeCalculatorOperationService feeCalculatorOperationService;
    private UtilOperationService utilOperationService;
    private PaymentOperationService paymentOperationService;
    private DocumentGeneratorService documentGeneratorService;
    private DocumentOperationService documentOperationService;

    @Autowired
    public DemandNoticeOperationServiceImpl(FeeCalculatorOperationService feeCalculatorOperationService,
                                            UtilOperationService utilOperationService,
                                            PaymentOperationService paymentOperationService,
                                            DocumentGeneratorService documentGeneratorService,
                                            DocumentOperationService documentOperationService) {

        this.feeCalculatorOperationService = feeCalculatorOperationService;
        this.utilOperationService = utilOperationService;
        this.paymentOperationService = paymentOperationService;
        this.documentGeneratorService = documentGeneratorService;
        this.documentOperationService = documentOperationService;
    }



    @Override
    public Optional<String> generateDemandNotice(Optional<String> filePath,
                                                 Optional<List<DemandNoticeDto>> demandNoticeDto,
                                                 CurrentAppUserDto currentAppUserDto)
            throws BillGenerationException, IOException, DocumentException, InvalidCartContentException {

        if(!filePath.isPresent() || !demandNoticeDto.isPresent()) return Optional.empty();

        // Step 1. Create user profile and application
        Optional<List<DemandNoticeDto>> demandNoticeDtoList
                = createApplicationFormDetails(demandNoticeDto, currentAppUserDto);

        // Step 2. Generate the Payment Reference(s) and update the demand notice
        demandNoticeDtoList = generatePaymentReferences(demandNoticeDtoList.get(), currentAppUserDto);

        // Step 3. Generate the downloadable Bill and return the Bill file name (PDF)
        return Optional.of(documentGeneratorService.generateBill(filePath.get(), demandNoticeDtoList.get()));
    }

    @Override
    public Optional<List<DemandNoticeDto>> buildDemandNotice(Optional<List<FormDataDto>> dataDtoList,
                                                             Optional<PolicyTypeDto> documentTypeDto)
            throws DataUploadException {

        if(!dataDtoList.isPresent() || dataDtoList.get().isEmpty() || !documentTypeDto.isPresent())
            return Optional.empty();

        Optional<List<FeeCalculatorDto>> calculatorDtos
                = feeCalculatorOperationService.retrieveFeeCalculatorByDocumentType(documentTypeDto.get().getId());
        List<DemandNoticeDto> demandNoticeDtoList = new ArrayList<>();
        List<String> errorList = new ArrayList<>();

        if(calculatorDtos.isPresent() && !calculatorDtos.get().isEmpty()) {

            dataDtoList.get().forEach(formDataDto -> {
                Map<String,Object> lineItems = new HashMap<>();

                DemandNoticeDto demandNoticeDto = DemandNoticeDto.builder()
                        .billIssueDate(AppConstant.dateFormatNoDate2.format(ZonedDateTime.now()))
                        .billNumber(utilOperationService.getTranRef())
                        .customerReferenceNumber(utilOperationService.getTranRef())
                        .yearOfBilling(AppConstant.dateFormatYearOnly.format(ZonedDateTime.now()))
                        .policyTypeDto(documentTypeDto.get())
                        .formDataDto(formDataDto)
                        .totalAmount(new BigDecimal(0))
                        .build();

                List<FormGroup> formGroupList
                        = utilOperationService.generateFormGroupObjectFromJson(formDataDto.getFormDataEntry());

                /*List<String> errorList1 = utilOperationService.validateFormGroupEntries(formGroupList);

                errorList.addAll(errorList1);*/

                formGroupList.forEach(formGroup -> {

                    formGroup.getFormControls().forEach(fc -> {
//                        fc.isRequired()
                        calculatorDtos.get().forEach(feeCalculatorDto -> {
                            if(fc.getLabel().toLowerCase().contains(DEMAND_NOTICE[0]))
                                demandNoticeDto.setBusinessName(checkAndRemoveQuote(fc.getValue()));
                            else if(fc.getLabel().toLowerCase().contains(DEMAND_NOTICE[1]))
                                demandNoticeDto.setAddress(checkAndRemoveQuote(fc.getValue()));
                            else if(fc.getLabel().toLowerCase().contains(DEMAND_NOTICE[2]))
                                demandNoticeDto.setPhone(checkAndRemoveQuote(fc.getValue()));
                            else if(fc.getLabel().toLowerCase().contains(DEMAND_NOTICE[3]))
                                demandNoticeDto.setMobile(checkAndRemoveQuote(fc.getValue()));
                            else if(fc.getLabel().toLowerCase().contains(DEMAND_NOTICE[4]))
                                demandNoticeDto.setEmail(checkAndRemoveQuote(fc.getValue()));
                            else if(fc.getLabel().toLowerCase().contains(DEMAND_NOTICE[6]))
                                demandNoticeDto.setCode(checkAndRemoveQuote(fc.getValue()));
                            else if(fc.getLabel().equalsIgnoreCase(feeCalculatorDto.getFormFieldLabel())) {

                                String strAmount = checkAndRemoveQuote(fc.getValue());
                                double amount = Double.parseDouble(!strAmount.isEmpty()?strAmount : "0");

                                lineItems.put(feeCalculatorDto.getFormFieldLabel(), amount);

                                demandNoticeDto.setTotalAmount(
                                        demandNoticeDto.getTotalAmount().add(new BigDecimal(amount)));
                            }
                        });
                    });
                    demandNoticeDto.setLineItems(lineItems);
                });

                demandNoticeDtoList.add(demandNoticeDto );

            });

        }

        if(!errorList.isEmpty()) {
            LOGGER.error("Upload Error: {}", errorList);
            throw new DataUploadException("Upload Failed", errorList);
        }

        return Optional.of(demandNoticeDtoList);
    }


    @Override
    public List<CustomFormGroup> validateDataEntries(Optional<List<FormDataDto>> dataDtoList) {

        List<CustomFormGroup> customFormGroupList = new ArrayList<>();

        // Check for List Nullability and Empty List
        if(!dataDtoList.isPresent() || dataDtoList.get().isEmpty()) {
            customFormGroupList.add(CustomFormGroup.builder().message("No Data Entries were found!").build());
            return customFormGroupList;
        }

        dataDtoList.get().forEach(formDataDto -> {
            List<FormGroup> formGroupList
                    = utilOperationService.generateFormGroupObjectFromJson(formDataDto.getFormDataEntry());

            customFormGroupList.addAll(utilOperationService.validateFormGroupEntries(formGroupList));
        });

        return customFormGroupList;
    }

    /**
     * Utility method(s)
     * @param demandNoticeDtoList
     * @return
     */
    private Optional<List<DemandNoticeDto>> generatePaymentReferences(List<DemandNoticeDto> demandNoticeDtoList,
                                                                      CurrentAppUserDto currentAppUserDto)
            throws BillGenerationException {
        Optional<PaymentOptionDto> selectedPaymentOptionDto
                = paymentOperationService.retrieveOnePaymentOptionByNameAndCategory(
                        demandNoticeDtoList.get(0).getCode(), AppConstant.PaymentCategory.API_LEVEL);

        if(!selectedPaymentOptionDto.isPresent()) return Optional.empty();

        //Loop through the demand notice and send request for bill reference
        demandNoticeDtoList.forEach(demandNoticeDto -> {
            try {
                Optional<ResponseStatusDto> responseStatusDto = paymentOperationService
                        .processPaymentViaPaymentProcessor(buildCustomerProductDetails(demandNoticeDto),
                                selectedPaymentOptionDto.get(),
                                0, currentAppUserDto);

                if(!responseStatusDto.isPresent()) return;

                String customerReference = responseStatusDto.get()
                        .getPayDirectResponseDto()
                        .getResponseEntity()
                        .getBody()
                        .getCustomerReference();

                LOGGER.info("\n*** New Customer Reference from Paydirect {}", customerReference);
                demandNoticeDto.setCustomerReferenceNumber(customerReference);

            }catch (InvalidPaymentProcessorException ipe) {
                LOGGER.error("Demand Notice Process Error: {}", ipe.getMessage());
                return;
            }
        });

        return Optional.of(demandNoticeDtoList);
    }

    private Optional<List<DemandNoticeDto>> createApplicationFormDetails(Optional<List<DemandNoticeDto>> demandNoticeDtoList,
                                              CurrentAppUserDto currentAppUserDto) throws InvalidCartContentException {
       Optional<List<ApplicationFormDto>> applicationFormDtoList = documentOperationService.saveApplicationForm(
                demandNoticeDtoList.get(), currentAppUserDto);

       demandNoticeDtoList.get().forEach(demandNoticeDto -> {
           demandNoticeDto.setApplicationFormDto(
                   getMatchedApplicationForm(demandNoticeDto.getBillNumber(), applicationFormDtoList).get());
       });

       return demandNoticeDtoList;
    }

    private CustomerProductDetailsDto buildCustomerProductDetails(DemandNoticeDto demandNoticeDto) {
        CustomerDetailDto customerDetailDto = CustomerDetailDto.builder()
                .customerId(demandNoticeDto.getBillNumber())
                .customerName(demandNoticeDto.getBusinessName())
                .customerAddress(demandNoticeDto.getAddress())
                .customerEmail(demandNoticeDto.getEmail())
                .customerPhone(demandNoticeDto.getPhone())
                .build();

        ProductDetailDto productDetailDto = ProductDetailDto.builder()
                .productId(demandNoticeDto.getApplicationFormDto().getId())
                .productCode(demandNoticeDto.getCode())
                .productDescription(demandNoticeDto.getPolicyTypeDto().getDescription())
                .productName(demandNoticeDto.getPolicyTypeDto().getName())
                .productPrice(demandNoticeDto.getTotalAmount())
                .build();


        return CustomerProductDetailsDto.builder()
                .customerDetails(customerDetailDto)
                .productDetails(productDetailDto)
                .build();

    }

    private Optional<ApplicationFormDto> getMatchedApplicationForm(String billNumber,
                                                         Optional<List<ApplicationFormDto>> applicationFormDtoList) {

        LOGGER.debug("*** Fetching the appropriate application form object for {}***", billNumber);
        return applicationFormDtoList.get()
                .stream()
                .filter(formDto -> formDto.getReferenceCode().equalsIgnoreCase(billNumber)).findFirst();

    }

    private String checkAndRemoveQuote(Object object) {
        return (object != null)?object.toString().replaceAll("\"",""):"";
    }

}
