package com.cwg.egaming.service.custom.impl;

import com.cwg.egaming.domain.*;
import com.cwg.egaming.domain.dto.*;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.custom.PayeeSharingFormulaOperationService;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;
import com.cwg.egaming.service.exception.ModelNotFoundException;
import com.cwg.egaming.service.gen.*;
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
public class PayeeSharingFormulaOperationServiceImpl implements PayeeSharingFormulaOperationService {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(PayeeSharingFormulaOperationServiceImpl.class);

    //Inject Dependent Service(s)
    private SettlementStrategyService settlementStrategyService;
    private SettlementSchemeService settlementSchemeService;
    private BeneficiaryTypeService beneficiaryTypeService;
    private BeneficiaryService beneficiaryService;
    private BeneficiarySettlementSchemeService beneficiarySchemeService;
    private BeneficiarySettlementSchemeStatusService schemeStatusService;
    private BankService bankService;
    private SettlementSchemeRevenueTypeService schemeRevenueTypeService;

    @Autowired
    public PayeeSharingFormulaOperationServiceImpl(SettlementStrategyService settlementStrategyService,
                                                   SettlementSchemeService settlementSchemeService,
                                                   BeneficiaryTypeService beneficiaryTypeService,
                                                   BeneficiaryService beneficiaryService,
                                                   BeneficiarySettlementSchemeService beneficiarySchemeService,
                                                   BeneficiarySettlementSchemeStatusService schemeStatusService,
                                                   BankService bankService,
                                                   SettlementSchemeRevenueTypeService schemeRevenueTypeService) {

        this.settlementStrategyService = settlementStrategyService;
        this.settlementSchemeService = settlementSchemeService;
        this.beneficiaryTypeService = beneficiaryTypeService;
        this.beneficiaryService = beneficiaryService;
        this.beneficiarySchemeService = beneficiarySchemeService;
        this.schemeStatusService = schemeStatusService;
        this.bankService = bankService;
        this.schemeRevenueTypeService = schemeRevenueTypeService;
    }

    @Override
    public Optional<SettlementStrategyDto> createSettlementStrategy(Optional<SettlementStrategyDto> settlementStrategyDto,
                                                                    CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException {
        if(!settlementStrategyDto.isPresent()) throw new ModelAlreadyExistException("", "Invalid Settlement Strategy was selected!");

        SettlementStrategy settlementStrategy = SettlementStrategy.builder()
                .name(settlementStrategyDto.get().getName())
                .description(settlementStrategyDto.get().getDescription())
                .build();


        LOGGER.info("***** About Saving Settlement Strategy Details ******");
        SettlementStrategy ss = null;
        try {
            ss = settlementStrategyService.saveNew(settlementStrategy, currentAppUserDto);
        } catch (Exception e) {
            LOGGER.error("Could not create Settlement Strategy: {}",e.getMessage());
            throw new ModelAlreadyExistException("","Sorry We could create the Settlement Strategy at this time!");
        }
        LOGGER.info("*** Finished Saving Settlement StrategyDetails ***");

        return (ss != null)?Optional.of(settlementStrategyService.entity2DTO(ss)):Optional.empty();
    }

    @Override
    public Optional<SettlementStrategyDto> updateSettlementStrategy(Optional<SettlementStrategyDto> settlementStrategyDto,
                                                                    CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException {
        if(!settlementStrategyDto.isPresent()) throw new ModelAlreadyExistException("", "Invalid Settlement Strategy was selected!");

        SettlementStrategy updatedSettlementStrategy = settlementStrategyService.dto2Entity(settlementStrategyDto.get());
        updatedSettlementStrategy.setName(settlementStrategyDto.get().getName());
        updatedSettlementStrategy.setDescription(settlementStrategyDto.get().getDescription());


        LOGGER.info("***** About Updating Settlement Strategy Details ******");
        SettlementStrategy ss = null;
        try {
            ss = settlementStrategyService.saveUpdate(updatedSettlementStrategy, currentAppUserDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
        LOGGER.info("*** Finished Updating Settlement StrategyDetails ***");

        return (ss != null)?Optional.of(settlementStrategyService.entity2DTO(ss)):Optional.empty();
    }

    @Override
    public Optional<SettlementStrategyDto> retrieveOneSettlementStrategy(String settlementId) {

        if(settlementId == null) return Optional.empty();

        LOGGER.info("*** Retrieving Strategy ***");
        SettlementStrategy foundSettlementStrategy = settlementStrategyService.findByID(settlementId);
        LOGGER.info("*** Finished Retrieving Strategy ***");

        return (foundSettlementStrategy == null)? Optional.empty():
        Optional.of(settlementStrategyService.entity2DTO(foundSettlementStrategy));
    }

    @Override
    public Optional<List<SettlementStrategyDto>> retrieveAllSettlementStrategy() {

        LOGGER.info("*** Retrieving Strategy (ies) ***");
        List<SettlementStrategy> settlementStrategyList = settlementStrategyService.findAll();
        LOGGER.info("*** Finished Retrieving Strategy (ies) {} ***", settlementStrategyList.size());

        if(settlementStrategyList.isEmpty()) return Optional.empty();

        return Optional.of((List<SettlementStrategyDto>)settlementStrategyService.entities2DTOs(settlementStrategyList));
    }

    @Override
    public Optional<SettlementStrategyDto> deleteSettlementStrategy(Optional<SettlementStrategyDto> settlementStrategyDto)
            throws ModelNotFoundException {

        if(!settlementStrategyDto.isPresent()) throw new ModelNotFoundException("","Invalid Strategy!");

        SettlementStrategy settlementStrategy = settlementStrategyService.dto2Entity(settlementStrategyDto.get());

        LOGGER.info("**** About Deleting Chosen Settlement Strategy ****");
        SettlementStrategy deletedStrategy = settlementStrategyService.delete(settlementStrategy);
        LOGGER.info("**** Completed Deleting the Chosen Settlement Strategy ****");

        return (deletedStrategy == null)?Optional.of(settlementStrategyService.entity2DTO(settlementStrategy)):
            Optional.empty();
    }

    @Override
    public Optional<BeneficiaryDto> createBeneficiary(Optional<BeneficiaryDto> beneficiaryDto, CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException {

            if(!beneficiaryDto.isPresent() || beneficiaryDto.get().getBankId() == null)
                throw new ModelAlreadyExistException("", "Invalid Beneficiary was selected!");

            LOGGER.info("trying to fetch the bank :{}"+ beneficiaryDto.get().getBankId());
            LOGGER.info("trying to fetch the bank :{}"+ beneficiaryDto.get().getAccountNumber());
            Beneficiary beneficiary = Beneficiary.builder()
                    .name(beneficiaryDto.get().getName())
                    .bank(bankService.findByID(beneficiaryDto.get().getBankId()))
                    .accountNumber(beneficiaryDto.get().getAccountNumber())
                    .bvn(beneficiaryDto.get().getBvn())
                    .build();


            LOGGER.info("***** About Saving Beneficiary Details ******");
            Beneficiary b = null;
            try {
                b = beneficiaryService.saveNew(beneficiary, currentAppUserDto);
            } catch (Exception e) {
                e.printStackTrace();
            }
            LOGGER.info("*** Finished Saving Beneficiary  Details ***");

            return (b != null)?Optional.of(beneficiaryService.entity2DTO(b)):Optional.empty();
        }



    @Override
    public Optional<BeneficiaryDto> updateBeneficiary(Optional<BeneficiaryDto> beneficiaryDto, CurrentAppUserDto currentAppUserDto) throws ModelAlreadyExistException {

        if(!beneficiaryDto.isPresent()) throw new ModelAlreadyExistException("", "Invalid beneficiary was selected!");

        Beneficiary updatedBeneficiary = beneficiaryService.dto2Entity(beneficiaryDto.get());
        updatedBeneficiary.setName(beneficiaryDto.get().getName());
        updatedBeneficiary.setAccountNumber(beneficiaryDto.get().getAccountNumber());
        updatedBeneficiary.setBank(bankService.findByID(beneficiaryDto.get().getBankId()));
        updatedBeneficiary.setBvn(beneficiaryDto.get().getBvn());


        LOGGER.info("***** About Updating Beneficiary Details ******");
        Beneficiary b = null;
        try {
            b = beneficiaryService.saveUpdate(updatedBeneficiary, currentAppUserDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
        LOGGER.info("*** Finished Updating Beneficiary Details ***");

        return (b != null)?Optional.of(beneficiaryService.entity2DTO(b)):Optional.empty();
    }



    @Override
    public Optional<BeneficiaryDto> retrieveOneBeneficiary(String beneficiaryId) {
        if (beneficiaryId == null) return Optional.empty();

        LOGGER.info("*** Retrieving Beneficiary ***");
        Beneficiary foundBeneficiary = beneficiaryService.findByID(beneficiaryId);
        LOGGER.info("*** Finished Beneficiary ***");

        return (foundBeneficiary == null) ? Optional.empty() :
                Optional.of(beneficiaryService.entity2DTO(foundBeneficiary));
    }

    @Override
    public Optional<List<BeneficiaryDto>> retrieveAllBeneficiary() {
        LOGGER.info("*** Retrieving Beneficiary (ies) ***");
        List<Beneficiary> beneficiaryList = beneficiaryService.findAll();
        LOGGER.info("*** Finished Retrieving Beneficiary (ies) {} ***", beneficiaryList.size());

        if(beneficiaryList.isEmpty()) return Optional.empty();

        return Optional.of((List<BeneficiaryDto>)beneficiaryService.entities2DTOs(beneficiaryList));
    }

    @Override
    public Optional<BeneficiaryDto> deleteBeneficiary(Optional<BeneficiaryDto> beneficiaryDto) throws ModelNotFoundException {
        if(!beneficiaryDto.isPresent()) throw new ModelNotFoundException("","Invalid Beneficiary!");

        Beneficiary beneficiary = beneficiaryService.dto2Entity(beneficiaryDto.get());

        LOGGER.info("**** About Deleting Chosen Beneficiary ****");
        Beneficiary deleteBeneficiary = beneficiaryService.delete(beneficiary);
        LOGGER.info("**** Completed Deleting the Chosen beneficiary ****");

        return (deleteBeneficiary == null)?Optional.of(beneficiaryService.entity2DTO(beneficiary)):
                Optional.empty();
    }


    @Override
    public Optional<BeneficiaryTypeDto> createBeneficiaryType(Optional<BeneficiaryTypeDto> beneficiaryTypeDto, CurrentAppUserDto currentAppUserDto) throws ModelAlreadyExistException {

        if(!beneficiaryTypeDto.isPresent()) throw new ModelAlreadyExistException("", "Invalid Beneficiary Type was selected!");

        BeneficiaryType beneficiaryType = BeneficiaryType.builder()
                .name(beneficiaryTypeDto.get().getName())
                .description(beneficiaryTypeDto.get().getDescription())
                .build();


        LOGGER.info("***** About Saving Beneficiary Type Details ******");
        BeneficiaryType bt = null;
        try {
            bt = beneficiaryTypeService.saveNew(beneficiaryType, currentAppUserDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
        LOGGER.info("*** Finished Saving Beneficiary Type Details ***");

        return (bt != null)?Optional.of(beneficiaryTypeService.entity2DTO(bt)):Optional.empty();

    }

    @Override
    public Optional<BeneficiaryTypeDto> updateBeneficiaryType(Optional<BeneficiaryTypeDto> beneficiaryTypeDto, CurrentAppUserDto currentAppUserDto) throws ModelAlreadyExistException {
        if(!beneficiaryTypeDto.isPresent()) throw new ModelAlreadyExistException("", "Invalid Beneficiary Type was selected!");

        BeneficiaryType updatedBeneficiaryType = beneficiaryTypeService.dto2Entity(beneficiaryTypeDto.get());
        updatedBeneficiaryType.setName(beneficiaryTypeDto.get().getName());
        updatedBeneficiaryType.setDescription(beneficiaryTypeDto.get().getDescription());


        LOGGER.info("***** About Updating Beneficiary Type Details ******");
        BeneficiaryType bt = null;
        try {
            bt = beneficiaryTypeService.saveUpdate(updatedBeneficiaryType, currentAppUserDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
        LOGGER.info("*** Finished Updating Beneficiary Type Details ***");

        return (bt != null)?Optional.of(beneficiaryTypeService.entity2DTO(bt)):Optional.empty();
    }

    @Override
    public Optional<BeneficiaryTypeDto> retrieveOneBeneficiaryType(String beneficiaryTypeId) {

        if(beneficiaryTypeId == null) return Optional.empty();

        LOGGER.info("*** Retrieving Beneficiary  Type***");
        BeneficiaryType foundBeneficiaryType = beneficiaryTypeService.findByID(beneficiaryTypeId);
        LOGGER.info("*** Finished Retrieving Beneficiary Type***");

        return (foundBeneficiaryType == null)? Optional.empty():
                Optional.of(beneficiaryTypeService.entity2DTO(foundBeneficiaryType));
    }


    @Override
    public Optional<List<BeneficiaryTypeDto>> retrieveAllBeneficiaryType() {
        LOGGER.info("*** Retrieving Beneficiary Type(s) ***");
        List<BeneficiaryType> beneficiaryTypeList = beneficiaryTypeService.findAll();
        LOGGER.info("*** Finished Retrieving Beneficiary Type(s) {} ***", beneficiaryTypeList.size());

        if(beneficiaryTypeList.isEmpty()) return Optional.empty();

        return Optional.of((List<BeneficiaryTypeDto>)beneficiaryTypeService.entities2DTOs(beneficiaryTypeList));
    }

    @Override
    public Optional<BeneficiaryTypeDto> deleteBeneficiaryType(Optional<BeneficiaryTypeDto> beneficiaryTypeDto)
            throws ModelNotFoundException {
        if(!beneficiaryTypeDto.isPresent()) throw new ModelNotFoundException("","Invalid Beneficiary!");

        BeneficiaryType beneficiaryType = beneficiaryTypeService.dto2Entity(beneficiaryTypeDto.get());

        LOGGER.info("**** About Deleting Chosen Beneficiary Type ****");
        BeneficiaryType deletedBeneficiary = beneficiaryTypeService.delete(beneficiaryType);
        LOGGER.info("**** Completed Deleting the Chosen Beneficiary Type ****");

        return (deletedBeneficiary == null)?Optional.of(beneficiaryTypeService.entity2DTO(beneficiaryType)):
                Optional.empty();
    }

    @Override
    public Optional<SettlementSchemeDto> createSettlementScheme(Optional<SettlementSchemeDto> settlementSchemeDto,
                                                                CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException {
        if(!settlementSchemeDto.isPresent()) throw new ModelAlreadyExistException("", "Invalid Scheme was selected!");

        SettlementScheme settlementScheme = SettlementScheme.builder()
                .name(settlementSchemeDto.get().getName())
                .description(settlementSchemeDto.get().getDescription())
                .poolAccountName(settlementSchemeDto.get().getPoolAccountName())
                .poolAccountNumber(settlementSchemeDto.get().getPoolAccountNumber())
                .settlementStrategy(settlementStrategyService.findByID(
                        settlementSchemeDto.get().getSettlementStrategyId()))
                .settlementSchemeRevenueType(schemeRevenueTypeService.findByID(
                        settlementSchemeDto.get().getSettlementSchemeRevenueTypeId()))
                .build();


        LOGGER.info("***** About Saving New Settlement Scheme Details ******");
        SettlementScheme bt = null;
        try {
            bt = settlementSchemeService.saveNew(settlementScheme, currentAppUserDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
        LOGGER.info("*** Finished Saving New Settlement Scheme Details ***");

        return (bt != null)?Optional.of(settlementSchemeService.entity2DTO(bt)):Optional.empty();
    }

    @Override
    public Optional<SettlementSchemeDto> updateSettlementScheme(Optional<SettlementSchemeDto> settlementSchemeDto,
                                                                CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException {
        if(!settlementSchemeDto.isPresent()) throw new ModelAlreadyExistException("", "Invalid Scheme was selected!");

        SettlementScheme updatedSettlementScheme = settlementSchemeService.dto2Entity(settlementSchemeDto.get());
        updatedSettlementScheme.setName(settlementSchemeDto.get().getName());
        updatedSettlementScheme.setDescription(settlementSchemeDto.get().getDescription());
        updatedSettlementScheme.setPoolAccountName(settlementSchemeDto.get().getPoolAccountName());
        updatedSettlementScheme.setPoolAccountNumber(settlementSchemeDto.get().getPoolAccountNumber());
        updatedSettlementScheme.setSettlementStrategy(settlementStrategyService.findByID(
                settlementSchemeDto.get().getSettlementStrategyId()));
        updatedSettlementScheme.setSettlementSchemeRevenueType(schemeRevenueTypeService.findByID(
                settlementSchemeDto.get().getSettlementSchemeRevenueTypeId()));

        LOGGER.info("***** About Updating Settlement Scheme Details ******");
        SettlementScheme bt = null;
        try {
            bt = settlementSchemeService.saveUpdate(updatedSettlementScheme, currentAppUserDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
        LOGGER.info("*** Finished Updating Settlement Scheme Details ***");
        return (bt != null)?Optional.of(settlementSchemeService.entity2DTO(bt)):Optional.empty();
    }

    @Override
    public Optional<SettlementSchemeDto> retrieveOneSettlementScheme(String settlementSchemeId) {
        if(settlementSchemeId == null) return Optional.empty();

        LOGGER.info("*** Retrieving Settlement Scheme ***");
        SettlementScheme foundSettlementScheme= settlementSchemeService.findByID(settlementSchemeId);
        LOGGER.info("*** Finished Retrieving Settlement Scheme ***");

        return (foundSettlementScheme == null)? Optional.empty():
                Optional.of(settlementSchemeService.entity2DTO(foundSettlementScheme));
    }

    @Override
    public Optional<List<SettlementSchemeDto>> retrieveAllSettlementScheme() {
        LOGGER.info("*** Retrieving Settlement Scheme(s) ***");
        List<SettlementScheme> settlementSchemeDList = settlementSchemeService.findAll();
        LOGGER.info("*** Finished Retrieving Settlement Scheme(s) {} ***", settlementSchemeDList.size());

        if(settlementSchemeDList.isEmpty()) return Optional.empty();
        return Optional.of((List<SettlementSchemeDto>)settlementSchemeService.entities2DTOs(settlementSchemeDList));
    }

    @Override
    public Optional<SettlementSchemeDto> deleteSettlementScheme(Optional<SettlementSchemeDto> settlementSchemeDto)
            throws ModelNotFoundException {
        if(!settlementSchemeDto.isPresent()) throw new ModelNotFoundException("","Invalid Settlement Scheme !");

        SettlementScheme settlementScheme = settlementSchemeService.dto2Entity(settlementSchemeDto.get());

        LOGGER.info("**** About Deleting Chosen Settlement Scheme  ****");
        SettlementScheme deletedSettlementScheme = settlementSchemeService.delete(settlementScheme);
        LOGGER.info("**** Completed Deleting the Chosen Settlement Scheme  ****");

        return (deletedSettlementScheme == null)?Optional.of(settlementSchemeService.entity2DTO(settlementScheme)):
                Optional.empty();
    }

    @Override
    public Optional<List<SettlementSchemeDto>> searchForSettlementScheme(String searchValue) {
        List<SettlementScheme> settlementSchemeList = settlementSchemeService.getRepository()
                .searchForEntityList(searchValue);

        return (settlementSchemeList.isEmpty())?Optional.empty():
                Optional.of((List<SettlementSchemeDto>) settlementSchemeService.entities2DTOs(settlementSchemeList));
    }

    /************************************ Payee Settlement Scheme Operations **************************************/
    /*************************************************************************************************************/
    @Override
    public Optional<BeneficiarySettlementSchemeDto> createBeneficiarySettlementScheme(
            Optional<BeneficiarySettlementSchemeDto> beneficiarySettlementSchemeDto, CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException {
        if(!beneficiarySettlementSchemeDto.isPresent())
            throw new ModelAlreadyExistException("", "Invalid Beneficiary Settlement Scheme was selected!");

        BeneficiarySettlementScheme settlementScheme = BeneficiarySettlementScheme.builder()
                .settlementAmount(beneficiarySettlementSchemeDto.get().getSettlementAmount())
                .settlementRatio(beneficiarySettlementSchemeDto.get().getSettlementRatio())
                .beneficiaryType(beneficiaryTypeService.findByID(beneficiarySettlementSchemeDto
                        .get().getBeneficiaryTypeId()))
                .beneficiary(beneficiaryService.findByID(beneficiarySettlementSchemeDto
                        .get().getBeneficiaryId()))
                .beneficiarySettlementSchemeStatus(schemeStatusService.findByID(beneficiarySettlementSchemeDto
                        .get().getBeneficiarySettlementSchemeStatusId()))
                .settlementScheme(settlementSchemeService.findByID(beneficiarySettlementSchemeDto
                        .get().getSettlementSchemeId()))
                .build();


        LOGGER.info("***** About Saving New Beneficiary Settlement SchemeDetails ******");
        BeneficiarySettlementScheme bt = null;
        try {
            bt = beneficiarySchemeService.saveNew(settlementScheme, currentAppUserDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
        LOGGER.info("*** Finished Saving New Beneficiary Settlement Scheme Details ***");

        return (bt != null)?Optional.of(beneficiarySchemeService.entity2DTO(bt)):Optional.empty();
    }

    @Override
    public Optional<BeneficiarySettlementSchemeDto> updateBeneficiarySettlementScheme(
            Optional<BeneficiarySettlementSchemeDto> beneficiarySettlementSchemeDto, CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException {
        if(!beneficiarySettlementSchemeDto.isPresent())
            throw new ModelAlreadyExistException("", "Invalid Beneficiary Settlement Scheme was selected!");

        BeneficiarySettlementScheme updatedSettlementScheme = beneficiarySchemeService.dto2Entity(
                beneficiarySettlementSchemeDto.get());
        updatedSettlementScheme.setSettlementAmount(beneficiarySettlementSchemeDto.get().getSettlementAmount());
        updatedSettlementScheme.setSettlementRatio(beneficiarySettlementSchemeDto.get().getSettlementRatio());
        updatedSettlementScheme.setBeneficiary(beneficiaryService.findByID(
                beneficiarySettlementSchemeDto.get().getBeneficiaryId()));
        updatedSettlementScheme.setBeneficiaryType(
                beneficiaryTypeService.findByID(beneficiarySettlementSchemeDto.get().getBeneficiaryTypeId()));
        updatedSettlementScheme.setBeneficiarySettlementSchemeStatus(schemeStatusService.findByID(
                beneficiarySettlementSchemeDto.get().getBeneficiarySettlementSchemeStatusId()));
        updatedSettlementScheme.setSettlementScheme(settlementSchemeService.findByID(
                beneficiarySettlementSchemeDto.get().getSettlementSchemeId()));

        LOGGER.info("***** About Updating Beneficiary Settlement Scheme Details ******");
        BeneficiarySettlementScheme bt = null;
        try {
            bt = beneficiarySchemeService.saveUpdate(updatedSettlementScheme, currentAppUserDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
        LOGGER.info("*** Finished Updating Beneficiary Settlement Scheme Details ***");
        return (bt != null)?Optional.of(beneficiarySchemeService.entity2DTO(bt)):Optional.empty();
    }

    @Override
    public Optional<BeneficiarySettlementSchemeDto> retrieveOneBeneficiarySettlementScheme(
            String beneficiarySettlementSchemeId) {
        if(beneficiarySettlementSchemeId == null) return Optional.empty();

        LOGGER.info("*** Retrieving Beneficiary Settlement Scheme ***");
        BeneficiarySettlementScheme foundSettlementScheme= beneficiarySchemeService
                .findByID(beneficiarySettlementSchemeId);
        LOGGER.info("*** Finished Retrieving Beneficiary Settlement Scheme ***");

        return (foundSettlementScheme == null)? Optional.empty():
                Optional.of(beneficiarySchemeService.entity2DTO(foundSettlementScheme));
    }

    @Override
    public Optional<List<BeneficiarySettlementSchemeDto>> retrieveAllBeneficiarySettlementScheme() {
        LOGGER.info("*** Retrieving Beneficiary Settlement Scheme(s) ***");
        List<BeneficiarySettlementScheme> settlementSchemeDList = beneficiarySchemeService.findAll();
        LOGGER.info("*** Finished Retrieving Beneficiary Settlement Schemes) {} ***", settlementSchemeDList.size());

        if(settlementSchemeDList.isEmpty()) return Optional.empty();
        return Optional.of((List<BeneficiarySettlementSchemeDto>)
                beneficiarySchemeService.entities2DTOs(settlementSchemeDList));
    }

    @Override
    public Optional<List<BeneficiarySettlementSchemeDto>> retrieveBeneficiarySettlementSchemeBySchemeId(
            String settlementSchemeId) {
        LOGGER.info("*** Retrieving Beneficiary Settlement Scheme(s) ***");
        Optional<List<BeneficiarySettlementScheme>> settlementSchemeDList =
                beneficiarySchemeService.getRepository().findBySettlementScheme_Id(settlementSchemeId);
        LOGGER.info("*** Finished Retrieving Beneficiary Settlement Schemes) {} ***", settlementSchemeDList.get().size());

        if(!settlementSchemeDList.isPresent()) return Optional.empty();
        return Optional.of((List<BeneficiarySettlementSchemeDto>)
                beneficiarySchemeService.entities2DTOs(settlementSchemeDList.get()));
    }

    @Override
    public Optional<BeneficiarySettlementSchemeDto> deleteBeneficiarySettlementScheme(
            Optional<BeneficiarySettlementSchemeDto> beneficiarySettlementSchemeDto) throws ModelNotFoundException {
        if(!beneficiarySettlementSchemeDto.isPresent())
            throw new ModelNotFoundException("","Invalid Beneficiary Scheme !");

        BeneficiarySettlementScheme settlementScheme =
                beneficiarySchemeService.dto2Entity(beneficiarySettlementSchemeDto.get());

        LOGGER.info("**** About Deleting Chosen Beneficiary Settlement Scheme ****");
        BeneficiarySettlementScheme deletedSettlementScheme = beneficiarySchemeService.delete(settlementScheme);
        LOGGER.info("**** Completed Deleting the Chosen Beneficiary Settlement Scheme ****");

        return (deletedSettlementScheme == null)?Optional.of(beneficiarySchemeService.entity2DTO(settlementScheme)):
                Optional.empty();
    }


    @Override
    public Optional<BeneficiarySettlementSchemeStatusDto> createBeneficiarySettlementStatus(Optional<BeneficiarySettlementSchemeStatusDto> beneficiarySettlementSchemeDto, CurrentAppUserDto currentAppUserDto) throws ModelAlreadyExistException {
        return null;
    }

    @Override
    public Optional<BeneficiarySettlementSchemeStatusDto> updateBeneficiarySettlementStatus(Optional<BeneficiarySettlementSchemeStatusDto> beneficiarySettlementStatusDto, CurrentAppUserDto currentAppUserDto) throws ModelAlreadyExistException {
        return null;
    }

    @Override
    public Optional<BeneficiarySettlementSchemeStatusDto> retrieveOneBeneficiarySettlementStatus(String beneficiarySettlementStatusId) {
        return null;
    }

    @Override
    public Optional<List<BeneficiarySettlementSchemeStatusDto>> retrieveAllBeneficiarySettlementStatus() {
        LOGGER.info("*** Retrieving Beneficiary Settlement Status ***");
        List<BeneficiarySettlementSchemeStatus> settlementStatusDList = schemeStatusService.findAll();
        LOGGER.info("*** Finished Retrieving Beneficiary Settlement Status {} ***", settlementStatusDList.size());

        if(settlementStatusDList.isEmpty()) return Optional.empty();
        return Optional.of((List<BeneficiarySettlementSchemeStatusDto>)
                schemeStatusService.entities2DTOs(settlementStatusDList));
    }

    @Override
    public Optional<List<BeneficiarySettlementSchemeStatusDto>> retrieveBeneficiarySettlementStatusByStatuseId(String settlementStatusId) {
        return null;
    }

    @Override
    public Optional<BeneficiarySettlementSchemeStatusDto> deleteBeneficiarySettlementStatus(Optional<BeneficiarySettlementSchemeStatusDto> beneficiarySettlementStatusDto) throws ModelNotFoundException {
        return null;
    }


    @Override
    public Optional<List<SettlementSchemeRevenueTypeDto>> retrieveAllSettlementSchemeRevenue() {
        LOGGER.info("*** Retrieving Settlement Revenue Source ***");
        List<SettlementSchemeRevenueType> settlementRevenueList = schemeRevenueTypeService.findAll();
        LOGGER.info("*** Finished Retrieving Settlement Revenue Source  {} ***", settlementRevenueList.size());

        if(settlementRevenueList.isEmpty()) return Optional.ofNullable(new ArrayList<>());;
        return Optional.of((List<SettlementSchemeRevenueTypeDto>)
                schemeRevenueTypeService.entities2DTOs(settlementRevenueList));
    }

    @Override
    public Optional<SettlementSchemeRevenueTypeDto> createSettlementSchemeRevenueType(Optional<SettlementSchemeRevenueTypeDto> settlementSchemeRevenueTypeDto, CurrentAppUserDto currentAppUserDto) throws ModelAlreadyExistException {
        if(!settlementSchemeRevenueTypeDto.isPresent() )
            throw new ModelAlreadyExistException("", "Invalid Scheme Revenue Type  was selected!");


        LOGGER.info("trying to fetch the Scheme Revenue Type :{}"+ settlementSchemeRevenueTypeDto.get().getRevenueSourceName());
        SettlementSchemeRevenueType revenueType = SettlementSchemeRevenueType.builder()

                .revenueId(settlementSchemeRevenueTypeDto.get().getRevenueId())
                .revenueSourceName(settlementSchemeRevenueTypeDto.get().getRevenueSourceName())
                .build();


        LOGGER.info("***** About Saving Scheme Revenue Type Details ******");
        SettlementSchemeRevenueType sbr = null;
        try {
            sbr = schemeRevenueTypeService.saveNew(revenueType, currentAppUserDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
        LOGGER.info("*** Finished Saving Scheme Revenue Type  Details ***");

        return (sbr != null)?Optional.of(schemeRevenueTypeService.entity2DTO(sbr)):Optional.empty();
    }

    @Override
    public Optional<SettlementSchemeRevenueTypeDto> updateSettlementSchemeRevenueType(Optional<SettlementSchemeRevenueTypeDto> settlementSchemeRevenueTypeDto, CurrentAppUserDto currentAppUserDto) throws ModelAlreadyExistException {
        if(!settlementSchemeRevenueTypeDto.isPresent())
            throw new ModelAlreadyExistException("", "Invalid  Settlement Scheme Revenue was selected!");

        SettlementSchemeRevenueType updatedSettlementScheme = schemeRevenueTypeService.dto2Entity(
                settlementSchemeRevenueTypeDto.get());
        updatedSettlementScheme.setRevenueId(settlementSchemeRevenueTypeDto.get().getRevenueId());
        updatedSettlementScheme.setRevenueSourceName(settlementSchemeRevenueTypeDto.get().getRevenueSourceName());

        LOGGER.info("***** About Updating Beneficiary Settlement Scheme Details ******");
        SettlementSchemeRevenueType sbt = null;
        try {
            sbt = schemeRevenueTypeService.saveUpdate(updatedSettlementScheme, currentAppUserDto);
        } catch (Exception e) {
            e.printStackTrace();
        }
        LOGGER.info("*** Finished Updating  Settlement Scheme Revenue Type Details ***");
        return (sbt != null)?Optional.of(schemeRevenueTypeService.entity2DTO(sbt)):Optional.empty();
    }



    @Override
    public Optional<SettlementSchemeRevenueTypeDto> retrieveOneSettlementSchemeRevenue(String settlementSchemeRevenueTypeId) {
        if(settlementSchemeRevenueTypeId == null) return Optional.empty();

        LOGGER.info("*** Retrieving  Settlement Scheme Revenue ***");
        SettlementSchemeRevenueType foundSettlementSchemerevenue= schemeRevenueTypeService
                .findByID(settlementSchemeRevenueTypeId);
        LOGGER.info("*** Finished Retrieving  Settlement Scheme Revenue  ***");

        return (foundSettlementSchemerevenue == null)? Optional.empty():
                Optional.of(schemeRevenueTypeService.entity2DTO(foundSettlementSchemerevenue));
    }

    @Override
    public Optional<SettlementSchemeRevenueTypeDto> deleteSettlementSchemeRevenue(Optional<SettlementSchemeRevenueTypeDto> settlementSchemeRevenueTypeDto) throws ModelNotFoundException {
        if(!settlementSchemeRevenueTypeDto.isPresent())
            throw new ModelNotFoundException("","Invalid  Scheme Revenue Settlement  !");

        SettlementSchemeRevenueType revenueType =
                schemeRevenueTypeService.dto2Entity(settlementSchemeRevenueTypeDto.get());

        LOGGER.info("**** About Deleting Chosen  Settlement Scheme  Revenue Type ****");
        SettlementSchemeRevenueType deletedSettlementScheme = schemeRevenueTypeService.delete(revenueType);
        LOGGER.info("**** Completed Deleting the Chosen  Settlement Scheme Revenue Type ****");

        return (deletedSettlementScheme == null)?Optional.of(schemeRevenueTypeService.entity2DTO(revenueType)):
                Optional.empty();
    }

    @Override
    public Optional<List<SettlementSchemeRevenueTypeDto>> searchForSettlementSchemeRevenue(String searchValue) {

        List<SettlementSchemeRevenueType> settlementSchemeList = schemeRevenueTypeService.getRepository()
                .searchForEntityList(searchValue);

        return (settlementSchemeList.isEmpty()) ? Optional.empty() :
                Optional.of((List<SettlementSchemeRevenueTypeDto>) schemeRevenueTypeService.entities2DTOs(settlementSchemeList));
    }
}
