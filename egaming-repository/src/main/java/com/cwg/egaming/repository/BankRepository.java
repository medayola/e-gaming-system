package com.cwg.egaming.repository;


import com.cwg.egaming.domain.Bank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


/**
 *	BankRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface BankRepository extends JpaRepository<Bank, String> {

    @Query("select b from Bank b " +
            "where b.bankCode like concat('%',?1,'%')")
    List<Bank> searchForEntityList(final String queryValue);
} 