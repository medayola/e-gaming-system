package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.dto.DocumentDto;
import com.cwg.egaming.service.custom.DocumentOperationService;
import com.cwg.egaming.service.dto.DocumentSearchResultDto;
import com.cwg.egaming.web.util.BaseBackingBean;
import lombok.Getter;
import lombok.Setter;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.UnselectEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


/**
 *	BankController by JCodeGenTool v1.2
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * 
 */
@Component
@Scope("view")
public class DocumentMB extends BaseBackingBean implements Serializable {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(DocumentMB.class);
    private  static final String ENTITY_URL = "/app/document/list";


    @Autowired
    DocumentOperationService documentOperationService;

    @Value("${secured.payment.receipt.url}")
    private String receiptUrl;

    @Value("${license.url}")
    private String certificateUrl; // = "/app/document/policy_certificate?trn=";

    @Value("${demand.notice.logo.filename}")
    private String companyLogo;

    @Value("${qr.license.validator.url}")
    private String qrValidatorUrl;

    @Getter@Setter private DocumentDto documentDto;
    @Getter@Setter private DocumentDto selectedDocumentDto;
    @Getter@Setter private List<DocumentDto> documentDtoList;
    @Getter@Setter private List<DocumentDto> selectedDocumentDtoList;

    @Getter@Setter private List<DocumentSearchResultDto> documentSearchDtoList;
    @Getter@Setter private List<DocumentSearchResultDto> selectedDocumentSearchDtoList;

    @Getter@Setter private String  documentId;
    @Getter@Setter private DocumentSearchResultDto  documentSearchResultDto;
    @Getter@Setter private boolean newAndEditBtn = true;
    @Getter@Setter private String searchEntry;
    @Getter@Setter private String companyLogoName;

    @Getter@Setter private String qrUrl;


    /************************************************
    * Programmatic Page Flow Implementation
    * @param pageType
    ************************************************/
    public void redirectToPage( final String pageType ){
        switch (pageType){
            case "LIST": redirect(ENTITY_URL + "/list");
            break;
            case "NEW": redirect(ENTITY_URL + "/new");
            break;
            case "EDIT": {
                String entityId = (selectedDocumentDto != null)
                ?selectedDocumentDto.getId()
                :"";
                redirect(ENTITY_URL + "/edit/" + entityId);
            }
            break;
        }
    }


    /****************************************************
    * Page Initialization Activity
    ***************************************************/
    public void initList(){
        if(documentOperationService != null) {
            Optional<List<DocumentSearchResultDto>> documentDtoOptional = documentOperationService
                    .retrieveDocumentByHolderId(getCurrentAppUserDto().getCurrentUserId());

            this.documentSearchDtoList = (documentDtoOptional.isPresent())? documentDtoOptional.get():new ArrayList<>();

            /*Optional<List<DocumentDto>> documentDtoOptional = documentOperationService
                    .retrieveDocumentByHolder(getCurrentAppUserDto().getCurrentUserId());

            this.documentDtoList = (documentDtoOptional.isPresent())? documentDtoOptional.get():new ArrayList<>();
            */

        }
    }


    /********************************************
    *  Page Action Implementations
    ********************************************/
    /*public void saveNewEntity(){
        if(bankOperationService != null && this.bankDto != null){
            try {
                // Save New Bank Record
                LOGGER.info("[{}]: Saving Bank ");
                Optional<BankDto> entity = bankOperationService
                        .createNewBank(bankDto, getCurrentAppUserDto());
                if(entity != null){
                    addInfoMessage("The New Bank Details was Successfully Created!");
                    redirectToPage("LIST");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void saveUpdatedEntity(){
        if(bankOperationService != null && this.bankDto != null){
            try {

                LOGGER.info("[{}]: Updating Bank ");
                Optional<BankDto> entity = bankOperationService.modifyBank(
                        bankDto,
                        getCurrentAppUserDto());
                if(entity != null){
                    addInfoMessage("The Bank Details was Successfully Updated!");
                    redirectToPage("LIST");
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }*/

    /*************************************************
    * Event Handlers
    * @param
    **************************************************/

    public void onDocumentSelected(DocumentDto documentDto) {
        LOGGER.info("*** Selected Document with title {}", documentDto.getDocumentTitle());
        this.documentDto = documentDto;
        redirect(receiptUrl + encryptAndEncodeItem(documentDto.getDocumentNumber()));
    }

    public void onCertificateSelected(DocumentDto documentDto, int ACTION_TYPE) {
        LOGGER.info("*** Selected Certificate with title {}", documentDto.getDocumentTitle());
        this.documentDto = documentDto;
        redirect(certificateUrl + documentDto.getApplicationFormId());
    }

    public void retrievePolicy() {
        LOGGER.info("*** User Entered  policy number {}", searchEntry);
        Optional<DocumentSearchResultDto> documentDtoOptional
                = documentOperationService.retrieveDocumentByDocumentNumber(searchEntry);

        this.documentSearchResultDto = documentDtoOptional.isPresent()?documentDtoOptional.get():null;
    }

    public void retrieveDocumentById() {
        LOGGER.info("*** Document encrypted Number {}", documentId);
        Optional<DocumentSearchResultDto> documentDtoOptional
                = documentOperationService.retrieveDocumentByDocumentNumber(decryptAndDecodeItem(documentId));

        this.documentSearchResultDto = documentDtoOptional.isPresent()?documentDtoOptional.get():null;
        companyLogoName = companyLogo;
        qrUrl = qrValidatorUrl + documentId;
    }



    public void onRowSelect(SelectEvent event) {}

    public void onRowUnselect(UnselectEvent event) {}

   /* public void filterList() {

        if(searchEntry == null || searchEntry.isEmpty()) {
            initList();
            return;
        }

        Optional<List<BankDto>> banks = bankOperationService.searchForBank(searchEntry);

        this.bankDtoList = banks.get();
    }*/
}