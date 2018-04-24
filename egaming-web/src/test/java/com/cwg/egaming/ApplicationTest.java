package com.cwg.egaming;

import com.cwg.egaming.domain.ApplicationForm;
import com.cwg.egaming.domain.PaymentInvoice;
import com.cwg.egaming.domain.dto.ApplicationFormDto;
import com.cwg.egaming.domain.dto.CompanyTypeDto;
import com.cwg.egaming.domain.dto.DocumentDto;
import com.cwg.egaming.domain.dto.FormFieldTypeDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.dto.CustomAgentDto;
import com.cwg.egaming.service.dto.CustomApplicationDto;
import com.cwg.egaming.service.dto.PaymentTransactionDto;
import com.cwg.egaming.service.dto.ResponseStatusDto;
import com.cwg.egaming.service.dto.model.AbstractPayloadDto;
import com.cwg.egaming.service.dto.model.TaskResult;
import com.cwg.egaming.service.dto.service.GenericSmsDto;
import com.cwg.egaming.service.exception.DuplicateApplicationReferenceException;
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
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.*;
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
    int counter = 0;
    BigDecimal amount;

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
    public void checkPaymentByApplicationFormIdTest() {
        Optional<PaymentTransactionDto> paymentTransactionDtoOptional
                = paymentOperationService
                .findPaymentByApplicationFormId("61A43EC7627745F19F0BC76E643ABAFA");

        if(paymentTransactionDtoOptional.isPresent())
            LOGGER.info("*** details: {} ***", paymentTransactionDtoOptional.get());
        else LOGGER.error("No result found");
    }

    @Test
    public void retrieveAgentLinkedUserByAgentId() {
        Optional<CustomAgentDto> customAgentDto
                = agentOperationService.fetchAgentLinkedAppUser("14077DDC686948889E85CFD8C63CF16E");

        LOGGER.info("Test custom agent dto {}\n{}", customAgentDto.get(),
                customAgentDto.get().getAppUserDto().getId());

        Optional<List<CustomApplicationDto>> customApplicationDtos =
                documentOperationService.getCustomApplicationFormsByApplicantId(customAgentDto.get()
                        .getAppUserDto().getId());

        LOGGER.info("Custom Application dto {}", customApplicationDtos.get().size());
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

    @Test
    public  void totalCategorizedRevenueTest(){

        /*Optional<List<Object[]>> resultSet = dashboardService.retrieveTotalRevenue();

        resultSet.get().forEach( rs -> {
            LOGGER.info("{} ",rs.length);
            for(Object obj : rs)
                LOGGER.info("{} ", obj);
        });*/
    }

    @Test
    public  void monthlyRevenueTest(){
//        ZonedDateTime zonedDateTime = ZonedDateTime.now();
//
//        String startDate = "2017-12-01";
//        String endDate = AppConstant.dateFormatNoDate2.format(zonedDateTime);

//        LocalDate startDate = LocalDate.of(2017, 12, 1); //"2017-12-01";
//        LocalDate endDate = ZonedDateTime.now().toLocalDate();

        LocalDate startDate = LocalDate.of(2018,02,01);
        LocalDate endDate = LocalDate.of(2018,02,28);



        LOGGER.info("Start Date: {}\nEnd Date: {}", startDate, endDate);
        //System.out.printf("first day of week (0 or 1) == %d \n",
//                ChronoField.DAY_OF_WEEK.range().getMinimum());

//        LocalDate initial =  ZonedDateTime.now().toLocalDate();//   LocalDate.of(2014, 2, 13);
//        LocalDate start = initial.withDayOfMonth(1);
//        LocalDate end = initial.withDayOfMonth(initial.lengthOfMonth());


//        Date date1 = java.sql.Date.valueOf(start);

//        LOGGER.info("{}***", date1);
//        Date date2 = null;

        /*SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        try {
            date1 = simpleDateFormat.parse(startDate);
            date2 = simpleDateFormat.parse(endDate);
        } catch (ParseException e) {
            e.printStackTrace();
        }
*/
       /* Optional<List<Object[]>> resultSet = dashboardService.retrieveRevenueByMonthRange(startDate, endDate);

        resultSet.get().forEach( rs -> {
            LOGGER.info("{} ",rs.length);
            for(Object obj : rs)
                LOGGER.info("{} ", obj);
        });*/
    }

    @Test
    public  void weeklyRevenueTest(){

//        LocalDate startDate = ZonedDateTime.now().toLocalDate();
//        LocalDate endDate = ZonedDateTime.now().toLocalDate();

        LocalDate startDate = LocalDate.of(2018,02,01);
        LocalDate endDate = LocalDate.of(2018,02,28);
/*
        Optional<List<Object[]>> resultSet = dashboardService.retrieveRevenueByWeekRange(startDate, endDate);

        resultSet.get().forEach( rs -> {
            LOGGER.info("{} ",rs.length);
            for(Object obj : rs)
                LOGGER.info("{} ", obj);
        });

        LOGGER.info("No of Weeks {}", ChronoUnit.WEEKS.between(startDate, endDate));
        long noOfWeeks = ChronoUnit.WEEKS.between(startDate, endDate) + 1;

        Map<String, List<Object[]>> weeks = new HashMap<>();
        Map<String, List<Object[]>> pivotData = new HashMap<>();

        resultSet.get().forEach( rs -> {
            rs[3] = ZonedDateTime.parse(rs[2].toString())
                    .get(WeekFields.ISO.weekOfMonth());

            if(weeks.containsKey(rs[0].toString())) {
                List<Object[]> previousObject = weeks.get(rs[0].toString());
                previousObject.add(rs);
            }else {
                List<Object[]> newObject = new ArrayList<>();
                newObject.add(rs);
                weeks.put(rs[0].toString(), newObject);
            }
        });

        weeks.forEach((k, v) -> {
            v.forEach(o -> {
                LOGGER.info("{} == {}", k, o);
                ZonedDateTime date = ZonedDateTime.parse(o[2].toString());
                int day = date.get(WeekFields.ISO.weekOfMonth());
                LOGGER.info("Week # {}", day);
            });

        });

        counter = 0;

        while(++counter <= noOfWeeks) {

            weeks.forEach((k, v) -> {
                Object[] data = {"Week "+ counter, 0};
               amount = new BigDecimal(0);

                v.forEach(o -> {

                    if(Integer.parseInt(o[3].toString()) == counter)
                        amount = amount.add(new BigDecimal(o[1].toString()));
                });

                data[1] = amount.doubleValue();

                if(pivotData.containsKey(k)) {
                    List<Object[]> previousObject = pivotData.get(k);
                    previousObject.add(data);
                }else {
                    List<Object[]> newObject = new ArrayList<>();
                    newObject.add(data);
                    pivotData.put(k, newObject);
                }

            });

        }

        pivotData.forEach((k, v) -> {
            v.forEach(o -> {
                LOGGER.info("{} == {}", k, o);
            });

        });*/

    }

    @Test
    public void dailyRevenueTest() {

        LocalDate startDate = LocalDate.of(2018,02,01);
        LocalDate endDate = LocalDate.of(2018,02,28);

//        Optional<List<Object[]>> resultSet = dashboardService.retrieveRevenueByWeekRange(startDate, endDate);
//        Map<String, List<Object[]>> days = dashboardService.retrieveRevenueByWeekRange(startDate, endDate);
        Map<String, List<Object[]>> pivotData = new HashMap<>();


//        LocalDate weekStartDate = startDate.with(TemporalAdjusters.previousOrSame(WeekFields.ISO.getFirstDayOfWeek()));

        long noOfWeeks = ChronoUnit.WEEKS.between(startDate, endDate) + 1;

        int weekNo = LocalDate.now().get(WeekFields.ISO.weekOfMonth());
        LOGGER.info("{} ", weekNo);


       /* LocalDate weekEndDate = weekStartDate.plusDays(6);
        LOGGER.info("\n Monday Date {}\n Sunday Date {}", weekStartDate, weekEndDate);

        counter = -1;
        int noOfDays = 6;

        while(++counter <= noOfDays) {

            LocalDate selectDate = weekStartDate.plusDays(counter);

            days.forEach((k, v) -> {
                Object[] data = {selectDate.toString(), 0};
                amount = new BigDecimal(0);

                v.forEach(o -> {

                    if(selectDate.compareTo(ZonedDateTime.parse(o[2].toString()).toLocalDate()) == 0)
                        amount = amount.add(new BigDecimal(o[1].toString()));
                });

                data[1] = amount.doubleValue();

                if(pivotData.containsKey(k)) {
                    List<Object[]> previousObject = pivotData.get(k);
                    previousObject.add(data);
                }else {
                    List<Object[]> newObject = new ArrayList<>();
                    newObject.add(data);
                    pivotData.put(k, newObject);
                }

            });

        }*/

        pivotData.forEach((k, v) -> {
            v.forEach(o -> {
                LOGGER.info("{} == {}", k, o);
            });

        });


    }


    @Test
    public void paidApplicationsTest() {
        Optional<List<CustomApplicationDto>> customApplicationDtos
                = documentOperationService.getAllCustomApplicationForms();

        List<CustomApplicationDto> customApplicationDtoList = (customApplicationDtos.isPresent())?
                customApplicationDtos.get():new ArrayList<>();

        LOGGER.info("Total Applications count {}", customApplicationDtoList.size());

    }

    @Test
    public void duplicatePaymentInvoiceTest() {

        try {
            Optional<PaymentInvoice> paymentInvoice
                    = paymentInvoiceService.getRepository()
                    .findByBillTransactionRefOrderByCreatedDate("6ED4388E15824E45BBC4DD2EA2E585FA");

            if(paymentInvoice.isPresent()
                    && (paymentInvoice.get().getSwitchResponse() != null
                        && paymentInvoice.get().getSwitchResponse()
                    .matches("(?s).*\\b(true|successfully|responseCode:00|Success).*")))
                    LOGGER.error("Throw Exception Here!!!");


            LOGGER.info("Found {}", paymentInvoice.isPresent()?paymentInvoice.get():null);
        }catch (StackOverflowError sof) {
            LOGGER.info("Found more than 1 record {}", sof.getMessage());
        }

    }


    @Test
    public void excludeBidderFromAgentListTest() {

        try {
            List<CompanyTypeDto> companyTypeDtos = agentOperationService.retrieveCompanyTypeByDocumentCategory("Proprietor");


            LOGGER.info("Found {}", !companyTypeDtos.isEmpty()?companyTypeDtos.size():null);

        }catch (StackOverflowError sof) {
            LOGGER.info("Found more than 1 record {}", sof.getMessage());
        }

    }





}
