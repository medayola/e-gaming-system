package com.cwg.egaming.service.custom;

import com.cwg.egaming.domain.dto.DocumentDto;
import com.cwg.egaming.service.dto.DemandNoticeDto;
import com.itextpdf.text.DocumentException;

import java.io.IOException;
import java.util.List;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 9/28/17
 */

public interface DocumentGeneratorService {

    String generatePdf(String filePath, DocumentDto documentDto, boolean sendCertificate) throws IOException, DocumentException;
//
    String generateCertificate(String filePath, String documentId) throws IOException, DocumentException;

    String generateBill(String filePath, List<DemandNoticeDto> demandNoticeDtoList) throws IOException, DocumentException;

}
