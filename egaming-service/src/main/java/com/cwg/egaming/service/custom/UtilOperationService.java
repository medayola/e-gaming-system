package com.cwg.egaming.service.custom;

import com.cwg.egaming.domain.AppUser;
import com.cwg.egaming.domain.dto.AppUserDto;
import com.cwg.egaming.domain.dto.PaymentInvoiceDto;
import com.cwg.egaming.domain.dto.PaymentMethodDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.dto.CustomFormGroup;
import com.cwg.egaming.service.dto.FeeBuilderDto;
import com.cwg.egaming.service.dto.FormGroup;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 5/29/17
 */
public interface UtilOperationService {

    CurrentAppUserDto getCurrentAppUser(CurrentAppUserDto currentAppUserDto);

    Optional<AppUser> verifyEntityExistence(String searchValue, AppConstant.EntityType entity) throws ModelAlreadyExistException;

    Optional<AppUser> verifyEntityExistence(String email, String phoneNo, AppConstant.EntityType entity) throws ModelAlreadyExistException;

    Optional<AppUserDto> verifyContactExistence(String email, String phoneNo, AppConstant.EntityType entity) throws ModelAlreadyExistException;

    List<FormGroup> generateFormGroupObjectFromJson(final String jsonString);

    String generateJsonObjectFromFormGroup(final List<FormGroup> fg);

    List<CustomFormGroup> validateFormGroupEntries(final List<FormGroup> fg);

    String[] createDynamicColumns(List<CustomFormGroup> customFormGroups);

    List<Object[]> createDynamicRecords(List<CustomFormGroup> customFormGroups);

    String generateReferenceNumber(int counter);

    String generateReferenceNumber(long counter);

    String generateReferenceNumber(String uuid);

    String generateProductNumber(long counter);

    String getTranRef();

    String buildFeeLabel(FeeBuilderDto feeBuilderDto);

    String getHomePageUrl(String appUserTypeId);

    long convertToKobo(final double amount);

    List<LocalDate> getFirstAndLastDateInAMonth(LocalDate startDate, LocalDate endDate);

    String getRelationalOperatorType(String type);

    /**
     *
     * @param params
     * @return
     */
    String buildSwitchResponseJson(Map<String, String> params);

    /**
     *
     * @param paymentInvoiceDto
     * @param strippedAmount
     * @param requestSwitch
     * @param parameterMap
     * @return
     */
    boolean selectSwitchResponseStrategy(Optional<PaymentInvoiceDto> paymentInvoiceDto,
                                         String strippedAmount,
                                         String requestSwitch,
                                         Map<String, String> parameterMap);

    /**
     *
     * @param paymentInvoiceDto
     * @param paymentMethodDto
     * @param strippedAmount
     * @param requestSwitch
     * @param parameterMap
     * @return
     */
    boolean selectSwitchResponseStrategy(Optional<PaymentInvoiceDto> paymentInvoiceDto,
                                         Optional<PaymentMethodDto> paymentMethodDto,
                                         String strippedAmount,
                                         String requestSwitch,
                                         Map<String, String> parameterMap);


    String generateConfirmationCode(int noOfActivationBoxes);


}
