package com.cwg.egaming.service.custom;

import com.cwg.egaming.domain.dto.BankDto;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.exception.ModelAlreadyExistException;
import com.cwg.egaming.service.exception.UserNotFoundException;

import java.util.List;
import java.util.Optional;


/**
 * Created by Abiodun.Ayeola on 6/15/2017.
 */
public interface BankOperationService {
    Optional<List<BankDto>> searchForBank(String searchValue);
    Optional<BankDto> createNewBank(BankDto bankDto, CurrentAppUserDto currentAppUserDto)
            throws ModelAlreadyExistException;
    Optional<BankDto> modifyBank(BankDto appUserTypeDto, CurrentAppUserDto currentAppUserDto)
            throws UserNotFoundException;
    Optional<BankDto> deleteBank(BankDto bankDto)
            throws UserNotFoundException;
    Optional<List<BankDto>> retrieveAllBanks();
    Optional<BankDto> retrieveBankById(String bankId);
}
