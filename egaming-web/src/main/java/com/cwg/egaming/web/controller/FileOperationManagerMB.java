package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.FormData;
import com.cwg.egaming.domain.dto.FormDataDto;
import com.cwg.egaming.domain.dto.PolicyTypeDto;
import com.cwg.egaming.service.custom.FileUploadManagerService;
import com.cwg.egaming.service.exception.DataUploadException;
import com.cwg.egaming.web.util.BaseBackingBean;
import lombok.Getter;
import lombok.Setter;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
import org.primefaces.model.UploadedFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.io.*;
import java.util.List;
import java.util.Optional;


/**
 *	FileOperationManager by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
@Component
@Scope("view")
public class FileOperationManagerMB extends BaseBackingBean implements Serializable {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(FileOperationManagerMB.class);

    @Autowired FileUploadManagerService fileUploadManagerService;

    @Getter@Setter private StreamedContent streamedFile;
    @Setter@Getter private UploadedFile file;
    @Setter@Getter private PolicyTypeDto policyTypeDto;
    @Setter@Getter private List<FormDataDto> formDataList;

    @Value("${file.upload.temp.path}")
    private String fileUploadTemPath;

    public void downloadFile(PolicyTypeDto policyTypeDto) {
        LOGGER.info("You Have selected the Document {}", policyTypeDto.getName());

        Optional<String> filePath
                = fileUploadManagerService.generateDownloadbleDocument(
                policyTypeDto,
                getWebAppFilePath("/"));
        if(!filePath.isPresent()) {
            redirect("/"); // Define appropriate error page
            return;
        }

        try {

            InputStream stream = new FileInputStream(filePath.get());

            LOGGER.info("About Downloading Document Type {} with Name {}", filePath , policyTypeDto.getName());

            streamedFile = new DefaultStreamedContent(stream,
                    "application/vnd.ms-excel",
                    policyTypeDto.getName()+"_template.xls");

        }catch(Exception ex) {
            ex.printStackTrace();
            return;
        }
    }

    public void downloadPdf(String fileName) {
        LOGGER.info("You Have selected the file  Name {}", fileName);

        String filePath
                = new StringBuilder(getWebAppFilePath("/"))
                .append("resources/files/")
                .append(fileName)
                .toString();

        try {

            InputStream stream = new FileInputStream(filePath);

            LOGGER.info("About Downloading Bill {} ", filePath);

            streamedFile = new DefaultStreamedContent(stream,"application/pdf", fileName);

        }catch(Exception ex) {
            ex.printStackTrace();
            return;
        }
    }

    public void uploadFile(FileUploadEvent event) {
        file = event.getFile();

        String path = new StringBuffer(getWebAppFilePath("/"))
                .append(fileUploadTemPath.substring(1))
                .append("/")
                .toString();

        LOGGER.info("****** Path {} == {} ***********", path, policyTypeDto.getName());

        if(file != null) {
            LOGGER.info("Start Uploading...");
            try {
                // Declare and retrieve the IO resource
                InputStream is = file.getInputstream();
                Optional<List<FormDataDto>> listOptional = fileUploadManagerService.uploadBatchDocument(policyTypeDto, is,
                        new StringBuffer(path).append(file.getFileName()).toString());

                LOGGER.info("*************** Built {} User Entry (ies) **************",
                        listOptional.isPresent()?listOptional.get().size():"No Content for");
                if(!listOptional.isPresent() || listOptional.get().isEmpty()) return;

                formDataList = listOptional.get();

                formDataList.forEach(fdl -> LOGGER.info("{}", fdl));


            }catch(DataUploadException due) {
                addErrorMessage(due.getMessage());
                LOGGER.error("Upload Error: {}", due.getMessage());
            }catch(IOException ioe) {
                ioe.printStackTrace();
            }catch(Exception ioe) {
                ioe.printStackTrace();
            }
            LOGGER.info(": Finished Uploading...");
            // Cleanup the temp file created
            (new File(path+file.getFileName())).delete();

        }
    }

    public void onUploadDocumentType(PolicyTypeDto policyTypeDto) {this.policyTypeDto = policyTypeDto;}

}