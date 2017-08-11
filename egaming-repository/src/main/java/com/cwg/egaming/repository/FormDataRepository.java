package com.cwg.egaming.repository;


import com.cwg.egaming.domain.FormData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;


/**
 *	FormDataRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface FormDataRepository extends JpaRepository<FormData, String> {

    @Query("select f from FormData f where f.createdBy=:createdBy")
    List<FormData> findFormDataByCreatedBy(@Param("createdBy") String createdBy);
} 