package com.cwg.egaming.repository;


import com.cwg.egaming.domain.UploadedDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


/**
 *	UploadedDocumentRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface UploadedDocumentRepository extends JpaRepository<UploadedDocument, String> {

    Optional<List<UploadedDocument>> findUploadedDocumentByApplicationId(String id);

} 