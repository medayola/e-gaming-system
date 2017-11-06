package com.cwg.egaming.service.custom.impl;

import com.cwg.egaming.domain.Bank;
import com.cwg.egaming.domain.dto.BankDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.custom.BankOperationService;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;
import com.cwg.egaming.service.exception.UserNotFoundException;
import com.cwg.egaming.service.gen.BankService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Created by Abiodun.Ayeola on 6/15/2017.
 */
@Service
public class BankOperationServiceImpl implements BankOperationService{

    private  static  final Logger LOGGER = LoggerFactory.getLogger(BankOperationServiceImpl.class);
    @Autowired
    BankService bankService;
    @Override
    public Optional<List<BankDto>> searchForBank(String searchValue) {

        List<Bank> bankList = bankService.getRepository().searchForEntityList(searchValue);

        return (bankList.isEmpty())?Optional.empty():
                Optional.of((List<BankDto>) bankService.entities2DTOs(bankList));
    }

    @Override
    public Optional<BankDto> createNewBank(BankDto bankDto, CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException {

        if(bankDto == null)
            return Optional.empty();

        Bank newBank = Bank.builder()
                .name(bankDto.getName())
                .description(bankDto.getDescription())
                .bankCode(bankDto.getBankCode())
                .shortName(bankDto.getShortName())
                .status(AppConstant.NEW_ENTITY)
                .build();

        try {
            LOGGER.info("***** About Saving Bank Details ******");
            newBank = bankService.saveNew(newBank,
                    currentAppUserDto);
            LOGGER.info("*** Finished Saving Bank Details ***");

            return Optional.of(bankService.entity2DTO(newBank));

        } catch (Exception e) {
            e.printStackTrace();
            return Optional.empty();
        }

    }

    @Override
    public Optional<BankDto> modifyBank(BankDto bankDto, CurrentAppUserDto currentAppUserDto)
            throws UserNotFoundException {

        if(bankDto == null)
            return Optional.empty();

        Bank updatedBank;
        Bank bk = bankService.dto2Entity(bankDto);
        bk.setName(bankDto.getName());
        bk.setDescription(bankDto.getDescription());
        bk.setBankCode(bankDto.getBankCode());
        bk.setShortName(bankDto.getShortName());
        bankDto.setStatus(AppConstant.SEEN_ENTITY);

        try {
            LOGGER.info("*** About Saving Updated Bank Details, {}-{} ***",bk.getName(), bankDto.getName());
            updatedBank = bankService.saveUpdate(bk, currentAppUserDto);
            LOGGER.info("*** Finished Saving Updated Bank Type Details ***");

            return Optional.of(bankService.entity2DTO(updatedBank));

        } catch (Exception e) {
            e.printStackTrace();
            return Optional.empty();
        }

    }

    @Override
    public Optional<BankDto> deleteBank(BankDto bankDto) throws UserNotFoundException {

        if(bankDto == null)
            throw new UserNotFoundException("No Such Bank Found");

        Bank bank = bankService.dto2Entity(bankDto);

        LOGGER.info("**** About Deleting Bank ****");
        Bank bk = bankService.delete(bank);
        LOGGER.info("**** Completed Deleting the Bank ****");

        if(bk == null)
            return Optional.of(bankService.entity2DTO(bank));
        else
            return Optional.empty();
    }

    @Override
    public Optional<List<BankDto>> retrieveAllBanks() {
        List<Bank> bankList = bankService.findAll();

        if(bankList.isEmpty())
            return Optional.empty();

        // CONVERT ENTITIES To DTO
        List<BankDto> bankDto =
                (List<BankDto>) bankService.entities2DTOs(bankList);

        return Optional.of(bankDto);
    }

    @Override
    public Optional<BankDto> retrieveBankById(String userTypeId) {

        Bank appUserType = bankService.findByID(userTypeId);

        if(appUserType == null)
            return Optional.empty();

        // CONVERT ENTITY To DTO
        BankDto appUserTypeDto = bankService.entity2DTO(appUserType);

        return Optional.of(appUserTypeDto);
    }
}
