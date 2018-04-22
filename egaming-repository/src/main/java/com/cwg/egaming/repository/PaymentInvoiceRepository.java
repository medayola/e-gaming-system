package com.cwg.egaming.repository;


import com.cwg.egaming.domain.PaymentInvoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;


/**
 *	PaymentInvoiceRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface PaymentInvoiceRepository extends JpaRepository<PaymentInvoice, String> {

    Optional<PaymentInvoice> findBySwitchTransactionId(String switchId);

    Optional<List<PaymentInvoice>> findByBillTransactionRef(String applicationId);

    Optional<PaymentInvoice> findByBillTransactionRefOrderByCreatedDate(String applicationId);

    @Query("select p from PaymentInvoice p where p.createdBy=:userId")
    PaymentInvoice findInvoiceByUserId(@Param("userId") String userId);
} 