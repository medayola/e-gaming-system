package com.cwg.egaming.service.custom;

import com.cwg.egaming.domain.FormData;
import com.cwg.egaming.domain.dto.FormDataDto;
import com.cwg.egaming.domain.dto.PolicyTypeDto;
import com.cwg.egaming.service.exception.DataUploadException;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;

/**
* @author : Josiah Adetayo
* @email : josiah.adetayo@cwg-plc.com, j.adetayo@bcs.org.uk
* @created : Jul 3, 2015 9:32:09 AM
*
*/
public interface FileUploadManagerService {
	
	/**
	 * Save the selected image file with a desired name
	 * @param rootPath
	 * @param name
	 * @return
	 * @throws Exception
	 */
	Optional<String> saveSelectedFile(final InputStream inpustream, final String rootPath,
                                      final String name, final String fileExt) throws Exception;

	/**
	 * Retrieves the specified image file
	 * @param path
	 * @param name
	 * @return
	 * @throws Exception
	 */
	String retrieveFileByName(final String path, final String name) throws Exception;

	/**
	 * Save the selected image file with a desired name
	 * @param rootPath
	 * @param name
	 * @return
	 * @throws Exception
	 */
	Optional<String> saveSelectedImageFile(final InputStream inpustream, final String rootPath,
                                           final String name, final String fileExt) throws Exception;

	/**
	 * Save the selected image file with a desired name
	 * @param rootPath
	 * @param newFileName
	 * @return
	 * @throws Exception
	 */
	Optional<String> saveSelectedDocument(final InputStream inputstream, final String rootPath,
                                          final String newFileName, final String oldFileName) throws Exception;

	Optional<String> saveUploadedFile(final InputStream inputStream, final String rootPath,
                                      final String name, final String fileExt) throws Exception;

	Optional<String> generateDownloadbleDocument(final PolicyTypeDto policyTypedto, final String filePath);


	Optional<List<FormDataDto>> uploadBatchDocument(final PolicyTypeDto policyTypedto,
													final InputStream inputStream,
													final String filePath) throws IOException, DataUploadException;
}
