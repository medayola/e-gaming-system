package com.cwg.egaming.repository;


import com.cwg.egaming.domain.CartLineItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


/**
 *	CartLineItemRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface CartLineItemRepository extends JpaRepository<CartLineItem, String> {

    Optional<List<CartLineItem>> findByCart_Id(String cart_id);
} 