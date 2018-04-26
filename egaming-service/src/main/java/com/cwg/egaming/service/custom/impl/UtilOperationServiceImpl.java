package com.cwg.egaming.service.custom.impl;

import com.cwg.egaming.domain.AppUser;
import com.cwg.egaming.domain.AppUserType;
import com.cwg.egaming.domain.dto.DocumentCycleDto;
import com.cwg.egaming.domain.dto.PaymentInvoiceDto;
import com.cwg.egaming.domain.dto.PaymentMethodDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.custom.DocumentOperationService;
import com.cwg.egaming.service.custom.PolicyOperationService;
import com.cwg.egaming.service.custom.UtilOperationService;
import com.cwg.egaming.service.custom.util.MessageDigestGenerator;
import com.cwg.egaming.service.dto.CustomFormGroup;
import com.cwg.egaming.service.dto.FeeBuilderDto;
import com.cwg.egaming.service.dto.FormGroup;
import com.cwg.egaming.service.dto.retrofit.client.InterSwitchGetTranStatusResponse;
import com.cwg.egaming.service.dto.retrofit.service.InterswitchService;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;
import com.cwg.egaming.service.gen.AppUserService;
import com.cwg.egaming.service.gen.AppUserTypeService;
import com.google.gson.Gson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.*;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 5/29/17
 */
@Service
@Transactional
public class UtilOperationServiceImpl implements UtilOperationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(UtilOperationServiceImpl.class);

    //Inject the appropriate service(s)
    @Autowired AppUserService appUserService;
    @Autowired DocumentOperationService documentOperationService;
    @Autowired Gson gson;
    @Autowired private AppUserTypeService appUserTypeService;
    @Autowired private InterswitchService interswitchService;


    private static final long BASE = 7;
    private static final String DIGIT = "0123456789";

    @Override
    public CurrentAppUserDto getCurrentAppUser(CurrentAppUserDto currentAppUserDto) {
        return (currentAppUserDto != null)? currentAppUserDto :null;
    }

    @Override
    public Optional<AppUser> verifyEntityExistence(String searchValue, AppConstant.EntityType entity)
            throws ModelAlreadyExistException {
        if(searchValue == null || entity == null)
            throw new ModelAlreadyExistException("searchValue","No Search Value/Type");

        LOGGER.debug("*** Checking for Entity existence with the value {} ***", searchValue);
        switch (entity) {
            case USER_EMAIL: {
                Optional<AppUser> userOptional = appUserService.getRepository().findByEmail(searchValue);
                return userOptional;
            }
            case USER_PHONE: {
                Optional<AppUser> userOptional = appUserService.getRepository().findByPhoneNumber(searchValue);
                return userOptional;
            }
            case USER_EMAIL_OR_PHONE: {
                Optional<AppUser> userOptional = appUserService.getRepository().findByEmailOrPhoneNumber(searchValue);
                return userOptional;
            }
            default: {
                AppUser userOptional = appUserService.findByID(searchValue);
                return Optional.ofNullable(userOptional);
            }

        }

        //return Optional.empty();
    }

    @Override
    public Optional<AppUser> verifyEntityExistence(String email, String phone, AppConstant.EntityType entity)
            throws ModelAlreadyExistException {
        if(email == null || entity == null)
            throw new ModelAlreadyExistException("searchValue","No Search Value/Type");

        LOGGER.debug("*** Checking for Entity existence with the value {} or {}***", email, phone);
        switch (entity) {
            case USER_EMAIL: {
                Optional<AppUser> userOptional = appUserService.getRepository().findByEmail(email);
                return userOptional;
            }
            case USER_PHONE: {
                Optional<AppUser> userOptional = appUserService.getRepository().findByPhoneNumber(phone);
                return userOptional;
            }
            case USER_EMAIL_OR_PHONE: {
                /*Optional<AppUser> userOptional = appUserService.getRepository().findByEmail(email);
                if(userOptional.isPresent()) return userOptional;
                userOptional = appUserService.getRepository().findByPhoneNumber(phone);*/
                Optional<AppUser> userOptional = appUserService.getRepository().findByEmailOrPhoneNumber(email, phone);
                return userOptional;
            }
            default: {
                AppUser userOptional = appUserService.findByID(email);
                return Optional.ofNullable(userOptional);
            }

        }

        //return Optional.empty();
    }



    @Override
    public List<FormGroup> generateFormGroupObjectFromJson(String jsonString) {
        // convert JSON to java object format,
        // and returned as Form Arrays Object to Array List
        //https://stackoverflow.com/questions/2965747/why-do-i-get-an-unsupportedoperationexception-when-trying-to-remove-an-element-f
        return new LinkedList<>(Arrays.asList(gson.fromJson(jsonString, FormGroup[].class)));
    }

    @Override
    public String generateJsonObjectFromFormGroup(List<FormGroup> fg) {
        // convert java object to JSON format,
        // and returned as JSON formatted string
        return new Gson().toJson(fg);
    }

    @Override
    public List<CustomFormGroup> validateFormGroupEntries(List<FormGroup> fg) {
        List<CustomFormGroup> errorList = new ArrayList<>();

        if(fg == null || fg.isEmpty()) return errorList;

        fg.forEach(formGroup -> {
            formGroup.getFormControls().forEach(formControl -> {

               if(formControl.isRequired()) {
                   if(formControl.getValue() != null) {

                       String data = formControl.getValue().toString();
                       if(!data.isEmpty()) {
                            if (formControl.getFieldType().equals("email")
                                    && !data.matches("^[_A-Za-z0-9-\\\\+]+(\\\\.[_A-Za-z0-9-]+)*@[A-Za-z0-9-]+(\\\\.[A-Za-z0-9]+)*(\\\\.[A-Za-z]{2,})$"))
                                addErrorItems(formControl.getLabel() + " has Invalid Entry", formGroup, errorList);
                            else if(formControl.getFieldType().equals("mobile") && !data.matches("[0-9]?[1-9][0-9]\\d{8}"))
                                addErrorItems(formControl.getLabel() + " has Invalid Entry", formGroup, errorList);
                            else if((formControl.getFieldType().equals("currency")
                                    || (formControl.getFieldType().equals("numeric")))
                                    && !data.matches("\\d+"))
                                addErrorItems(formControl.getLabel() + " has invalid Numeric Entry "+ formControl.getValue(), formGroup, errorList);

                       }else
                           addErrorItems(formControl.getLabel() + " Cannot be empty", formGroup, errorList);
                   }else
                       addErrorItems(formControl.getLabel() + " Cannot be empty", formGroup, errorList);

               }
            });
        });

        return errorList;
    }

    @Override
    public String[] createDynamicColumns(List<CustomFormGroup> customFormGroups) {

        List<String> columnName = new ArrayList<>();

        customFormGroups.get(0)
                .getFormGroup()
                .getFormControls()
                .forEach(fc ->
            columnName.add(fc.getLabel())
        );

        return columnName.toArray(new String[columnName.size()]);
    }

    @Override
    public List<Object[]> createDynamicRecords(List<CustomFormGroup> customFormGroups) {

        List<Object[]> records = new ArrayList<>();

        customFormGroups.forEach(cfg -> {
            List<String> record = new ArrayList<>();

            cfg.getFormGroup().getFormControls().forEach(fc -> {
                record.add(""+fc.getValue());
            });

            records.add(record.toArray());
        });


        return records;
    }

    private void addErrorItems(String message, FormGroup fg, List<CustomFormGroup> cfgList) {
        cfgList.add(CustomFormGroup.builder()
                .message(message)
                .formGroup(fg)
                .build());

    }

    @Override
    public String generateReferenceNumber(int counter) {
        Random random = new Random();
        String letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String transValue = "";
        String randonGenValue = "";

        for (int i = 7; i > 0; --i) {
            transValue += letters.charAt(random.nextInt(26));
        }
        transValue += "-";
        for(int i = counter; i > 0; --i)
            randonGenValue += Math.abs(random.nextLong());

        LOGGER.info("Generated Transaction Ref {}",transValue + randonGenValue);
        return (transValue + randonGenValue);
    }

    @Override
    public String generateReferenceNumber(long preAppendCharacterCounter) {
        Random random = new Random();
        String letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String transValue = "";

        for (long i = preAppendCharacterCounter; i > 0; --i) {
            transValue += letters.charAt(random.nextInt(26));
        }
        transValue += "-" + System.nanoTime();

        LOGGER.info("Generated Form Ref Number {}",transValue);
        return transValue;
    }

    @Override
    public String generateReferenceNumber(String uuid) {
        String letterPrefix = uuid.replaceAll("-","")
                .replaceAll("\\d+",""); // Removes all - and digits
        String numberSuffix = uuid.replaceAll("\\D+",""); // Removes all non-digit

        letterPrefix = letterPrefix.length() > 3?letterPrefix.substring(0, 3):letterPrefix;
        numberSuffix = numberSuffix.length() > 11?numberSuffix.substring(0, 11):numberSuffix;

        return new StringBuffer(letterPrefix)
                .append(numberSuffix)
                .toString();
    }

    @Override
    public String generateConfirmationCode(int count) {
        Random rand = new Random();

        for(int index = 0; index < count; index++) {
            int value = rand.nextInt(10);
            LOGGER.info("New Value {}", value);
        }

        return null;
    }

    public static void main(String[] args) {
        Random rand = new Random();
        int count = 6;

        for(int index = 0; index < count; index++) {
            int value = rand.nextInt(10);
            LOGGER.info("New Value {}", value);
        }
    }

    @Override
    public String generateProductNumber(long number) {
        return encode(number).substring(5);
    }

    @Override
    public String buildSwitchResponseJson(Map<String, String> params) {
        StringBuilder toJsonStr = new StringBuilder("{\n");
        String quote = "\"";

        for (Map.Entry<String, String> map : params.entrySet()) {
            toJsonStr
                    .append(quote)
                    .append(map.getKey())
                    .append(quote)
                    .append(":")
                    .append(quote)
                    .append(map.getValue())
                    .append(quote)
                    .append(",\n");
        }
        toJsonStr.append("}");

        return toJsonStr.toString();
    }

    @Override
    public String getTranRef() {
        Random random = new Random();
        String letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        Integer n = 1000000 + random.nextInt(9999999);
        String tansValue = "";
        for(int i = 3; i > 0; --i) {
            tansValue += letters.charAt(random.nextInt(26));
        }
        tansValue += n.toString();
        LOGGER.debug(tansValue);
        return tansValue;
    }



    // This is a temporary measure. The Strategy Pattern will be applied in a later version
    @Override
    public boolean selectSwitchResponseStrategy(Optional<PaymentInvoiceDto> paymentInvoiceDto,
                                                String strippedAmount, String requestSwitch,
                                                Map<String, String> parameterMap) {
        LOGGER.info("*** [Inside Switch Strategy] Processing response from {} with response code {} ***",
                requestSwitch,
                parameterMap.get("status"));

        switch(requestSwitch.toLowerCase()) {
            case "remita": {

                // Retrieve the Remita transactionId
                String transId = parameterMap.get("rrr");
                String orderId = parameterMap.get("orderId");
                String amount = parameterMap.get("amount");
                // To care for the requery timeout issue
                String status = parameterMap.get("status");

                // Check if the transactionId was found
                transId = (transId != null)?transId:"";
                orderId = (orderId != null)?orderId:"";

                if((!transId.isEmpty() && !orderId.isEmpty())
                        && (status.equals("00") || status.equals("01"))
                        || (status.equals("021")))
                    return true;

            }

        }
        LOGGER.info("*** Payment Processor returned an unsuccessful status!***");
        return false;
    }

    // This is a temporary measure. The Strategy Pattern will be applied in a later version
    @Override
    public boolean selectSwitchResponseStrategy(Optional<PaymentInvoiceDto> paymentInvoiceDto,
                                                Optional<PaymentMethodDto> paymentMethodDto,
                                                String strippedAmount,
                                                String requestSwitch,
                                                Map<String, String> parameterMap) {

        LOGGER.info("*** [Inside Switch Strategy] Processing response from {} with response code {} ***",
                requestSwitch,
                parameterMap.get("status"));

        switch(requestSwitch.toLowerCase()) {
            case "remita": {

                // Retreive the transactionId for Remita
                String transactionId = parameterMap.get("rrr");
                String orderId = parameterMap.get("orderId");
                // To care for the requery timeout issue
                String status = parameterMap.get("status");
                String amount = parameterMap.get("amount");

                // Check if the transactionId was found
                transactionId = (transactionId != null)?transactionId:"";
                orderId = (orderId != null)?orderId:"";

                if((!transactionId.isEmpty() && !orderId.isEmpty())
                        && (status.equals("00") || status.equals("01"))
                        || (status.equals("021")))
                    return true;

            }
            case "interswitch": {

                LOGGER.debug("(Interswitch) Verifying switch payment status for {} ", requestSwitch);

                //ERROR_NO_RESPONSE
                boolean shouldCheckResponse = true;

                int MAX_RETRY = 3;
                int attempt = 0;

                InterSwitchGetTranStatusResponse interSwitchGetTranStatusResponse = null;
                while(shouldCheckResponse){

                    LOGGER.debug("*** Attempting to connect with interswitch trial {} ", attempt );
                    interSwitchGetTranStatusResponse =
                            interswitchService
                                    .getInterswitchTranStatus(paymentMethodDto.get().getClientId(),
                                            paymentInvoiceDto.get().getSwitchTransactionId(),
                                            strippedAmount,
                                            MessageDigestGenerator
                                                    .computeHash(paymentMethodDto.get().getClientId() +
                                                            paymentInvoiceDto.get().getSwitchTransactionId()
                                                            + paymentMethodDto.get().getMacKey()));

                    //if no response continue
                    if(interSwitchGetTranStatusResponse.getResponseCode()
                            .equals(InterswitchService.ERROR_NO_RESPONSE)){

                        //increase the attempt here
                        if(attempt >= MAX_RETRY){
                            LOGGER.debug("max connection attempt reached");
                            break;
                        }
                        LOGGER.debug("will retry to get the transaction status from interswitch " +
                                "as previous attempt failed");
                        attempt ++;
                        continue;
                    }
                    LOGGER.debug("response was gotten will perform a break");
                    break;

                }

                LOGGER.info("Response Description: {}\nResponse Code: {}"
                        ,interSwitchGetTranStatusResponse.getResponseDescription()
                        ,interSwitchGetTranStatusResponse.getResponseCode());


                return interSwitchGetTranStatusResponse.getResponseCode().equalsIgnoreCase("00");

            }
            case "quickteller": {

                LOGGER.debug("(QuickTeller) Verifying switch payment status for {} ", requestSwitch);

                parameterMap.forEach((key, value) ->
                        LOGGER.info("{} : {}", key, value)
                );

                // Retreive the transactionId for Quickteller
                String transactionId = parameterMap.get("customerId");
                // To care for the requery timeout issue
                String status = parameterMap.get("responseCode");
                String amount = parameterMap.get("amount");

                // Check if the transactionId was found
                transactionId = (transactionId != null)?transactionId:"";
                LOGGER.info("{} = {} \n{} = {}", transactionId, paymentInvoiceDto.get().getSwitchTransactionId(),
                                amount, strippedAmount);

                if(!transactionId.isEmpty() && (amount != null && !amount.isEmpty()))
                    if (transactionId.equals(paymentInvoiceDto.get().getSwitchTransactionId())
                            && amount.equals(strippedAmount))
                        return status.equals("00");
                    else
                        LOGGER.error("Invalid Transaction Id/Amount");
                else
                        LOGGER.error("Empty Transaction/Amount");

            }

        }
        LOGGER.info("*** Payment Processor returned an unsuccessful status!***");
        return false;
    }

    @Override
    public String buildFeeLabel(FeeBuilderDto feeBuilderDto) {
        if(feeBuilderDto == null) return "";

        if(AppConstant.FeeStrategy.FLAT.name().equalsIgnoreCase(feeBuilderDto.getStrategyName())) {
            return MessageFormat.format(feeBuilderDto.getStrategyExpression(),
                    feeBuilderDto.getActualValue().doubleValue());
        }else if(AppConstant.FeeStrategy.PERCENTAGE.name().equalsIgnoreCase(feeBuilderDto.getStrategyName())) {
            return MessageFormat.format(feeBuilderDto.getStrategyExpression(),
                    feeBuilderDto.getActualValue().longValue(),
                    feeBuilderDto.getSelectedFormLabel());
        }else if(AppConstant.FeeStrategy.PER.name().equalsIgnoreCase(feeBuilderDto.getStrategyName())) {
            return MessageFormat.format(feeBuilderDto.getStrategyExpression(),
                    feeBuilderDto.getActualValue().doubleValue(),
                    feeBuilderDto.getAdditionalValue(),
                    feeBuilderDto.getSelectedFormLabel());
        }
        return "";
    }

    @Override
    public String getHomePageUrl(String appUserTypeId) {
        AppUserType appUserType = appUserTypeService.findByID(appUserTypeId);
        return (appUserType != null)?appUserType.getHomePageUrl():"/";
    }

    @Override
    public long convertToKobo(final double amount) {
        return (long)(amount * 100);
    }

    @Override
    public List<LocalDate> getFirstAndLastDateInAMonth(LocalDate startDate, LocalDate endDate) {
        List<LocalDate> localDates = new ArrayList<>();

        // Add the startDate and EndDate
        localDates.add(startDate.withDayOfMonth(1));
        localDates.add(endDate.withDayOfMonth(endDate.lengthOfMonth()));

        return localDates;
    }

    @Override
    public String getRelationalOperatorType(String type) {
        if(type == null) return AppConstant.RelationalOperator.EQUALS.getOperatorType();
        switch(type) {
            case "gt=": return AppConstant.RelationalOperator.GREATERTHANOREQUAL.getOperatorType();
            case "lt=": return AppConstant.RelationalOperator.LESSTHANOREQUAL.getOperatorType();
            case "gt": return AppConstant.RelationalOperator.GREATERTHAN.getOperatorType();
            case "ls": return AppConstant.RelationalOperator.LESSTHAN.getOperatorType();
            case "!=": return AppConstant.RelationalOperator.NOTEQUALS.getOperatorType();
        }
        return AppConstant.RelationalOperator.EQUALS.getOperatorType();
    }

    private static String encode(long num) {
        StringBuilder sb = new StringBuilder();

        while (num > 0) {
            sb.append(DIGIT.charAt((int) (num % BASE)));
            num /= BASE;
        }

        return sb.reverse().toString();
    }

    public static String printStackTraceToString(Exception e) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        e.printStackTrace(pw);
        return sw.toString(); // stack trace as a string

    }
}
