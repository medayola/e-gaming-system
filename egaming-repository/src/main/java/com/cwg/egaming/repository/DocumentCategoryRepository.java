package com.cwg.egaming.repository;


import com.cwg.egaming.domain.DocumentCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


/**
 *	DocumentCategoryRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface DocumentCategoryRepository extends JpaRepository<DocumentCategory, String> {
    @Query("select d from DocumentCategory d " +
            "where d.name like concat('%',?1,'%')")
    List<DocumentCategory> searchForEntityList(final String queryValue);

    List<DocumentCategory> findAllByName(String categoryName);


} 