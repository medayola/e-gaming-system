package com.cwg.egaming.repository;


import com.cwg.egaming.domain.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


/**
 *	PaymentRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface PaymentRepository extends JpaRepository<Payment, String> {

    Optional<Payment> findByPaymentInvoiceId(String invoiceId);

//    Optional<Payment> findByPaymentInvoice_BillTransactionRef(String billRef);

    Optional<Payment> findByPaymentInvoice_BillTransactionRefAndPaymentInvoice_PaymentStatus_Id(
            String billRef, String status);

    Optional<List<Payment>> findByPaymentInvoice_BillTransactionRef(String billRef);


} 