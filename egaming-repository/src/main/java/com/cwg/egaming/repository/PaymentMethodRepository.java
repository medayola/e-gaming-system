package com.cwg.egaming.repository;


import com.cwg.egaming.domain.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;


/**
 *	PaymentMethodRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, String> {


    @Query("select p from PaymentMethod p  where p.status= 'D'")

    Optional <PaymentMethod> findAllPaymentMethod(final String queryValue);


    Optional<PaymentMethod> findByClientId( final String clientId);



} 