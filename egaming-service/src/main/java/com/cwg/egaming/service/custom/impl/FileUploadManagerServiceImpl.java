package com.cwg.egaming.service.custom.impl;

import com.cwg.egaming.domain.dto.FormDataDto;
import com.cwg.egaming.domain.dto.PolicyTypeDto;
import com.cwg.egaming.service.custom.FileUploadManagerService;
import com.cwg.egaming.service.custom.TemplateOperationService;
import com.cwg.egaming.service.custom.UtilOperationService;
import com.cwg.egaming.service.dto.CustomFormDto;
import com.cwg.egaming.service.dto.FormControl;
import com.cwg.egaming.service.dto.FormGroup;
import com.cwg.egaming.service.exception.DataUploadException;
import com.cwg.egaming.service.gen.FormElementDefinitionService;
import org.apache.poi.hssf.usermodel.HSSFRichTextString;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.*;

/**
* @author : Josiah Adetayo
* @email : josiah.adetayo@cwg-plc.com, j.adetayo@bcs.org.uk
* @created : Jul 3, 2015 9:32:09 AM
*
*/

@Service
public class FileUploadManagerServiceImpl implements FileUploadManagerService {
	
	Logger LOGGER = LoggerFactory.getLogger(FileUploadManagerService.class);

	@Autowired private UtilOperationService utilOperationService;
	@Autowired private TemplateOperationService templateOperationService;
	@Autowired private FormElementDefinitionService formElementDefinitionService;

	@Value("${profile.image.path}")
	private String IMAGE_PATH;// = "resources/main/images/permitlogo";

	@Value("${file.upload.path}")
	private String FILE_PATH;

	private List<FormDataDto> formDataList;
	int rowNum = 0;
	int colNum  = 0;
	int sheetIndex  = 0;
	int formsSectionCount = 0;

	@Override
	public Optional<String> saveSelectedFile(InputStream inpustream, String rootPath, String name, final String fileExt)
			throws Exception {

		if(name == null) return Optional.empty();

		name = getStrippedProfileName(name);

		String finalFileName = name;

		byte[] data = new byte[1024]; //Load 1KB at every read
		
		// Create a File Directory
		File directory = new File(rootPath + IMAGE_PATH + File.separator + name);
		LOGGER.info("**********  "+directory.getAbsolutePath());

	   	try {
	   		// Declare and retrieve the IO resource
	   		FileOutputStream fos = new FileOutputStream(directory.getAbsolutePath() + "_logo" + fileExt);

			LOGGER.info("****************** Writing to the specified folder ******************************");
	   		while(inpustream.read(data) != -1) {
	   			fos.write(data); // Write to file in temporary location
	   		}
	   		fos.flush();
	   		fos.close();
	   		inpustream.close();

			finalFileName += "_logo" + fileExt;

			return Optional.of(finalFileName);
	   		
	   	}catch(IOException ioe) {
	   		ioe.printStackTrace();
	   		return Optional.empty();
	   	}
	}

	private String getStrippedProfileName(String name) {
		int index = name.indexOf(".");
		return name.substring(0, index).replace("@","");
	}

	@Override
	public Optional<String> saveUploadedFile(InputStream inputStream, String rootPath, String name, String fileExt) throws Exception {
		LOGGER.info("....................About Saving the File Upload............");

		String finalFileName= name;
		byte[] data= new byte[1024];

		File directory= new File(rootPath + FILE_PATH + File.separator + name);

		LOGGER.info("..................... File Directory is ...................{} ", directory.getAbsolutePath());

		try{
			FileOutputStream fos= new FileOutputStream(directory.getAbsolutePath() + "_pdf" + fileExt ,true);
			LOGGER.info(".................File Output Stream...............{} ", fos);
			while(inputStream.read(data) != -1) {
				fos.write(data); // Write to file in temporary location
			}
			fos.flush();
			fos.close();
			inputStream.close();

			finalFileName += "_pdf" + fileExt;

			LOGGER.info("..............Final File Name................{} ", finalFileName);
			return Optional.of(finalFileName);

		}
		catch (IOException e){
			LOGGER.info("Exception Occurred While Uploading the File..............");
			e.printStackTrace();
			return Optional.empty();
		}

	}

	@Override
	public String retrieveFileByName(String path, String name) throws Exception {
		// Create a File Directory
		File directory = new File(path + File.separator + IMAGE_PATH + File.separator + name);
		LOGGER.info(directory.getAbsolutePath());
		
		if(directory.exists()) {
			String[] files = directory.list();
			LOGGER.info("================ Retrieved Files: "+(files != null && files.length > 0?files[0]:"../default.jpg"));
			return name + File.separator + (files != null && files.length > 0?files[0]:"../default.jpg");
		}
		return "default.jpg";
	}

	@Override
	public Optional<String> saveSelectedImageFile(InputStream inputstream, String rootPath, String fileName, String fileExt)
			throws Exception {

		if(fileName == null) return Optional.empty();

		String finalFileName = fileName;

		byte[] data = new byte[1024]; //Load 1KB at every read

		// Create a File Directory
		File newFile = new File(rootPath + File.separator + finalFileName);
		LOGGER.info("**********  "+newFile.getAbsolutePath());

		try {
			// Declare and retrieve the IO resource
			FileOutputStream fos = new FileOutputStream(newFile.getAbsolutePath() + fileExt);

			LOGGER.info("****************** Writing company logo to the specified folder ******************************");
			while(inputstream.read(data) != -1) {
				fos.write(data); // Write to file in temporary location
			}
			fos.flush();
			fos.close();
			inputstream.close();

			finalFileName += fileExt;

			return Optional.of(finalFileName);

		}catch(IOException ioe) {
			ioe.printStackTrace();
			return Optional.empty();
		}
	}

	@Override
	public Optional<String> saveSelectedDocument(final InputStream inputStream, final String rootPath,
										  final String newFileName, final String oldFileName) throws Exception {

		byte[] data = new byte[1024];
		LOGGER.info("Uploading File to {}", rootPath);

		File fileStructure = new File(rootPath);
		// Check if the directory already exist
		if (!fileStructure.exists() && !fileStructure.isDirectory())
			fileStructure.mkdir();

		// Create the new file container
		File newFile = new File(rootPath + File.separator + newFileName);
		if(newFile.exists()) return Optional.empty();

		try {
			FileOutputStream fileOutputStream =
					new FileOutputStream(newFile, true);

			LOGGER.info("==================== WRITING FILE TO THE TEMP FOLDER ===================");
			while (inputStream.read(data) != -1) {
				fileOutputStream.write(data);
			}
			fileOutputStream.flush();
			fileOutputStream.close();
			inputStream.close();


			if (new File(rootPath + File.separator + oldFileName).delete())
				LOGGER.info("**** Deleted the old file {} ****", oldFileName);

			LOGGER.info("============== FILE WAS SUCCESSFULLY WRITTEN TO THE TEMP FOLDER ===============");
		}catch (Exception ex) {
			ex.printStackTrace();
			return Optional.empty();
		}

		return Optional.of(newFile.getName());
	}

	@Override
	public Optional<String> generateDownloadbleDocument(PolicyTypeDto policyTypedto, String filePath) {
		if (!Optional.ofNullable(policyTypedto).isPresent() || !Optional.ofNullable(filePath).isPresent())
			return Optional.empty();

		// Retrieve the Form Template Details
		Optional<CustomFormDto> customFormDto
				= templateOperationService.getFormElementDefinition(policyTypedto.getId());
		if (!customFormDto.isPresent()) return Optional.empty(); // Throw NoFormTemplateFoundException

		// Convert to Jason
		List<FormGroup> formGroups =
				utilOperationService.generateFormGroupObjectFromJson(customFormDto.get()
						.getFormElementDefinitionDto()
						.getTemplateDefinition());

		HSSFWorkbook workbook = new HSSFWorkbook();

		try {

			formGroups.forEach(fg -> {
				// Create different worksheet for each FormGroup or Section
				HSSFSheet workSheet = workbook.createSheet(fg.getHeaderTitle());
				rowNum = 0;
				colNum = 0;

				// Create the column headings
				HSSFRow headerRow = workSheet.createRow((short) rowNum);

				fg.getFormControls().forEach(formControl -> {
						headerRow.createCell((short) colNum++)
								.setCellValue(new HSSFRichTextString(formControl.getLabel()));
				});
			});

			String fileStr = new StringBuffer(filePath)
					.append(policyTypedto.getName().replaceAll("[^a-zA-Z0-9]", " "))
					.append(".xls")
					.toString();

			OutputStream out = new FileOutputStream(fileStr, true);

			workbook.write(out);

			out.close();
			//workbook.close();

			return Optional.of(fileStr);

		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}

		return Optional.empty();
	}

	@Override
	public Optional<List<FormDataDto>> uploadBatchDocument(PolicyTypeDto policyTypedto, InputStream is, String filePath)
			throws IOException, DataUploadException {

		LOGGER.info("*** About validating Dynamic Form Upload Details ***");
		if(!Optional.ofNullable(policyTypedto).isPresent()
				|| !Optional.ofNullable(is).isPresent()
				|| !Optional.ofNullable(filePath).isPresent())
			throw new DataUploadException("There's No File to Upload!");

		byte[] data = new byte[1024]; //Load 1KB at every read

		FileOutputStream fos = new FileOutputStream(filePath,true);

		LOGGER.info("****************** Writing to the root folder [{}] ************************", filePath);
		while(is.read(data) != -1) {
			fos.write(data); // Write to file in temporary location
		}
		fos.flush();
		fos.close();
		is.close();
		LOGGER.info("****************** Finished Writing to the root folder [{}] *****************", filePath);

		// Retrieve the Form Template Details
		Optional<CustomFormDto> customFormDto
				= templateOperationService.getFormElementDefinition(policyTypedto.getId());
		if (!customFormDto.isPresent()) throw new DataUploadException("No Form Template for this payload");

		// Get the list of FormGroup/Section
		List<FormGroup> formGroups = utilOperationService.generateFormGroupObjectFromJson(customFormDto.get()
				.getFormElementDefinitionDto()
				.getTemplateDefinition());

		List<Map<String, Object>> mapList = new ArrayList<>();
		formGroups.forEach(fg -> {
			Map<String, Object> formDetailMap = null;
			try {
				formDetailMap = generateFormData(filePath, sheetIndex++);
				mapList.add(formDetailMap);
			} catch (Exception e) {
				LOGGER.error("Generating Data Failed with Error(s): {}", e.getLocalizedMessage());
			}

		});

		sheetIndex = 0;
		Map<String, Object> primaryRecord = mapList.remove(0);

		mapList.forEach(columns -> {
			List<String> keys = new ArrayList<>(columns.keySet());
			primaryRecord.forEach((k, v) -> {
				String value = keys.get(sheetIndex++);
				primaryRecord.put(k, v + "::::" + columns.get(value));
			});
		});

		formDataList = new ArrayList<>();

		for(Map.Entry entries : primaryRecord.entrySet()) {

			String[] matchingFormSections = entries.getValue().toString().split("::::");
			formsSectionCount = 0;
			formGroups = utilOperationService.generateFormGroupObjectFromJson(customFormDto.get()
					.getFormElementDefinitionDto()
					.getTemplateDefinition());

			formGroups.forEach(fg -> {
				int i = formsSectionCount++;
				List<FormControl> forms = fg.getFormControls();
				String[] nameValue = matchingFormSections[i]
						.replaceAll("\\{", "")
						.replaceAll("}", "").split(";;");

				for (FormControl fc : forms) {
					for (String nValue : nameValue) {
						if (nValue.contains(fc.getLabel())) {
							String[] strFields = nValue.split("::");
							String strValue = (strFields == null) ? ""
									: (strFields.length == 2) ? strFields[1] : "";

							fc.setValue(strValue);
							break;
						}
					}
				}
			});


			// Add each record to form data list
			formDataList.add(FormDataDto.builder()
					.formDataEntry(utilOperationService.generateJsonObjectFromFormGroup(formGroups))
					.formElementDefinitionId(customFormDto.get().getFormElementDefinitionDto().getId())
					.formReferenceNumber(entries.getKey().toString())
					.build());
		}
		LOGGER.info("*** Total FormData to be created {}***", formDataList.size());

		return (formDataList != null && !formDataList.isEmpty())?Optional.of(formDataList):Optional.empty();
	}

	private void deleteFile(String path) {
		(new File(path)).delete();
	}

	private Map<String, Object> generateFormData(String path, int index) throws Exception {
		LOGGER.info(" generateFormData: {}\nIndex {}", path, index);
		FileInputStream fileInputStream = new FileInputStream(path);

		List<String> headerList = new ArrayList<>();
		Map<String, Object> dynamicFormMap = new LinkedHashMap<>();

		String[] cellValue;
		int i = 0;


		// Using XSSF for xlsx format, for xls use HSSF
		//Workbook workbook = new XSSFWorkbook(fileInputStream);
		HSSFWorkbook workbook = new HSSFWorkbook(fileInputStream);

		// Get the first worksheet
		Sheet sheet = workbook.getSheetAt(index);
		//dynamicFormMap.put("sheet_name", sheet.getSheetName());

		//iterate through the row
		Iterator<Row> rowIterator = sheet.iterator();

		//Skip the first row and check if there is a record
		Row r = (rowIterator.hasNext())?rowIterator.next():null;

		if(r == null) {
			fileInputStream.close();
			//workbook.close();
		}
		//Determine the number of columns
		cellValue = new String[r.getPhysicalNumberOfCells()];

		for(int counter = 0; counter < r.getPhysicalNumberOfCells(); counter++) {
			//LOGGER.info("Cell Value: {}", r.getCell(counter).getStringCellValue());
			headerList.add(r.getCell(counter).getStringCellValue());
		}


		//iterating over each row
		while (rowIterator.hasNext()) {

			Row row = rowIterator.next();

			Iterator<Cell> cellIterator = row.cellIterator();

			String nameValueString = "{";
			String separator = "";


			//Iterating over each cell (column wise)  for a particular row.
			while(cellIterator.hasNext()) {
				Cell cell = cellIterator.next();

				cell.setCellType(Cell.CELL_TYPE_STRING);

				cellValue[i++] = (cell.getCellType() == Cell.CELL_TYPE_STRING)?cell.getStringCellValue():
						(cell.getCellType() == Cell.CELL_TYPE_NUMERIC)?""+cell.getNumericCellValue():
								(cell.getCellType() == Cell.CELL_TYPE_BOOLEAN)?""+cell.getBooleanCellValue():
										(cell.getCellType() == Cell.CELL_TYPE_BLANK)?"N/A":"";

				//Build the object
				nameValueString += separator + "\"" +headerList.get(i-1) + "\"::" + "" + cellValue[i-1] + "";
//				nameValueString += separator + "\"" +headerList.get(i-1) + "\"::" + "\"" + cellValue[i-1] + "\"";

				if(i == 1)
					separator = ";;";
			}

			nameValueString += "}";

			dynamicFormMap.put("" + System.nanoTime(), nameValueString);

			//Reset The counter
			i = 0;

		}
		fileInputStream.close();
		//workbook.close();

		for(Map.Entry<String, Object> entry : dynamicFormMap.entrySet()) {
			LOGGER.info(entry.getKey() + "::" + entry.getValue());
		}

		return dynamicFormMap;
	}
}
