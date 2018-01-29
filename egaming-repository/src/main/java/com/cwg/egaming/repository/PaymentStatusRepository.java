package com.cwg.egaming.repository;


import com.cwg.egaming.domain.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;


/**
 *	PaymentStatusRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface PaymentStatusRepository extends JpaRepository<PaymentStatus, String> {


//    @Query("select c from PaymentStatus c " +
//            "where c.name like concat('%',?1,'%')")
//    List<PaymentStatus> searchForEntityList(final String queryValue);
//    List<PaymentStatus> findByNameContaining(final String queryValue);
} 