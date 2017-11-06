package com.cwg.egaming.repository;


import com.cwg.egaming.domain.Attachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


/**
 *	AttachmentRepository by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
public interface AttachmentRepository extends JpaRepository<Attachment, String> {

    @Query("select a from Attachment a " +
            "where a.systemAttachment.id = ?1 or " +
            " a.policyType.id = ?1")
    List<Attachment> findByAttachmentType(final String attachmentTypeId);

    @Query("select a from Attachment a " +
            "where a.name like concat('%',?1,'%')")
    List<Attachment> searchForEntityList(final String queryValue);


} 