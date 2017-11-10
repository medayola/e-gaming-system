package com.cwg.egaming.web.controller;

import com.cwg.egaming.domain.dto.DocumentCategoryDto;
import com.cwg.egaming.service.custom.DocumentOperationService;
import com.cwg.egaming.web.util.BaseBackingBean;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.Serializable;
import java.util.List;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 11/9/17
 */

public class DocumentCategoryMB  extends BaseBackingBean implements Serializable{

    private  static  final Logger LOGGER = LoggerFactory.getLogger(DocumentCategoryMB.class);
    private  static final String ENTITY_URL = "/app/setting/documentCycle";

    @Autowired
    DocumentOperationService documentOperationService;

    @Getter
    @Setter
    private DocumentCategoryDto documentCategoryDto;
    @Getter@Setter private DocumentCategoryDto seleDocumentCategoryDto;
    @Getter@Setter private List<DocumentCategoryDto> categoryDtoList;
    @Getter@Setter private List<DocumentCategoryDto> selectedDocumentCategoryDtoList;
    @Getter@Setter private String  categoryId;
    @Getter@Setter private boolean newAndEditBtn = true;
    @Getter@Setter private String searchEntry;

}
