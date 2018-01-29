package com.cwg.egaming.service.custom;

import com.cwg.egaming.domain.dto.FormDataDto;
import com.cwg.egaming.domain.dto.PolicyTypeDto;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import com.cwg.egaming.service.dto.CustomFormGroup;
import com.cwg.egaming.service.dto.DemandNoticeDto;
import com.cwg.egaming.service.exception.BillGenerationException;
import com.cwg.egaming.service.exception.DataUploadException;
import com.cwg.egaming.service.exception.InvalidCartContentException;
import com.itextpdf.text.DocumentException;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 5/26/17
 */
public interface DemandNoticeOperationService {

    Optional<String> generateDemandNotice(Optional<String> filePath, Optional<List<DemandNoticeDto>> demandNoticeDto,
                                          CurrentAppUserDto currentAppUserDto)
            throws BillGenerationException, IOException, DocumentException, InvalidCartContentException;

    Optional<List<DemandNoticeDto>> buildDemandNotice(Optional<List<FormDataDto>>
                                                              dataDtoList, Optional<PolicyTypeDto> documentTypeDto)
            throws DataUploadException;

    List<CustomFormGroup> validateDataEntries(Optional<List<FormDataDto>> dataDtoList);



}
