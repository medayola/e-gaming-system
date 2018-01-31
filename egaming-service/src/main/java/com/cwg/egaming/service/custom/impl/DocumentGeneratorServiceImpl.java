package com.cwg.egaming.service.custom.impl;

import com.cwg.egaming.domain.dto.DocumentDto;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.custom.DocumentGeneratorService;
import com.cwg.egaming.service.custom.TemplateOperationService;
import com.cwg.egaming.service.dto.DemandNoticeDto;
import com.cwg.egaming.service.gen.DocumentService;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfCopy;
import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.tool.xml.Pipeline;
import com.itextpdf.tool.xml.XMLWorker;
import com.itextpdf.tool.xml.XMLWorkerHelper;
import com.itextpdf.tool.xml.html.Tags;
import com.itextpdf.tool.xml.parser.XMLParser;
import com.itextpdf.tool.xml.pipeline.css.CSSResolver;
import com.itextpdf.tool.xml.pipeline.css.CssResolverPipeline;
import com.itextpdf.tool.xml.pipeline.end.PdfWriterPipeline;
import com.itextpdf.tool.xml.pipeline.html.AbstractImageProvider;
import com.itextpdf.tool.xml.pipeline.html.HtmlPipeline;
import com.itextpdf.tool.xml.pipeline.html.HtmlPipelineContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 9/30/17
 */
@Service
public class DocumentGeneratorServiceImpl implements DocumentGeneratorService {

    private static Logger LOGGER = LoggerFactory.getLogger(DocumentGeneratorServiceImpl.class);

    @Autowired private DocumentService documentService;
    @Autowired private TemplateOperationService templateOperationService;

    @Value("${profile.image.path}")
    private String imagePath;

    @Value("${file.upload.path}")
    private String certificateOutputPath;

    @Value("${demand.notice.logo.filename}")
    private String companyLogo;

    @Value("${demand.notice.coalogo.filename}")
    private  String coaLogo;

    @Override
    public String generatePdf(String filePath, DocumentDto documentDto, boolean sendCertificate)
            throws IOException, DocumentException {

        LOGGER.info("*** Performing the neccessary checks to generate pdf ***");
        if(!Optional.ofNullable(filePath).isPresent() || !Optional.ofNullable(documentDto).isPresent()
                || filePath.isEmpty()) return null;

        String fileName = generateCertificate(filePath, documentDto.getId());


        return fileName;
    }

    @Override
    public String generateCertificate(String filePath, String documentId) throws IOException, DocumentException {

        /*if(!Optional.ofNullable(documentId).isPresent()) return null;
        LOGGER.info("File Path: {}", filePath);

        // Retrieve the Document
        com.cwg.cip.domain.Document policy = documentService.findByID(documentId);

        LOGGER.info("Finished Document Retrieval");
        if(!Optional.ofNullable(policy).isPresent()) return null;
        AppUser appUser = policy.getApplicationForm().getDocumentHolder().getAppUser();
        Address address = appUser.getAddress();

        // Retrieve the document type and it's associated template
        DocumentTypeTemplate documentTypeTemplate;
        Optional<List<DocumentTypeTemplate>> typeTemplateList = documentTypeTemplateService.getRepository()
                .findByPolicyType(policy.getPolicyType());

        // Check if no template was defined and use the default
        documentTypeTemplate = (!typeTemplateList.isPresent() || typeTemplateList.get().isEmpty())?
            documentTypeTemplateService.findByID(AppConstant.DocumentTemplate.SYSTEM_DEFAULT):
            typeTemplateList.get().get(0);

        LOGGER.info("*** Document Template Found? {}", Optional.ofNullable(documentTypeTemplate).isPresent());
        if(!Optional.ofNullable(documentTypeTemplate).isPresent()) return null;

        String backgroundImg = documentTypeTemplate.getTemplate().getBgImageName();
        boolean hasBackgroundImg = documentTypeTemplate.getTemplate().getHasBgImage();

        LOGGER.info("*** Preparing the Certificate details ***");
        String customerName = appUser.getAppUserDetail().getFirstName()+" "+appUser.getAppUserDetail().getLastName();
        String agentName = "";
        String certificateNumber = policy.getDocumentReference().toUpperCase(); // Call Certificate Number Generator
        String documentName = policy.getDocumentTitle();
        String policyNumber = policy.getDocumentNumber();
        String issueDate = AppConstant.dateFormatNoDate.format(policy.getIssuedDate());
        String expiryDate = AppConstant.dateFormatNoDate.format(policy.getExpiryDate());

        String consumerAddress = Optional.ofNullable(address).isPresent()?
                (address.getAddressLine1()+" "+address.getCity()):"";

        String extraData = "";  // Will be implemented as key,value array

        LOGGER.info("Issued Date {}, Expiry Date {}", issueDate, expiryDate);

        Map<String, Object> params = buildCertificateParameters(documentName, customerName, agentName,
                certificateNumber, policyNumber, consumerAddress,
                issueDate, expiryDate, extraData);


        String documentReference = policy.getDocumentReference();
        String fileName = new StringBuffer(documentReference)
                .append("_certificate.pdf").toString();

        Document document = new Document(PageSize.A4);
        PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(new StringBuffer(filePath)
                .append(certificateOutputPath)
                .append(fileName)
                .toString()));

        document.open();
        document.add(new Chunk(""));
        document = setDocumentProperties(document);

        Optional<String> templateOptional
                = templateOperationService.process(documentTypeTemplate.getTemplate(),  params);

        LOGGER.info("Template Ready? {}", templateOptional.isPresent());
        if(!templateOptional.isPresent()) return null;

       // LOGGER.info(templateOptional.get());

        getXmlParser(document, writer).parse(new StringReader(templateOptional.get()));
        if(hasBackgroundImg) addBackgroundImage(writer, filePath + backgroundImage + backgroundImg);
        document.close();

        LOGGER.info("Completed building the PDF file {}", fileName);
        return fileName;*/
        return "";
    }

    @Override
    public String generateBill(String filePath, List<DemandNoticeDto> demandNoticeDtoList)
            throws IOException, DocumentException {

        if(!Optional.ofNullable(filePath).isPresent()) return null;
        LOGGER.info("File Path: {}", filePath);

        String fileName = new StringBuffer(AppConstant.dateFormatNoDate2.format(ZonedDateTime.now()))
                .append("_bill.pdf").toString();

        String logo = new StringBuilder(filePath)
                .append(imagePath.substring(1))
                .append(File.separator)
                .append(companyLogo)
                .toString();


        String coa = new StringBuilder(filePath)
                .append(imagePath.substring(1))
                .append(File.separator)
                .append(coaLogo)
                .toString();

        String baseFilePath = new StringBuilder(filePath)
                .append(certificateOutputPath.substring(1))
                .append(File.separator)
                .toString();

        Document document = new Document();
        PdfCopy copy = new PdfCopy(document, new FileOutputStream(baseFilePath + fileName));

        document.open();
        document.add(new Chunk(""));
        document = setDocumentProperties(document);
        PdfReader reader;

        Optional<String> billTemplateOptional
                = templateOperationService.getDefaultTemplate(baseFilePath);

        if(!billTemplateOptional.isPresent()) {
            LOGGER.error("*** A problem occurred while retrieving the template file ***");
            return "";
        }

        String bill_template = billTemplateOptional.get();
        LOGGER.debug("Create the Receipt {}", demandNoticeDtoList);

        for (DemandNoticeDto cbd : demandNoticeDtoList) {

            LOGGER.info("cbd {}",cbd);
            LOGGER.info("logo {}",logo);
            String str = bill_template;

            str = str.replace("${business_name}", cbd.getBusinessName().replaceAll("\"",""))
                    .replace("${address}",  cbd.getAddress() != null?cbd.getAddress().replaceAll("\"",""):"")
                    .replace("${year_of_billing}", cbd.getYearOfBilling())
                    .replace("${tin}", cbd.getCustomerReferenceNumber())
                    .replace("${bill_issue_date}", cbd.getBillIssueDate())
                    .replace("${bill_number}", cbd.getBillNumber())
                    .replace("${item_code}", cbd.getCode().replaceAll("\"",""))
                    .replace("${logo}", logo)
                    .replace("${coaLogo}", coa);

            // Create the Line Item
            Map<String, Object> billLineItems = cbd.getLineItems();

            String lineItems = "";
            double totalAmount, subTotalAmount = 0.0;

            int rowNo = 1;

            for (Map.Entry<String, Object> bli : billLineItems.entrySet()) {
                if(Double.parseDouble(""+bli.getValue()) > 0.0) {
                    lineItems += "<tr class=\"item-row\">" +
                            "<td class=\"item-name\"><div class=\"delete-wpr\"><div>"
                            + (rowNo++) + ".</div><a class=\"delete\" href=\"javascript:;\" title=\"Remove row\"></a></div></td>"
                            + "<td class=\"description\" colspan=\"2\"><div>" + bli.getKey() + "</div></td>"
                            + "<td><span class=\"price\" colspan=\"2\" style='float: right'>" +
                            AppConstant.decimalFormat.format(Double.parseDouble("" + bli.getValue())) + "</span></td>"
                            + "</tr>";
                }

                subTotalAmount += Double.parseDouble(""+bli.getValue());
            }

            str = str.replace("<tr id='replace'></tr>", lineItems)
                    .replace("${sub_total_amount}", ""
                            + AppConstant.decimalFormat.format(Double.parseDouble(""+subTotalAmount)))
                    .replace("${total_amount}", ""
                            + AppConstant.decimalFormat.format(Double.parseDouble(""+subTotalAmount)));

            // Add to Pages
            //XMLWorkerHelper.getInstance().parseXHtml(writer, document, new StringReader(str));
            LOGGER.info(". ");

            reader = new PdfReader(createNewPage(str));
            copy.addDocument(reader);
            reader.close();
        }

        //XMLWorkerHelper.getInstance().parseXHtml(writer, document, new StringReader(str));
        document.close();

        LOGGER.info("Completed building the PDF file {}", fileName);
        return fileName;
    }

    private byte[] createNewPage(String html) throws IOException, DocumentException{
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        // step 1
        Document document = new Document();
        // step 2
        PdfWriter writer = PdfWriter.getInstance(document, baos);
        // step 3
        document.open();
        // step 4
        XMLWorkerHelper.getInstance().parseXHtml(writer, document, new StringReader(html));
        // step 5
        document.close();
        // return the bytes of the PDF
        return baos.toByteArray();
    }



    private Document setDocumentProperties(final Document document) {
        document.addTitle("LDCIP - Insurance Policy Certificate");
        document.addSubject("Policy Certificate");
        document.addKeywords("policy, certificate, lagos");
        document.addAuthor("LSC");
        document.addCreator("LSC");

        return document;
    }

    private XMLParser getXmlParser(Document document , PdfWriter writer){

        HtmlPipelineContext htmlContext = new HtmlPipelineContext(null);
        htmlContext.setTagFactory(Tags.getHtmlTagProcessorFactory());
        htmlContext.setImageProvider(new AbstractImageProvider() {
            public String getImageRootPath() {
                return "";
            }
        });

        CSSResolver cssResolver =
                XMLWorkerHelper.getInstance().getDefaultCssResolver(true);
        Pipeline<?> pipeline =
                new CssResolverPipeline(cssResolver,
                        new HtmlPipeline(htmlContext,
                                new PdfWriterPipeline(document, writer)));

        XMLWorker worker = new XMLWorker(pipeline, true);
        return new XMLParser(worker);

    }

    private void addBackgroundImage(PdfWriter writer, String bgImage) {
        PdfContentByte canvas = writer.getDirectContentUnder();
        Image image = null;
        try {
            image = Image.getInstance(bgImage);
            //image.scaleAbsolute(PageSize.A4.rotate());
            image.setAbsolutePosition(0, 0);
            canvas.addImage(image);
        } catch (BadElementException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (DocumentException e) {
            e.printStackTrace();
        }
    }

    private Map<String ,Object> buildCertificateParameters(String documentName, String customerName,
                                                           String agentName,
                                                           String certificateNumber,
                                                           String policyNumber,
                                                           String consumerAddress,
                                                           String issuedDate,
                                                           String expiryDate,
                                                           String extraData){

        LOGGER.debug("about to build parameter hashmap");
        Map<String, Object> params = new HashMap<>();


        params.put("document_name", documentName.toUpperCase());
        params.put("customer_name", customerName);
        params.put("agent_name", agentName);
        params.put("certificate_number", certificateNumber);
        params.put("policy_number", policyNumber);
        params.put("issue_date", issuedDate);
        params.put("customer_address", consumerAddress);
        params.put("expiry_date", expiryDate);

        return params;
    }
}
