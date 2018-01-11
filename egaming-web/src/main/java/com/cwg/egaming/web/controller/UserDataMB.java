package com.cwg.egaming.web.controller;


import com.cwg.egaming.domain.UploadedDocument;
import com.cwg.egaming.domain.dto.FormDataDto;
import com.cwg.egaming.service.custom.UserDataOperationService;
import com.cwg.egaming.web.util.BaseBackingBean;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.html.simpleparser.HTMLWorker;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.tool.xml.Pipeline;
import com.itextpdf.tool.xml.XMLWorker;
import com.itextpdf.tool.xml.XMLWorkerHelper;
import com.itextpdf.tool.xml.css.CssFile;
import com.itextpdf.tool.xml.css.StyleAttrCSSResolver;
import com.itextpdf.tool.xml.exceptions.CssResolverException;
import com.itextpdf.tool.xml.html.Tags;
import com.itextpdf.tool.xml.parser.XMLParser;
import com.itextpdf.tool.xml.pipeline.css.CSSResolver;
import com.itextpdf.tool.xml.pipeline.css.CssResolverPipeline;
import com.itextpdf.tool.xml.pipeline.end.PdfWriterPipeline;
import com.itextpdf.tool.xml.pipeline.html.HtmlPipeline;
import com.itextpdf.tool.xml.pipeline.html.HtmlPipelineContext;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.io.FileUtils;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
import org.primefaces.model.UploadedFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import javax.faces.context.FacesContext;
import java.io.*;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;


/**
 * Created by Abiodun.Ayeola on 7/11/2017.
 */
@Component
@Scope("view")
public class UserDataMB extends BaseBackingBean implements Serializable {

    private  static  final Logger LOGGER = LoggerFactory.getLogger(UserDataMB.class);
    private  static final String ENTITY_URL = "/app/setting/policy/type";
    private static final String RECEIPT_URL ="/app/setting/policy";

    @Autowired
    private UserDataOperationService userDataOperationService;
    @Getter@Setter private FormDataDto formData;
    @Getter@Setter private FormDataDto selectedFormData;
    @Getter@Setter private List<FormDataDto> formDataDtoList;
    @Getter@Setter private String searchEntry;
    @Getter@Setter private UploadedFile uploadedFile;
    @Getter@Setter private String fileName;
    @Getter@Setter private StreamedContent streamedContent;
    @Getter@Setter private String policyNumber="EGNBSFX-966394761195551";
    @Getter@Setter private String policyType="Builder Liability";
    @Getter@Setter private String policyHolder="Niger Insurance";
    @Getter@Setter private BigDecimal totalAmount= new BigDecimal(12000000);
    @Getter@Setter private String totalString="Twelve Million Naira Only";
    SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/YY HH:mm:ss");
    @Getter@Setter private String currentDate = sdf.format(new Date());;

    public void redirectToPage(final String pageType){
        switch (pageType){
            case "LIST": redirect(ENTITY_URL + "list");
            break;
            case "NEW" : redirect(ENTITY_URL +"/new");
            break;
            case "RECEIPT":redirect(RECEIPT_URL+"/receipt");
            case "EDIT":{
                String entityId = "userData";
                redirect(ENTITY_URL+"/edit"+entityId);
            }
            break;
        }
    }

    public void initList(){
        this.formData = FormDataDto.builder().build();
        if (userDataOperationService!=null){
            Optional<List<FormDataDto>> listOptional = userDataOperationService.getUserDataByUser(getCurrentAppUserDto().getCurrentUserId());
            this.formDataDtoList = (listOptional.isPresent())?listOptional.get():new ArrayList<>();

        }
    }

    public void sendPolicy(FormDataDto formDataDto){
        if (formDataDto == null)
            return;
        LOGGER.info("Selected Policy : {}",formDataDto.getFormReferenceNumber());
        this.selectedFormData = formDataDto;
        addInfoMessage("Policy sent successfully");
    }

    public void onPolicySelected(FormDataDto formDataDto){
        if (formDataDto == null)
            return;
        LOGGER.info("Selected Policy : {}",formDataDto.getFormReferenceNumber());
        this.selectedFormData = formDataDto;
    }



    public void createPDF(FormDataDto formDataDto) throws DocumentException, CssResolverException {
        FacesContext context = FacesContext.getCurrentInstance();


        String filePath2 = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/resources/receipt");
        String filePath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/receipt/");
        String logoPath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/resources/images");
        String newPath = filePath + File.separator;
        fileName = formDataDto.getFormReferenceNumber()+".pdf";

        try {
            String htmlString2 = FileUtils.readFileToString(new File(filePath2 + File.separator + "index.html"));
            FileOutputStream fileOutputStream = new FileOutputStream(newPath + File.separator + fileName, true);
            String htmlstring = "";// context.getExternalContext()
            // .getRequestParameterMap().get("testForm:htmlstring");

            InputStream htmlpathtest = Thread.currentThread()
                    .getContextClassLoader()
                    .getResourceAsStream("/resources/receipt/index.html");

            //htmlstring = //CharStreams.toString(new InputStreamReader(htmlpathtest, Charsets.UTF_8));
            htmlstring = "<html>\n" +
                    "\n" +
                    "<head>\n" +
                    "    <style type=\"text/css\">\n" +
                    "        osato{\n" +
                    "            background-image: url(\"/"+logoPath+"/policylogoreceipt.png\");\n" +
                    "            background-position: center;\n" +
                    "            width: 596px;\n" +
                    "            height: 500px;\n" +
                    "            padding: 72px;\n" +
                    "            border: solid thin #000;\n" +
                    "            margin: 0;\n" +
                    "            background-repeat: no-repeat;\n" +
                    "\n" +
                    "        }\n" +
                    "\n" +
                    "        .trial{\n" +
                    "\n" +
                    "\n" +
                    "            align-items: center;\n" +
                    "            width: 300px;\n" +
                    "            height: 200px;\n" +
                    "            padding: 72px;\n" +
                    "\n" +
                    "\n" +
                    "        }\n" +
                    "    </style>\n" +
                    "</head>\n" +
                    "\n" +
                    "\n" +
                    "<body>\n" +
                    "    <form action=\"action_page.php\">\n" +
                    "        <div style=\"\n" +
                    "            background-image: url(/"+logoPath+"/policylogoreceipt.png);\n" +
                    "            background-position: center;\n" +
                    "            width: 596px;\n" +
                    "            height: 500px;\n" +
                    "            padding: 72px;\n" +
                    "            border: solid thin #000;\n" +
                    "            margin: 0;\n" +
                    "            background-repeat: no-repeat;\"  >\n" +
                    "\n" +
                    "\n" +
                    "            <div id=\"header\" style = \"width: 100%;height:30%;\">\n" +
                    "                <div style = \"width: 25%; float:left;\">\n" +
                    "                    <img src=\"/"+logoPath+"/logo1.png\" alt=\"LDCIPimage\" width=\"100\" height=\"70\"/>\n" +
                    "                </div>\n" +
                    "                <div style =\"width: 50%; float:left\">\n" +
                    "                    <p style = \"text-align: center; font-weight: bold; margin-top:8%;\">LAGOS STATE DIGITALIZED COMPULSORY INSURANCE</p>\n" +
                    "\n" +
                    "                </div>\n" +
                    "                <div style =\"width: 25%; float:left;\">\n" +
                    "                    <p style = \"text-align:center;font-weight: bold; margin-top:60%\">Receipt#:  </p>\n" +
                    "                </div>\n" +
                    "\n" +
                    "            </div>\n" +
                    "            <!---End of header-->\n" +
                    "            <div id =\"header_section\" style =\"width :100%;height:20%;\">\n" +
                    "                <p style= \"text-align: right;width :100%; \">Date: ___________</p>\n" +
                    "            </div>\n" +
                    "            <!---end of header_section-->\n" +
                    "            <div id =\"datacapture\" style = \"width:90%; height:10%;\">\n" +
                    "                <p style =\"text-align: left; width:100%;\">POLICY NUMBER: ________________________________________________</p>\n" +
                    "                <p style =\"text-align: left; width:100%;\">POLICY TYPE: ___________________________________________________</p>\n" +
                    "                <p style =\"text-align: left; width:100%;\">POLICY HOLDER: ________________________________________________</p>\n" +
                    "                <p style =\"text-align: left; width:100%;\">AMOUNT PAID: __________________________________________________</p>\n" +
                    "                <p style =\"text-align: left; width:100%;\">AMOUNT IN WORDS: _____________________________________________</p>\n" +
                    "            </div>\n" +
                    "            <!--end of datacapture-->\n" +
                    "\n" +
                    "            <div id=\"footer\" style =\"width:100%; height:90%;padding-top: 32% \">\n" +
                    "                <p style =\"text-align: center;  width:100%;border-top: solid thin #cecece; padding-top: 2%\">&trade;LDCIP</p>\n" +
                    "            </div>\n" +
                    "\n" +
                    "            <!--End of Footer-->\n" +
                    "\n" +
                    "        </div>\n" +
                    "    </form>\n" +
                    "\n" +
                    "    <!--End of container-->\n" +
                    "\n" +
                    "</body>\n" +
                    "\n" +
                    "</html>";

            String htmlStyle = "<style type=\"text/css\">\n" +
                    "        .osato{\n" +
                    "            background-image: url(\"/"+logoPath+"/policylogoreceipt.png\");\n" +
                    "            background-position: center;\n" +
                    "            width: 596px;\n" +
                    "            height: 500px;\n" +
                    "            padding: 72px;\n" +
                    "            border: solid thin #000;\n" +
                    "            margin: 0;\n" +
                    "            background-repeat: no-repeat;\n" +
                    "\n" +
                    "        }\n" +
                    "\n" +
                    "        .trial{\n" +
                    "\n" +
                    "\n" +
                    "            align-items: center;\n" +
                    "            width: 300px;\n" +
                    "            height: 200px;\n" +
                    "            padding: 72px;\n" +
                    "\n" +
                    "\n" +
                    "        }\n" +
                    "    </style>";

            InputStream is = new ByteArrayInputStream(htmlstring.getBytes());
            //ByteArrayOutputStream baos = new ByteArrayOutputStream();

            // step 1
            Document document = new Document();

            // step 2
            PdfWriter writer = PdfWriter.getInstance(document, fileOutputStream);

            writer.setInitialLeading(12.5f);

            // step 3
            document.open();

            HtmlPipelineContext htmlContext = new HtmlPipelineContext(null);

            htmlContext.setTagFactory(Tags.getHtmlTagProcessorFactory());

            // CSS
            CSSResolver cssResolver = new StyleAttrCSSResolver();
//            InputStream csspathtest = Thread.currentThread()
//                    .getContextClassLoader()
//                    .getResourceAsStream("input/index.css");
            InputStream cssStream = new ByteArrayInputStream(htmlStyle.getBytes());
            CssFile cssfiletest = XMLWorkerHelper.getCSS(cssStream);
            cssResolver.addCss(cssfiletest);

            Pipeline<?> pipeline = new CssResolverPipeline(null,
                    new HtmlPipeline(htmlContext, new PdfWriterPipeline(document, writer)));

            XMLWorker worker = new XMLWorker(pipeline, true);
            XMLParser p = new XMLParser(worker);
            p.parse(is);//new FileInputStream("results/demo2/walden.html"));

            // step
            document.close();

            context.responseComplete();
            displayReceipt(fileName);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (DocumentException e) {
            e.printStackTrace();
        }catch (Exception ex){

        }
    }


    public void downloadReceipt(FormDataDto formDataDto){
        try {
            String filePath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/receipt/");
            String logoPath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/resources/images");
            String filePath2 = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/resources/receipt");

           String htmlString = "<!DOCTYPE html>\n" +
                   "<html>\n" +
                   "<body class=\"trial\">\n" +
                   "<style>\n" +
                   "    .osato{\n" +
                   "        background-image: url(\"/"+logoPath+"/policylogoreceipt.png\");\n" +
                   "        background-position: center;\n" +
                   "        width: 596px;\n" +
                   "        height: 500px;\n" +
                   "        padding: 72px;\n" +
                   "        border: solid thin #000;\n" +
                   "        margin: 0;\n" +
                   "        background-repeat: no-repeat;\n" +
                   "\n" +
                   "    }\n" +
                   "\n" +
                   "    .trial{\n" +
                   "\n" +
                   "\n" +
                   "        align-items: center;\n" +
                   "        width: 300px;\n" +
                   "        height: 200px;\n" +
                   "        padding: 72px;\n" +
                   "\n" +
                   "\n" +
                   "    }\n" +
                   "</style>\n" +
                   "\n" +
                   "\n" +
                   "\n" +
                   "\n" +
                   "<div class=\"osato\"  >\n" +
                   "\n" +
                   "\n" +
                   "    <div id=\"header\" style = \"width: 100%;height:30%;\">\n" +
                   "        <div style = \"width: 25%; float:left;\">\n" +
                   "            <img src=\""+logoPath+"/logo1.png\" alt=\"LDCIPimage\" width=\"100\" height=\"70\"/>\n" +
                   "        </div>\n" +
                   "        <div style =\"width: 50%; float:left\">\n" +
                   "            <p style = \"text-align: center; font-weight: bold; margin-top:8%;\">LAGOS STATE DIGITALIZED COMPULSORY INSURANCE</p>\n" +
                   "\n" +
                   "        </div>\n" +
                   "        <div style =\"width: 25%; float:left;\">\n" +
                   "            <p style = \"text-align:center;font-weight: bold; margin-top:60%\">Receipt#:  </p>\n" +
                   "        </div>\n" +
                   "\n" +
                   "    </div>\n" +
                   "    <!---End of header-->\n" +
                   "    <div id =\"header_section\" style =\"width :100%;height:20%;\">\n" +
                   "        <p style= \"text-align: right;width :100%; \">Date: ___________</p>\n" +
                   "    </div>\n" +
                   "    <!---end of header_section-->\n" +
                   "    <div id =\"datacapture\" style = \"width:90%; height:10%;\">\n" +
                   "        <p style =\"text-align: left; width:100%;\">POLICY NUMBER: ________________________________________________</p>\n" +
                   "        <p style =\"text-align: left; width:100%;\">POLICY TYPE: ___________________________________________________</p>\n" +
                   "        <p style =\"text-align: left; width:100%;\">POLICY HOLDER: ________________________________________________</p>\n" +
                   "        <p style =\"text-align: left; width:100%;\">AMOUNT PAID: __________________________________________________</p>\n" +
                   "        <p style =\"text-align: left; width:100%;\">AMOUNT IN WORDS: _____________________________________________</p>\n" +
                   "    </div>\n" +
                   "    <!--end of datacapture-->\n" +
                   "\n" +
                   "    <div id=\"footer\" style =\"width:100%; height:90%;padding-top: 32% \">\n" +
                   "        <p style =\"text-align: center;  width:100%;border-top: solid thin #cecece; padding-top: 2%\">LDCIP</p>\n" +
                   "    </div>\n" +
                   "\n" +
                   "    <!--End of Footer-->\n" +
                   "\n" +
                   "</div>\n" +
                   "\n" +
                   "<!--End of container-->\n" +
                   "\n" +
                   "\n" +
                   "\n" +
                   "\n" +
                   "\n" +
                   "\n" +
                   "\n" +
                   "</body>\n" +
                   "</html>\n";



            String newPath = filePath + File.separator;
            fileName = formDataDto.getFormReferenceNumber()+".pdf";
            FileOutputStream fileOutputStream = new FileOutputStream(newPath + File.separator + fileName, true);
            Document document = new Document();
            //document.setHtmlStyleClass(htmlStyle);
            PdfWriter pdf = PdfWriter.getInstance(document,fileOutputStream);


            document.open();
            HTMLWorker htmlWorker = new HTMLWorker(document);
            htmlWorker.parse(new StringReader(htmlString));
            document.close();
            fileOutputStream.close();
            policyNumber = formDataDto.getFormReferenceNumber();
            policyHolder = formDataDto.getPolicyName();
            redirectToPage("RECEIPT");
            //displayReceipt(fileName);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (DocumentException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void displayReceipt(String fileName) {
        try {
            LOGGER.info("==============READING FILE FROM SERVER======================");
            try {
                InputStream inputStream = FacesContext.getCurrentInstance().getExternalContext().getResourceAsStream("/receipt/"+fileName);
                streamedContent = new DefaultStreamedContent(inputStream, "pdf", fileName);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } catch (NullPointerException ex) {
            addErrorMessage("Please select the document you want to download");
            ex.printStackTrace();
            redirectToPage("DOWNLOAD");
        }
    }

    public void deleteReceipt(String filePath,String fileName){
        File file = new File(filePath + fileName);
        if (file.exists()){
            file.delete();
        }
    }

    public void downloadPolicy() {
        try {
            LOGGER.info("==============READING FILE FROM DATABASE AND DISPLAY IT======================");
            UploadedDocument uploadedDocument = null;
            fileName = uploadedDocument.getName() + "." + uploadedDocument.getExtension();
            byte[] fileContent = uploadedDocument.getFileDocument();
            try {
                InputStream inputStream = new ByteArrayInputStream(fileContent);
                streamedContent = new DefaultStreamedContent(inputStream, uploadedDocument.getExtension(), fileName);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } catch (NullPointerException ex) {
            addErrorMessage("Please select the document you want to download");
            redirectToPage("DOWNLOAD");
        }
    }

    public void filterList(){
        if (searchEntry == null || searchEntry.isEmpty()){
            initList();
            return;
        }

        Optional<List<FormDataDto>> formDataDtoList = userDataOperationService.getUserDataByUser(getCurrentAppUserDto().getCurrentUserId());
        this.formDataDtoList = formDataDtoList.get();
    }
}
