package com.cwg.egaming.service.util;

import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.dto.service.*;
import lombok.Data;
import org.apache.commons.lang.StringEscapeUtils;
import org.apache.http.HttpEntity;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ByteArrayEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.inject.Inject;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * author   : Clement Nosariemen Ojo
 * email    : clement.ojo@live.com, clement.ojo@cwlgroup.com
 * date     : October 21, 2016  2:23 PM
 * -------------------------------------------------------------
 */

@Component
@Data
public class ServiceUtil {

	private static final Logger LOGGER = LoggerFactory.getLogger(ServiceUtil.class);

	private List<ServiceError> serviceErrorsList;

	private List<ServiceWarning> serviceWarningsList;

	private ServiceWarnings serviceWarnings;

	private ServiceErrors serviceErrors;

	private long startTime = 0;

	@Inject
	private MessageSource messageSource;


	@Value("${api.connection.timeout}")
	private int apiConnectionTimeout;

	public String resolveLocalizedMessage(String code, List<?> args) {
		Locale currentLocale = LocaleContextHolder.getLocale();
		Object[] argv = args.toArray();
		String defaultMessage = messageSource.getMessage(code, argv, currentLocale);
		return defaultMessage;


	}

	@PostConstruct
	private void init() {
		LOGGER.debug("inside init");
		serviceErrorsList = new ArrayList<>();
		serviceWarningsList = new ArrayList<>();

		serviceErrors = new ServiceErrors();
		serviceWarnings = new ServiceWarnings();
		LOGGER.debug("leaving init");
	}

	public String getFormattedDate(Date date) {
		SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MMM-YYYY");
		return dateFormat.format(date);
	}


	public ServiceResponse arrangeInitialResponse() {

		startTime = System.nanoTime();

		ServiceResponse apiResponse = new ServiceResponse();

		this.serviceErrorsList = new ArrayList<>();
		this.serviceWarningsList = new ArrayList<>();

		this.serviceErrors = new ServiceErrors();
		this.serviceWarnings = new ServiceWarnings();

		return apiResponse;
	}

	public ServiceResponse arrangeSuccessResponse(ServiceResponse serviceResponse) {

		ServiceSuccess serviceSuccess = new ServiceSuccess("0", "request was successful");
		serviceResponse.setRequestSuccessful(true);
		serviceResponse.setServiceSuccess(serviceSuccess);

		return serviceResponse;
	}

	public ServiceResponse prepareFinalResponse(ServiceResponse serviceResponse, final List<ServiceError> serviceErrorsList,
	                                            final List<ServiceWarning> serviceWarningsList) {

		ServiceErrors serviceErrors1 = new ServiceErrors(serviceErrorsList.size(), serviceErrorsList);
		ServiceWarnings serviceWarnings1 = new ServiceWarnings(serviceWarningsList.size(), serviceWarningsList);

		serviceResponse.setServiceErrors(serviceErrors1);
		serviceResponse.setServiceWarnings(serviceWarnings1);


		return serviceResponse;
	}

	public ServiceResponse arrangeFinalResponse(ServiceResponse serviceResponse, final List<ServiceError> serviceErrorsList,
	                                            final List<ServiceWarning> serviceWarningsList) {

		serviceResponse = prepareFinalResponse(serviceResponse, serviceErrorsList, serviceWarningsList);

		serviceResponse.setExecutionTime((Double.valueOf(System.nanoTime() - startTime) / 1000000000));

		//wiretap here to log this in another thread.
//        loggerUtil.logFinalApiResponse(serviceResponse);
//        logRouteEnded();
		return serviceResponse;
	}
	public WebServiceResponse sendHttpRequest(String requestType, String xmlFormatedMessage, String apiUrl)
			throws IOException {

		String result = null;
		CloseableHttpResponse response = null;
		CloseableHttpClient httpClient = HttpClients.createDefault();
//		WebServiceResponse httpResponse = new WebServiceResponse();
		WebServiceResponse httpResponse = WebServiceResponse.builder().build();

		try {
			LOGGER.info("sending http request with EndPoint URL : " + apiUrl);
			LOGGER.info("sending formated message  : \n\n" + xmlFormatedMessage);
			LOGGER.info("Timeout for plugin-adapter : " + apiConnectionTimeout / 1000 + "s");

			System.setProperty("javax.net.debug", "false");

			RequestConfig.Builder requestBuilder = RequestConfig.custom();
			requestBuilder = requestBuilder.setConnectTimeout(apiConnectionTimeout);
			requestBuilder = requestBuilder.setConnectionRequestTimeout(apiConnectionTimeout);

			HttpClientBuilder builder = HttpClientBuilder.create();
			builder.setDefaultRequestConfig(requestBuilder.build());

			httpClient = builder.build();

			if (requestType.equals(AppConstant.GET_REQUEST)) {

				HttpGet request = new HttpGet(apiUrl);
				response = httpClient.execute(request);

			} else if (requestType.equals(AppConstant.POST_REQUEST)) {

				HttpPost request = new HttpPost(apiUrl);
				ByteArrayEntity postDataEntity = new ByteArrayEntity(xmlFormatedMessage.getBytes());
				request.setEntity(postDataEntity);
				response = httpClient.execute(request);

			}

			// Get hold of the response entity
			HttpEntity entity = response.getEntity();

			int statusCode = response.getStatusLine().getStatusCode();
			httpResponse.setResponseCode(statusCode);

			// If the response does not enclose an entity, there is no need
			// to bother about connection release
			if (entity != null) {
				result = EntityUtils.toString(entity);
				// this is the util from apache -- we had to put this to print
				// the raw xml response as is data
				result = StringEscapeUtils.unescapeXml(result);

				httpResponse.setResponseMessage(result);
				EntityUtils.consume(entity);
			}
			LOGGER.info("\n the response from api \n\n" + httpResponse.getResponseMessage() + "\n");
		} finally {
			try {
				if (response != null) {
					response.close();
				}
				if (httpClient != null) {
					httpClient.close();
				}
			} catch (IOException ex) {
				LOGGER.error(" A fatal IOException has occurred {}", ex);
			}
		}
		return httpResponse;
	}






}
