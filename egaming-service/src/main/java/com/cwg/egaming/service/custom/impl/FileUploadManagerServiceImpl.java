package com.cwg.egaming.service.custom.impl;

import com.cwg.egaming.service.custom.FileUploadManagerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

/**
* @author : Josiah Adetayo
* @email : josiah.adetayo@cwg-plc.com, j.adetayo@bcs.org.uk
* @created : Jul 3, 2015 9:32:09 AM
*
*/

@Service
public class FileUploadManagerServiceImpl implements FileUploadManagerService {
	
	Logger LOGGER = LoggerFactory.getLogger(FileUploadManagerService.class);

	@Value("${profile.image.path}")
	private String IMAGE_PATH;// = "resources/main/images/permitlogo";

	@Value("${file.upload.path}")
	private String FILE_PATH;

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


	private void deleteFile(String path) {
		(new File(path)).delete();
	}



}
