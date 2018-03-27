package com.cwg.egaming.repository;


import com.cwg.egaming.domain.PaymentOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;


/**
 *	PaymentOptionRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface PaymentOptionRepository extends JpaRepository<PaymentOption, String> {

    @Query("select a from PaymentOption a " +
            "where a.name like concat('%',?1,'%')")
    List<PaymentOption> searchForEntityList(final String queryValue);

    Optional<List<PaymentOption>> findByPaymentMethod_Id(String paymentMethodId);

    Optional<List<PaymentOption>> findByName(String paymentOptionName);

    Optional<List<PaymentOption>> findByNameAndAndCategory(String paymentOptionName, String category);

    Optional<List<PaymentOption>> findByPaymentMethod_IdAndDocumentTypeId(String paymentMethodId, String documentTypeId);


}