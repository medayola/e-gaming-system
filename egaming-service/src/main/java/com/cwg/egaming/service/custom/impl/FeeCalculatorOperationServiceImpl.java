package com.cwg.egaming.service.custom.impl;

import com.cwg.egaming.domain.FeeCalculator;
import com.cwg.egaming.domain.FeeCalculatorRule;
import com.cwg.egaming.domain.FeeCalculatorStrategy;
import com.cwg.egaming.domain.dto.FeeCalculatorDto;
import com.cwg.egaming.domain.dto.FeeCalculatorRuleDto;
import com.cwg.egaming.domain.dto.FeeCalculatorStrategyDto;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.custom.FeeCalculatorOperationService;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;
import com.cwg.egaming.service.exception.ModelNotFoundException;
import com.cwg.egaming.service.gen.FeeCalculatorRuleService;
import com.cwg.egaming.service.gen.FeeCalculatorService;
import com.cwg.egaming.service.gen.FeeCalculatorStrategyService;
import com.cwg.egaming.service.gen.PolicyTypeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 6/28/17
 */
@Service
public class FeeCalculatorOperationServiceImpl implements FeeCalculatorOperationService {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(FeeCalculatorOperationServiceImpl.class);

    //Inject Dependent Service(s)
    @Autowired
    private FeeCalculatorStrategyService feeCalculatorStrategyService;
    @Autowired
    private FeeCalculatorRuleService feeCalculatorRuleService;
    @Autowired
    private FeeCalculatorService feeCalculatorService;
    @Autowired
    private PolicyTypeService policyTypeService;


    @Override
    public Optional<FeeCalculatorStrategyDto> createFeeCalculatorStrategy(
            Optional<FeeCalculatorStrategyDto> feeCalculatorStrategyDto, CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException {
        if(!feeCalculatorStrategyDto.isPresent())
            throw new ModelAlreadyExistException("", "Invalid Settlement Strategy was selected!");

        FeeCalculatorStrategy feeCalculatorStrategy = FeeCalculatorStrategy.builder()
                .name(feeCalculatorStrategyDto.get().getName())
                .description(feeCalculatorStrategyDto.get().getDescription())
                .feeExpression(feeCalculatorStrategyDto.get().getFeeExpression())
                .feeLabel(feeCalculatorStrategyDto.get().getFeeLabel())
                .extraField(feeCalculatorStrategyDto.get().isExtraField())
                .selectForm(feeCalculatorStrategyDto.get().isSelectForm())
                .build();

        LOGGER.info("***** About Saving Fee Calculator Strategy Details ******");
        FeeCalculatorStrategy fcs = null;
        try {
            fcs = feeCalculatorStrategyService.saveNew(feeCalculatorStrategy, currentAppUserDto);
        } catch (Exception e) {
            LOGGER.error("Could not create Fee Calculator Strategy: {}",e.getMessage());
            throw new ModelAlreadyExistException("","Sorry We could create the Settlement Strategy at this time!");
        }
        LOGGER.info("*** Finished Saving Fee Calculator Strategy Details ***");
        return (fcs != null)?Optional.of(feeCalculatorStrategyService.entity2DTO(fcs)):Optional.empty();
    }

    @Override
    public Optional<List<FeeCalculatorStrategyDto>> searchForFeeCalculatorStrategy(String searchValue) {
        Optional<List<FeeCalculatorStrategy>> feeCalculatorStrategyList = feeCalculatorStrategyService.getRepository()
                .searchForEntityList(searchValue);

        return (!feeCalculatorStrategyList.isPresent() || feeCalculatorStrategyList.get().isEmpty())?Optional.empty():
                Optional.of((List<FeeCalculatorStrategyDto>) feeCalculatorStrategyService.entities2DTOs(
                        feeCalculatorStrategyList.get()));
    }

    @Override
    public Optional<FeeCalculatorStrategyDto> updateFeeCalculatorStrategy(
            Optional<FeeCalculatorStrategyDto> feeCalculatorStrategyDto,  CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException {
        if(!feeCalculatorStrategyDto.isPresent())
            throw new ModelAlreadyExistException("", "Invalid Settlement Strategy was selected!");

        FeeCalculatorStrategy updatedFeeCalculatorStrategy =
                feeCalculatorStrategyService.dto2Entity(feeCalculatorStrategyDto.get());
        updatedFeeCalculatorStrategy.setName(feeCalculatorStrategyDto.get().getName());
        updatedFeeCalculatorStrategy.setDescription(feeCalculatorStrategyDto.get().getDescription());
        updatedFeeCalculatorStrategy.setFeeExpression(feeCalculatorStrategyDto.get().getFeeExpression());
        updatedFeeCalculatorStrategy.setFeeLabel(feeCalculatorStrategyDto.get().getFeeLabel());
        updatedFeeCalculatorStrategy.setExtraField(feeCalculatorStrategyDto.get().isExtraField());
        updatedFeeCalculatorStrategy.setSelectForm(feeCalculatorStrategyDto.get().isSelectForm());

        LOGGER.info("***** About Updating Settlement Strategy Details ******");
        FeeCalculatorStrategy ss = null;
        try {
            ss = feeCalculatorStrategyService.saveUpdate(updatedFeeCalculatorStrategy, currentAppUserDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
        LOGGER.info("*** Finished Updating Settlement StrategyDetails ***");
        return (ss != null)?Optional.of(feeCalculatorStrategyService.entity2DTO(ss)):Optional.empty();
    }

    @Override
    public Optional<FeeCalculatorStrategyDto> retrieveOneFeeCalculatorStrategy(String feeCalculatorId) {
        if(feeCalculatorId == null) return Optional.empty();

        LOGGER.info("*** Retrieving Fee Calculator Strategy ***");
        FeeCalculatorStrategy foundFeeCalculatorStrategy = feeCalculatorStrategyService.findByID(feeCalculatorId);
        LOGGER.info("*** Finished Retrieving Fee Calculator Strategy ***");

        return (foundFeeCalculatorStrategy == null)? Optional.empty():
        Optional.of(feeCalculatorStrategyService.entity2DTO(foundFeeCalculatorStrategy));
    }

    @Override
    public Optional<List<FeeCalculatorStrategyDto>> retrieveAllFeeCalculatorStrategy() {
        LOGGER.info("*** Retrieving Fee Calculator Strategy (ies) ***");
        List<FeeCalculatorStrategy> feeCalculatorStrategyList = feeCalculatorStrategyService.findAll();
        LOGGER.info("*** Finished Retrieving Fee Calculator Strategy (ies) {} ***", feeCalculatorStrategyList.size());

        if(feeCalculatorStrategyList.isEmpty()) return Optional.empty();
        return Optional.of((List<FeeCalculatorStrategyDto>)feeCalculatorStrategyService
                .entities2DTOs(feeCalculatorStrategyList));
    }

    @Override
    public Optional<FeeCalculatorStrategyDto> deleteFeeCalculatorStrategy(
            Optional<FeeCalculatorStrategyDto> feeCalculatorStrategyDto)
            throws ModelNotFoundException {
        if(!feeCalculatorStrategyDto.isPresent()) throw new ModelNotFoundException("","Invalid Strategy!");

        FeeCalculatorStrategy feeCalculatorStrategy = feeCalculatorStrategyService
                .dto2Entity(feeCalculatorStrategyDto.get());
        LOGGER.info("**** About Deleting Chosen Fee Calculator Strategy ****");
        FeeCalculatorStrategy deletedStrategy = feeCalculatorStrategyService.delete(feeCalculatorStrategy);
        LOGGER.info("**** Completed Deleting the Chosen Fee Calculator Strategy ****");

        return (deletedStrategy == null)?Optional.of(feeCalculatorStrategyService.entity2DTO(feeCalculatorStrategy)):
            Optional.empty();
    }

    @Override
    public Optional<List<FeeCalculatorRuleDto>> retrieveAllFeeCalculatorRule() {
        List<FeeCalculatorRule> feeCalculatorRuleList = feeCalculatorRuleService.findAll();

        if(feeCalculatorRuleList.isEmpty()) return Optional.empty();

        // CONVERT ENTITIES To DTO
        List<FeeCalculatorRuleDto> feeCalculatorRuleDtos =
                (List<FeeCalculatorRuleDto>) feeCalculatorRuleService.entities2DTOs(feeCalculatorRuleList);

        return Optional.of(feeCalculatorRuleDtos);
    }

    @Override
    public Optional<FeeCalculatorRuleDto> retrieveFeeCalculatorRuleById(String ruleId) {
        FeeCalculatorRule feeCalculatorRule = feeCalculatorRuleService.findByID(ruleId);
        if(feeCalculatorRule == null) return Optional.empty();
        return Optional.of(feeCalculatorRuleService.entity2DTO(feeCalculatorRule));
    }

    @Override
    public Optional<List<FeeCalculatorRuleDto>> retrieveFeeCalculatorRuleByPolicyType(String policyTypeId) {
        Optional<List<FeeCalculatorRule>> feeCalculatorRules = feeCalculatorRuleService
                .getRepository().findByPolicyType_Id(policyTypeId);
        if(!feeCalculatorRules.isPresent() || feeCalculatorRules.get().isEmpty()) return Optional.empty();

        return Optional.of((List<FeeCalculatorRuleDto>)feeCalculatorRuleService.entities2DTOs(feeCalculatorRules.get()));
    }

    @Override
    public Optional<List<FeeCalculatorRuleDto>> searchForFeeCalculatorRule(String searchValue) {
        Optional<List<FeeCalculatorRule>> feeCalculatorRuleList = feeCalculatorRuleService.getRepository()
                .searchForEntityList(searchValue);

        return (!feeCalculatorRuleList.isPresent() || feeCalculatorRuleList.get().isEmpty())?Optional.empty():
                Optional.of((List<FeeCalculatorRuleDto>) feeCalculatorRuleService.entities2DTOs(
                        feeCalculatorRuleList.get()));
    }

    @Override
    public Optional<FeeCalculatorRuleDto> createFeeCalculatorRule(Optional<FeeCalculatorRuleDto> feeCalculatorRuleDto,
                                                              CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException {
        if(!feeCalculatorRuleDto.isPresent()) return Optional.empty();

        FeeCalculatorRule feeCalculatorRule = FeeCalculatorRule.builder()
                .ruleName(feeCalculatorRuleDto.get().getRuleName())
                .ruleExpression(feeCalculatorRuleDto.get().getRuleExpression())
                .ruleOutcome(feeCalculatorRuleDto.get().getRuleOutcome())
                .rulePriority(feeCalculatorRuleDto.get().getRulePriority())
                .ruleNamespace(feeCalculatorRuleDto.get().getRuleNamespace())
                .ruleDescription(feeCalculatorRuleDto.get().getRuleDescription())
                .formLabel(feeCalculatorRuleDto.get().getFormLabel())
                .policyType(policyTypeService.findByID(feeCalculatorRuleDto.get().getPolicyTypeId()))
                .build();
        try {
            LOGGER.info("*** About Saving Fee Calculator Rule Details Type Details ***");
            feeCalculatorRule = feeCalculatorRuleService.saveNew(feeCalculatorRule, currentAppUserDto);
            LOGGER.info("*** Finished Saving Fee Calculator Rule Details ***");
            return Optional.of(feeCalculatorRuleService.entity2DTO(feeCalculatorRule));
        } catch (Exception e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    @Override
    public Optional<FeeCalculatorRuleDto> modifyFeeCalculatorRule(Optional<FeeCalculatorRuleDto> feeCalculatorRuleDto,
                                                        CurrentAppUserDto currentAppUserDto)
            throws ModelNotFoundException {
        if(!feeCalculatorRuleDto.isPresent()) return Optional.empty();

        FeeCalculatorRule updatedFeeCalculatorRule = feeCalculatorRuleService.dto2Entity(feeCalculatorRuleDto.get());
        updatedFeeCalculatorRule.setRuleName(feeCalculatorRuleDto.get().getRuleName());
        updatedFeeCalculatorRule.setRuleExpression(feeCalculatorRuleDto.get().getRuleExpression());
        updatedFeeCalculatorRule.setRuleOutcome(feeCalculatorRuleDto.get().getRuleOutcome());
        updatedFeeCalculatorRule.setRulePriority(feeCalculatorRuleDto.get().getRulePriority());
        updatedFeeCalculatorRule.setRuleNamespace(feeCalculatorRuleDto.get().getRuleNamespace());
        updatedFeeCalculatorRule.setRuleDescription(feeCalculatorRuleDto.get().getRuleDescription());
        updatedFeeCalculatorRule.setFormLabel(feeCalculatorRuleDto.get().getFormLabel());
        updatedFeeCalculatorRule.setPolicyType(policyTypeService.findByID(feeCalculatorRuleDto.get().getPolicyTypeId()));

        try {
            LOGGER.info("*** About Saving Updated Fee Calculator Rule Details***");
            updatedFeeCalculatorRule = feeCalculatorRuleService.saveUpdate(updatedFeeCalculatorRule, currentAppUserDto);
            LOGGER.info("*** Finished SavingFee Calculator Rule Details ***");
            return Optional.of(feeCalculatorRuleService.entity2DTO(updatedFeeCalculatorRule));
        } catch (Exception e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    @Override
    public Optional<FeeCalculatorRuleDto> deleteFeeCalculatorRule(Optional<FeeCalculatorRuleDto> feeCalculatorRuleDto)
            throws ModelNotFoundException {
        if(feeCalculatorRuleDto == null)
            throw new ModelNotFoundException("", "No Such Attachment  Found");

        FeeCalculatorRule feeCalculatorRule = feeCalculatorRuleService.dto2Entity(feeCalculatorRuleDto.get());
        feeCalculatorRule = feeCalculatorRuleService.delete(feeCalculatorRule);
        LOGGER.info("**** Completed Deleting the feeCalculatorRule****");

        return (feeCalculatorRule == null)? Optional.of(feeCalculatorRuleService.entity2DTO(feeCalculatorRule))
                :Optional.empty();
    }

    @Override
    public Optional<List<FeeCalculatorDto>> retrieveFeeCalculatorByRuleId(String ruleId) {
        Optional<List<FeeCalculator>> feeCalculators = feeCalculatorService
                .getRepository().findByFeeCalculatorRule_Id(ruleId);
        if(!feeCalculators.isPresent() || feeCalculators.get().isEmpty()) return Optional.empty();

        return Optional.of((List<FeeCalculatorDto>)feeCalculatorService.entities2DTOs(feeCalculators.get()));
    }

    @Override
    public Optional<List<FeeCalculatorDto>> retrieveFeeCalculatorByDocumentType(String documentTypeId) {
        //Perform documentTypeId null validation
        if(documentTypeId == null) return Optional.empty();

        List<FeeCalculator> feeCalculatorDtos = new ArrayList<>();

        //Retrieve the FeeCalculatorRule tied to documentType
        LOGGER.debug("*** Retrieving Rule(s) set for Document Type {} ***", documentTypeId);
        Optional<List<FeeCalculatorRuleDto>> ruleDtoList = retrieveFeeCalculatorRuleByPolicyType(documentTypeId);
        LOGGER.debug("Retrieved Rule(s) found {}",ruleDtoList.isPresent()?"No record":ruleDtoList.get().size());

        //Iterate through the FeeCalculatorRule
        ruleDtoList.get().stream().forEach(ruleDto -> {
            Optional<List<FeeCalculator>> feeCalculators = feeCalculatorService
                    .getRepository().findByFeeCalculatorRule_Id(ruleDto.getId());

            // Add the retrieved list if found
            if(feeCalculators.isPresent() || !feeCalculators.get().isEmpty())
                feeCalculatorDtos.addAll(feeCalculators.get());
        });

        return Optional.of((List<FeeCalculatorDto>)feeCalculatorService.entities2DTOs(feeCalculatorDtos));
    }

    @Override
    public Optional<FeeCalculatorDto> addFee(Optional<FeeCalculatorDto> feeCalculatorDto,
                                             CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException {
        if(!feeCalculatorDto.isPresent()) return Optional.empty();

        // Check whether The additional field value was supplied
        long additionalValue = (feeCalculatorDto.get().getAdditionalValue() == null)?0l
                :feeCalculatorDto.get().getAdditionalValue().longValue();

        FeeCalculator feeCalculator = FeeCalculator.builder()
                .label(feeCalculatorDto.get().getLabel())
                .value(feeCalculatorDto.get().getValue())
                .additionalValue(additionalValue)
                .formFieldLabel(feeCalculatorDto.get().getFormFieldLabel())
                .feeCalculatorRule(feeCalculatorRuleService.findByID(feeCalculatorDto.get().getFeeCalculatorRuleId()))
                .feeCalculatorStrategy(feeCalculatorStrategyService.findByID(feeCalculatorDto.get()
                        .getFeeCalculatorStrategyId()))
                .build();
        try {
            LOGGER.info("*** About Saving Fee Details Type Details ***");
            feeCalculator = feeCalculatorService.saveNew(feeCalculator, currentAppUserDto);
            LOGGER.info("*** Finished Saving Fee Details ***");
            return Optional.of(feeCalculatorService.entity2DTO(feeCalculator));
        } catch (Exception e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    @Override
    public Optional<FeeCalculatorDto> modifyFee(Optional<FeeCalculatorDto> feeCalculatorDto,
                                                CurrentAppUserDto currentAppUserDto) throws ModelNotFoundException {
        if(!feeCalculatorDto.isPresent()) return Optional.empty();

        // Check whether The additional field value was supplied
        long additionalValue = (feeCalculatorDto.get().getAdditionalValue() == null)?0l
                :feeCalculatorDto.get().getAdditionalValue().longValue();
        FeeCalculator updatedFeeCalculator = feeCalculatorService.dto2Entity(feeCalculatorDto.get());
        updatedFeeCalculator.setLabel(feeCalculatorDto.get().getLabel());
        updatedFeeCalculator.setValue(feeCalculatorDto.get().getValue());
        updatedFeeCalculator.setAdditionalValue(additionalValue);
        updatedFeeCalculator.setFormFieldLabel(feeCalculatorDto.get().getFormFieldLabel());
        updatedFeeCalculator.setFeeCalculatorRule(feeCalculatorRuleService.findByID(feeCalculatorDto.get()
                .getFeeCalculatorRuleId()));
        updatedFeeCalculator.setFeeCalculatorStrategy(feeCalculatorStrategyService.findByID(feeCalculatorDto.get()
                .getFeeCalculatorStrategyId()));
        try {
            LOGGER.info("*** About Saving Updated Fee Details***");
            updatedFeeCalculator = feeCalculatorService.saveUpdate(updatedFeeCalculator, currentAppUserDto);
            LOGGER.info("*** Finished Updating Fee Details ***");
            return Optional.of(feeCalculatorService.entity2DTO(updatedFeeCalculator));
        } catch (Exception e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    @Override
    public Optional<FeeCalculatorDto> deleteFee(Optional<FeeCalculatorDto> feeCalculatorDto)
            throws ModelNotFoundException {
        if(feeCalculatorDto == null)
            throw new ModelNotFoundException("", "No Fee Found");

        FeeCalculator feeCalculator = feeCalculatorService.dto2Entity(feeCalculatorDto.get());
        feeCalculator = feeCalculatorService.delete(feeCalculator);
        LOGGER.info("**** Completed Deleting the Fee ****");

        return (feeCalculator == null)? feeCalculatorDto:Optional.empty();
    }
}
