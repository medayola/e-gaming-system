package com.cwg.egaming.service.custom.impl;

import com.cwg.egaming.domain.*;
import com.cwg.egaming.domain.dto.ApplicationFormDto;
import com.cwg.egaming.domain.dto.BeneficiarySettlementSchemeDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.custom.DocumentOperationService;
import com.cwg.egaming.service.custom.SettlementAndSplittingOperationService;
import com.cwg.egaming.service.custom.strategy.SplittingStrategyManager;
import com.cwg.egaming.service.dto.PayeeDto;
import com.cwg.egaming.service.exception.InvalidAmountSplittingException;
import com.cwg.egaming.service.gen.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 10/18/17
 */
@Service
public class SettlementAndSplittingOperationServiceImpl implements SettlementAndSplittingOperationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(SettlementAndSplittingOperationServiceImpl.class);

    @Autowired private SplittingStrategyManager splittingStrategyManager;
    @Autowired private SettlementSchemeService settlementSvrService;
    @Autowired private BeneficiarySettlementSchemeService beneficiarySettlementSrvService;
    @Autowired private BeneficiarySettlementService beneficiarySettlementService;
    @Autowired private SettlementStatusService settlementStatusService;
    @Autowired private SettlementSchemeRevenueTypeService settlementRegisterService;
    @Autowired private DocumentOperationService documentOperationService;


    private List<BeneficiarySettlementScheme> beneficiarySettlementServiceList;

    @Override
    public double computeSettlementAllocationValue(List<BeneficiarySettlementSchemeDto> settlementServiceList,
                                                   String strategyType) {
        double totalValue = 0;

        switch(strategyType){
            case AppConstant.SettlementStrategy.PERCENTAGE: {
                for(BeneficiarySettlementSchemeDto bs : settlementServiceList) {
                    if(bs.getBeneficiarySettlementSchemeStatusId().equals(
                            AppConstant.BeneficiaryStatus.ACTIVATED))
                        totalValue += bs.getSettlementRatio().doubleValue();
                }

                totalValue = 100 - totalValue;
                LOGGER.info("*** {}% left", totalValue);
            }break;
            case AppConstant.SettlementStrategy.FLAT_RATE: {
                for(BeneficiarySettlementSchemeDto bs : settlementServiceList)
                    if(bs.getBeneficiarySettlementSchemeStatusId().equals(
                            AppConstant.BeneficiaryStatus.ACTIVATED))
                        totalValue += bs.getSettlementAmount().doubleValue();

                totalValue = (totalValue == 0)?1:totalValue;
                LOGGER.info("*** {} Total allocated value", totalValue);
            }break;
        }

        return totalValue;
    }

    @Override
    public List<PayeeDto> performSplit(BigDecimal rate, String transactionId,
                                       AppConstant.SettlementOptions options, CurrentAppUserDto currentAppUserDto) {

        if(rate == null || transactionId == null) {
            LOGGER.info("Splitting failed for the transaction {}", transactionId);
            return null;
        }

        // Get the Revenue Source for the Scheme
        Optional<SettlementSchemeRevenueType> revenueType = getRevenueType(transactionId);

        LOGGER.info("*** Fetching all registered settlement service");
        if(!revenueType.isPresent()) return null;
        LOGGER.info("*** Getting the registered settlement service");
        Optional<SettlementScheme> settlementService
                = settlementSvrService.getRepository().findBySettlementSchemeRevenueType_Id(revenueType.get().getId());

        if(!settlementService.isPresent()) return null;
        //Perform Split here
        switch (options) {
            case SPLIT_ONLY:
                return splitBeneficiaryRevenue(rate, settlementService.get().getId());
            case SPLIT_AND_SETTLE:
                splitAndAllocateBeneficiaryRevenue(rate, settlementService.get().getId(), transactionId, currentAppUserDto);
        }
        return null;
    }

    /*@Override
    public void performSplit(BigDecimal rate, String transactionId, CurrentAppUserDto currentAppUserDto) {

        if(rate == null || transactionId == null) {
            LOGGER.info("Splitting failed for the transaction {}", transactionId);
            return;
        }

        // Get the Revenue Source for the Scheme
        Optional<SettlementSchemeRevenueType> revenueType = getRevenueType(transactionId);

        LOGGER.info("*** Fetching all registered settlement service");
        //List<SettlementScheme> settlementServiceList = settlementSvrService.findAll();
//        if(settlementServiceList.isEmpty()) return;
        if(!revenueType.isPresent()) return;
        LOGGER.info("*** Get the default registered settlement service");
//        SettlementScheme settlementService = settlementServiceList.get(0);
        Optional<SettlementScheme> settlementService
                = settlementSvrService.getRepository().findBySettlementSchemeRevenueType_Id(revenueType.get().getId());

        if(!settlementService.isPresent()) return;
        //Perform Split here
        splitAndAllocateBeneficiaryRevenue(rate, settlementService.get().getId(), transactionId, currentAppUserDto);
    }*/

    @Async
    @Override
    public void splitAndAllocateBeneficiaryRevenue(BigDecimal amount,
                                                   String settlementServiceId,
                                                   String transReference,
                                                   CurrentAppUserDto currentAppUserDto) {

        if(amount == null || settlementServiceId == null || settlementServiceId.isEmpty()) {
            LOGGER.info("*** Invalid Split Request, amount: {} - settlement service id: {}***",
                    amount, settlementServiceId);
            // Provide a hook for emailing the error to the registered
            return;
        }

        // Fetch the registered settlement service
        SettlementScheme settlementService = settlementSvrService.findByID(settlementServiceId);

        if(settlementService == null) {
            LOGGER.info("*** Invalid Settlement Service Id: {} ***", settlementServiceId);
            // Get a hook for emailing the error to the registered
            return;
        }

        try {
            List<PayeeDto> payeeDtos = splittingStrategyManager.splitFunds(
                    settlementService.getSettlementStrategy().getId(),
                    buildPayeeDto(settlementService.getId()),
                    amount);

            // Save the splitted and distributed funds
            saveSettlementDetails(payeeDtos, transReference, currentAppUserDto);

        } catch (InvalidAmountSplittingException e) {
            e.printStackTrace();
        }


    }

    @Async
    @Override
    public void allocateBeneficiaryRevenue(List<PayeeDto> payeeDtos, String transRef,
                                           CurrentAppUserDto currentAppUserDto) {
        if(!Optional.ofNullable(payeeDtos).isPresent() || payeeDtos.isEmpty() ||
                !Optional.ofNullable(transRef).isPresent()) return;

        // Save the splitted and distributed funds
        saveSettlementDetails(payeeDtos, transRef, currentAppUserDto);
    }

    private List<PayeeDto> splitBeneficiaryRevenue(BigDecimal amount, String settlementServiceId) {

        if(amount == null || settlementServiceId == null || settlementServiceId.isEmpty()) {
            LOGGER.info("*** Invalid Split Request, amount: {} - settlement service id: {}***",
                    amount, settlementServiceId);
            // Provide a hook for emailing the error to the registered
            return null;
        }

        // Fetch the registered settlement service
        SettlementScheme settlementService = settlementSvrService.findByID(settlementServiceId);

        if(settlementService == null) {
            LOGGER.info("*** Invalid Settlement Service Id: {} ***", settlementServiceId);
            // Get a hook for emailing the error to the registered
            return null;
        }

        List<PayeeDto> payeeDtos = new ArrayList<>();
        try {
            payeeDtos = splittingStrategyManager.splitFunds(
                    settlementService.getSettlementStrategy().getId(),
                    buildPayeeDto(settlementService.getId()),
                    amount);

        } catch (InvalidAmountSplittingException e) {
            e.printStackTrace();
        }

        return payeeDtos;
    }


    private void saveSettlementDetails(List<PayeeDto> payeeDtos, String transRef, CurrentAppUserDto currentAppUserDto) {

        // Create the beneficiarySettlementList Object
        List<BeneficiarySettlement> beneficiarySettlementList =
                new ArrayList<>();

        // Fetch the Settlement Status Object
        SettlementStatus settlementStatus = settlementStatusService.findByID(AppConstant.SettlementStatus.OPEN);

        // Build the Beneficiary Settlement List
        for(PayeeDto payeeDto: payeeDtos) {
            BeneficiarySettlement bs = BeneficiarySettlement.builder()
                    .beneficiary(getBeneficiary(payeeDto.getId()))
                    .settlementAmount(payeeDto.getActualShareAmount())
                    .settlementBy("SYSTEM")
                    .settlementDate(ZonedDateTime.now())
                    .description(payeeDto.getPayeeName() + " Receives a share of " + payeeDto.getActualShareAmount())
                    .settlementStatus(settlementStatus)
                    .transactionReference(transRef)
                    .build();

            logBeneficarySplitDetails(payeeDto.getPayeeName(), payeeDto.getActualShareAmount());

            beneficiarySettlementList.add(bs);
        }

        try {
            beneficiarySettlementService.saveNew(beneficiarySettlementList, currentAppUserDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Optional<SettlementSchemeRevenueType> getRevenueType(String transactionId) {
        // Retrieve the DocumentType associated with transaction
        Optional<ApplicationFormDto> applicationFormDto
                = documentOperationService.getApplicationForm(transactionId);

        if(!applicationFormDto.isPresent()) return Optional.empty();

        return settlementRegisterService.
                getRepository()
                .findByRevenueId(applicationFormDto.get().getPolicyTypeId());
    }

    private void logBeneficarySplitDetails(String payeeName, BigDecimal actualShareAmount) {
        LOGGER.info("\n******************************************************************\n" +
                        "{} receives share of {} \n" +
                        "**********************************************************************\n"
                , payeeName, AppConstant.decimalFormat.format(actualShareAmount));
    }

    private Beneficiary getBeneficiary(String id) {

        for(BeneficiarySettlementScheme bss : beneficiarySettlementServiceList)
            if(bss.getId().equals(id))
                return bss.getBeneficiary();

        return null;
    }

    private List<PayeeDto> buildPayeeDto(String serviceId) {
        // Create a list of PayeeDto Object
        List<PayeeDto> payeeDtos = new ArrayList<>();

        // Fetch the valid Beneficiary Setup for the given service
        Optional<List<BeneficiarySettlementScheme>> beneficiarySettlementServiceOptional =
                beneficiarySettlementSrvService.getRepository()
                        .findBySettlementServiceAndBeneficiaryStatus(serviceId,
                                AppConstant.BeneficiaryStatus.ACTIVATED);

        beneficiarySettlementServiceList = beneficiarySettlementServiceOptional.get();
        LOGGER.info("*** Got a total of {} beneficiary(ies) setup ***",
                beneficiarySettlementServiceList.size());

        for(BeneficiarySettlementScheme bss : beneficiarySettlementServiceList){
            // Build the PayeeDto
            PayeeDto payeeDto = PayeeDto.builder()
                    .id(bss.getId())
                    .payeeName(bss.getBeneficiary().getName())
                    .payeeType(bss.getBeneficiaryType().getId())
                    .expectedShareAmount(bss.getSettlementAmount())
                    .ratioValue(bss.getSettlementRatio().doubleValue())
                    .build();

            payeeDtos.add(payeeDto);
        }

        return payeeDtos;
    }
}
