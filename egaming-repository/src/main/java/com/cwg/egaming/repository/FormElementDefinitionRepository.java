package com.cwg.egaming.repository;


import com.cwg.egaming.domain.FormElementDefinition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


/**
 *	FormElementDefinitionRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface FormElementDefinitionRepository extends JpaRepository<FormElementDefinition, String> {

    Optional <FormElementDefinition> findByPolicyType_Id(String s);
} 