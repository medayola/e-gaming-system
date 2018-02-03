package com.cwg.egaming;

import com.cwg.egaming.domain.ApplicationForm;
import com.cwg.egaming.domain.dto.ApplicationFormDto;
import com.cwg.egaming.domain.dto.DocumentDto;
import com.cwg.egaming.domain.dto.FormFieldTypeDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.dto.CustomApplicationDto;
import com.cwg.egaming.service.dto.ResponseStatusDto;
import com.cwg.egaming.service.dto.model.AbstractPayloadDto;
import com.cwg.egaming.service.dto.model.TaskResult;
import com.cwg.egaming.service.dto.service.GenericSmsDto;
import com.cwg.egaming.service.exception.InvalidDocumentDetailsException;
import com.cwg.egaming.service.exception.ModelNotFoundException;
import com.cwg.egaming.web.WebAppServer;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.util.Assert;

import java.math.BigDecimal;
import java.util.*;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 6/5/17
 */

@RunWith(SpringRunner.class)
@SpringBootTest(classes = WebAppServer.class)
public class ApplicationTest extends AbstractApplicationTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApplicationTest.class);



    @Test
    public void loadContext() {
        System.err.println("***This is a test ***");
    }

//    @Test
//    public void test_workflow() {
//        ApplicationForm applicationForm = applicationFormService.findByID("AE2DD58DD0484CEAB1B14BDA7BA59B2E");
//        ApplicationFormDto applicationFormDto = applicationFormService.entity2DTO(applicationForm);
//        context.setApplicationFormDto(applicationFormDto);
//
//        // Perform the workflow Activity here
//        try {
//            LOGGER.info("**** Before Context {} ***",context.getApplicationFormDto());
//            workflowActivity.executeTask(context);
//            LOGGER.info("**** After Context {} ***",context.getApplicationFormDto());
//
//            ApplicationForm applicationForm1 = applicationFormService.dto2Entity(context.getApplicationFormDto());
//            applicationForm1.setApplicationStateId(context.getApplicationFormDto().getApplicationStateId());
//            applicationForm1.setApplicationStateDescription(context.getApplicationFormDto().getApplicationStateDescription());
//            applicationForm1 = applicationFormService.saveUpdate(applicationForm1, null);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        Assert.notNull(context, "***State not Found  ***");
//    }

    @Test
    public void workflowServiceTest() {
        ApplicationForm applicationForm = applicationFormService.findByID("AE2DD58DD0484CEAB1B14BDA7BA59B2E");
        ApplicationFormDto applicationFormDto = applicationFormService.entity2DTO(applicationForm);
        try {
            Optional<TaskResult> taskResultOptional
                    = workflowOperationService.runWorkflow(Optional.of(applicationFormDto), null);

            LOGGER.info("Result {}", taskResultOptional);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

//  //  @Test
//    public void test_payment_split_and_settlement_service() {
//        Payment payment = paymentService.findByID("62tgrr66");
//        if(payment == null) return;
//
//        PaymentDto paymentDto = paymentService.entity2DTO(payment);
//        splittingOperationService.performSplit(paymentDto.getAmountPaid(), paymentDto.getPaymentReference(),
//                AppConstant.SettlementOptions.SPLIT_AND_SETTLE, null);
//    }
//
//    @Test
//    public void test_payment_split_service() {
//        Payment payment = paymentService.findByID("62tgrr66");
//        if(payment == null) return;
//
//        PaymentDto paymentDto = paymentService.entity2DTO(payment);
//        List<PayeeDto> payeeDtoList =splittingOperationService.performSplit(paymentDto.getAmountPaid(), paymentDto.getPaymentReference(),
//                AppConstant.SettlementOptions.SPLIT_ONLY,null);
//
//        payeeDtoList.forEach(payee -> {
//            LOGGER.info("Payee Name: {}\nShare: {}\n\n", payee.getPayeeName(),
//                    AppConstant.decimalFormat.format(payee.getActualShareAmount()));
//        });
//    }
//
//    @Test
//    public void test_payment_split_and_save_settlement_service() {
//        Payment payment = paymentService.findByID("62tgrr66");
//        if(payment == null) return;
//
//        PaymentDto paymentDto = paymentService.entity2DTO(payment);
//        List<PayeeDto> payeeDtoList =splittingOperationService.performSplit(paymentDto.getAmountPaid(),
//                paymentDto.getPaymentReference(),
//                AppConstant.SettlementOptions.SPLIT_ONLY,null);
//
//        if(payeeDtoList == null) return;
//
//        payeeDtoList.forEach(payee -> {
//            LOGGER.info("Payee Name: {}\nShare: {}\n\n", payee.getPayeeName(),
//                    AppConstant.decimalFormat.format(payee.getActualShareAmount()));
//        });
//
//        // Settle and save details
//        splittingOperationService.allocateBeneficiaryRevenue(payeeDtoList,
//                paymentDto.getPaymentReference(),null);
//    }


    @Test
    public void paymentService() throws ModelNotFoundException {

        LOGGER.info(" about posting to pay direct service");

        AbstractPayloadDto abstractPayloadDto= AbstractPayloadDto.builder()
                .amount(BigDecimal.valueOf(1000))
                .channelName("POS")
                .payerAddress("LAGOS")
                .clientId("EGAMING")
                .payerDescription("Payment")
                .itemCode("01")
                .payerEmail("babs.owolabi@gmail.com")
                .payerName("Babs")
                .payerPhone("09090090098")
                .build();

        ResponseStatusDto responseStatusDto= paydirectPaymentProcessorStrategy.getTransactionStatus(abstractPayloadDto);

        LOGGER.info(" respose status {} ", responseStatusDto);
    }

    @Test
    public void test_sms() throws InterruptedException {
        Map<String, Object> extraObj = new HashMap<>();
        extraObj.put("token", UUID.randomUUID().toString().replace("-",""));

        GenericSmsDto genericSmsDto = GenericSmsDto.builder()
                .messageId("EGMS")
                .message("Baba-Ijebu")
                .messageRecipientNo(Arrays.asList(new String[]{"08140778866","08053266755"}))
                .countryId(AppConstant.CountryConstant.NIGERIA)
                .extraObject(extraObj)
                .build();

        notificationService.sendSms(genericSmsDto);
    }

    @Test
    public void selectRelationalOperatorTypeTest() {
        LOGGER.info("Selected Operator Type {}", utilOperationService.getRelationalOperatorType("gt="));
    }

    @Test
    public void listFormFieldTypesTest() {
       Optional<List<FormFieldTypeDto>>  formFieldTypeDtos = templateOperationService.getFormFieldTypes();

       if(formFieldTypeDtos.isPresent())
           formFieldTypeDtos.get().forEach(formFieldTypeDto ->
                LOGGER.info("Name {}, Description {}",
                        formFieldTypeDto.getComponentName(),
                        formFieldTypeDto.getDisplayName())
           );
    }

    @Test
    public void checkPaymentInvoiceByApplicationFormIdTest(){

        Optional<List<CustomApplicationDto>> documentCategoryDtoOptional
                = documentOperationService
                .getCustomApplicationFormsByStatus(""+ AppConstant.RegistrationStatus.PENDING);;

        if(documentCategoryDtoOptional.isPresent())
            documentCategoryDtoOptional.get().forEach(customDocumentCategory ->
            LOGGER.info("*** details: {} ***", customDocumentCategory));
        else LOGGER.error("No result found");
    }

    @Test
    public void generateDocumentTest() {

        Optional<CustomApplicationDto> customApplicationDto
                = documentOperationService.getApplicationFormById("61A43EC7627745F19F0BC76E643ABAFA");

        if(customApplicationDto.isPresent()) {
            ApplicationFormDto applicationFormDto = customApplicationDto.get().getApplicationFormDto();
            try {
                Optional<DocumentDto> documentDto
                        = documentOperationService.createDocument(Optional.of(applicationFormDto), null);
                LOGGER.info("Document Created {}", documentDto.isPresent());
            } catch (InvalidDocumentDetailsException e) {
                e.printStackTrace();
            }
        }
    }
}
