package com.cwg.egaming.api.error;/*
package com.cwg.cip.api.error;

import com.cwg.cip.api.rs.ApiBaseController;
import com.cwg.cip.service.dto.api.ApiError;
import com.cwg.cip.service.exception.*;
import com.cwg.cip.service.util.ApiUtil;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import io.swagger.annotations.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.hateoas.VndErrors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.NoHandlerFoundException;

import javax.inject.Inject;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.util.*;

*/
/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: August 26, 2016  10:59 AM
 * -------------------------------------------------------------
 * Kudos
 * https://www.jayway.com/2013/02/03/improve-your-spring-rest-api-part-iii/
 * http://www.petrikainulainen.net/programming/spring-framework/spring-from-the-trenches-adding-validation-to-a-rest-api/
 *//*

@Order(Ordered.HIGHEST_PRECEDENCE)
@ControllerAdvice
*/
/* public class RestApiErrorHandlerextends ResponseEntityExceptionHandler {*//*

public class RestApiErrorHandler extends ApiBaseController {

	private static final Logger LOGGER = LoggerFactory.getLogger(RestApiErrorHandler.class);


	private MessageSource messageSource;
	private String multipartExceptionCode = "multipart.exception";
	private String missingServletRequestParameterExceptionCode = "missing.servlet.request.parameter.exception";
	private String modelAlreadyExceptionCode = "model.already.exist.exception";
	private String missingServletRequestPartExceptionCode = "missing.servlet.request.part.exception";
	private String illegalArgumentCode = "illegal.argument";
	private String modelNotFoundCode = "model.not.found";
	private String systemMalfunctionCode = "system.malfunction";
	private String handlerNotFoundCode = "handler.not.found";
	private String genericMessage = "generic.message"; //pls use this rarely as the message from the jvm will not be i8nl


	@Inject
	private ApiUtil apiUtil;


	@Autowired
	public RestApiErrorHandler(MessageSource messageSource) {
		this.messageSource = messageSource;
	}


	@ExceptionHandler(NoHandlerFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	@ResponseBody
	public ApiResponse handleNoHandlerFoundException(NoHandlerFoundException ex) {
		LOGGER.info("Handling error: " + ex.getClass().getSimpleName() + ", " + ex.getMessage());

		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(HttpStatus.NOT_FOUND.value());
		apiResponse.setRequestSuccessful(false);

		Object[] args = new Object[]{ex.getHttpMethod(), ex.getRequestURL()};

		String localizedErrorMessage = resolveLocalizedErrorMessage(handlerNotFoundCode, args);
		apiUtil.getApiErrorsList().add(new ApiError("", localizedErrorMessage));
		VndErrors error = new VndErrors("error", localizedErrorMessage);


		ResponseEntity<?> responseEntity =
				new ResponseEntity<>(error,
						HttpStatus.valueOf(apiResponse.getStatusCode()));
		apiResponse.setResponseEntity(responseEntity);

		apiResponse = apiUtil.arrangeFinalResponse(apiResponse, apiUtil.getApiErrorsList(), apiUtil.getApiWarningsList());

		apiUtil.logRouteEnded();
		return apiResponse;
	}

	@ResponseBody
	@ExceptionHandler(UserNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
    VndErrors userNotFoundExceptionHandler(UserNotFoundException ex) {
		LOGGER.error("userNotFoundExceptionHandler(UserNotFoundException ex)");
		return new VndErrors("error", ex.getMessage());
	}

    */
/*@ResponseBody
    @ExceptionHandler(NullPointerException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    VndErrors nullPointerExceptionHandler(NullPointerException ex) {
        LOGGER.error("a null pointer exception occurred {}",ex);
        return new VndErrors("error", (ex).getMessage());
    }*//*


	@ResponseBody
	@ExceptionHandler(NullPointerException.class)
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	public ApiResponse nullPointerExceptionHandler(NullPointerException ex) {
		LOGGER.error("a null pointer exception occurred {}", ex);

		LOGGER.info("Handling error: {}", ex.getClass().getSimpleName() + ", " + ex.getMessage());

		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(HttpStatus.INTERNAL_SERVER_ERROR.value());
		apiResponse.setRequestSuccessful(false);

		Object[] args = new Object[]{ex.getClass().getSimpleName()};

		String localizedErrorMessage = resolveLocalizedErrorMessage(genericMessage, args);
		apiUtil.getApiErrorsList().add(new ApiError("", localizedErrorMessage));
		VndErrors error = new VndErrors("error", localizedErrorMessage);


		ResponseEntity<?> responseEntity =
				new ResponseEntity<>(error,
						HttpStatus.valueOf(apiResponse.getStatusCode()));
		apiResponse.setResponseEntity(responseEntity);

		apiResponse = apiUtil.arrangeFinalResponse(apiResponse, apiUtil.getApiErrorsList(), apiUtil.getApiWarningsList());

		apiUtil.logRouteEnded();
		return apiResponse;
	}


	@ResponseBody
	@ExceptionHandler(ModelNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	ApiResponse modelNotFoundExceptionHandler(ModelNotFoundException ex) {

		LOGGER.error("\n\n *********************** modelNotFoundExceptionHandler(ModelNotFoundException ex)");

		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(HttpStatus.NOT_FOUND.value());
		apiResponse.setRequestSuccessful(false);

		Object[] args = new Object[]{ex.getClassName(), ex.getArgumentSupplied()};

		String localizedErrorMessage = resolveLocalizedErrorMessage(modelNotFoundCode, args);
		apiUtil.getApiErrorsList().add(new ApiError("", localizedErrorMessage));
		VndErrors error = new VndErrors("error", localizedErrorMessage);


		ResponseEntity<?> responseEntity =
				new ResponseEntity<>(error,
						HttpStatus.valueOf(apiResponse.getStatusCode()));
		apiResponse.setResponseEntity(responseEntity);

		apiResponse = apiUtil.arrangeFinalResponse(apiResponse, apiUtil.getApiErrorsList(), apiUtil.getApiWarningsList());

		apiUtil.logRouteEnded();
		return apiResponse;
	}


	@ResponseBody
	@ExceptionHandler(SystemMalfunctionException.class)
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	ApiResponse systemMalfunctionExceptionHandler(SystemMalfunctionException ex) {

		LOGGER.error("\n\n *********************** systemMalfunctionExceptionHandler(SystemMalfunctionException ex)");

		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(HttpStatus.NOT_FOUND.value());
		apiResponse.setRequestSuccessful(false);

		Object[] args = new Object[]{ex.getClassName(), ex.getArgumentSupplied()};

		String localizedErrorMessage = resolveLocalizedErrorMessage(modelNotFoundCode, args);
		apiUtil.getApiErrorsList().add(new ApiError("", localizedErrorMessage));
		VndErrors error = new VndErrors("error", localizedErrorMessage);


		ResponseEntity<?> responseEntity =
				new ResponseEntity<>(error,
						HttpStatus.valueOf(apiResponse.getStatusCode()));
		apiResponse.setResponseEntity(responseEntity);

		apiResponse = apiUtil.arrangeFinalResponse(apiResponse, apiUtil.getApiErrorsList(), apiUtil.getApiWarningsList());

		apiUtil.logRouteEnded();
		return apiResponse;
	}


	@ResponseBody
	@ExceptionHandler({HttpMessageNotReadableException.class})
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	ApiResponse httpMessageNotReadableExceptionHandler(HttpMessageNotReadableException ex) {

		LOGGER.info("Handling error: " + ex.getClass().getSimpleName() + ", " + ex.getMessage());

		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(HttpStatus.BAD_REQUEST.value());
		apiResponse.setRequestSuccessful(false);

		Object[] args = new Object[]{ex.getMostSpecificCause(), null};


		if (ex.getCause() instanceof JsonMappingException) {
			JsonMappingException jme = (JsonMappingException) ex.getCause();
			LOGGER.error(jme.getPath().get(0).getFieldName() + " - invalid");

			args = new Object[]{jme.getPath().get(0).getFieldName() + " - invalid", null};
		} else {
			LOGGER.info("Handling getMostSpecificCause: " + ex.getMostSpecificCause());
		}


		String localizedErrorMessage = resolveLocalizedErrorMessage(genericMessage, args);
		apiUtil.getApiErrorsList().add(new ApiError("", localizedErrorMessage));
		VndErrors error = new VndErrors("error", localizedErrorMessage);

		ResponseEntity<?> responseEntity =
				new ResponseEntity<>(error,
						HttpStatus.valueOf(apiResponse.getStatusCode()));
		apiResponse.setResponseEntity(responseEntity);

		apiResponse = apiUtil.arrangeFinalResponse(apiResponse, apiUtil.getApiErrorsList(), apiUtil.getApiWarningsList());

		apiUtil.logRouteEnded();
		return apiResponse;
	}

	@ResponseBody
	@ExceptionHandler({CustomIllegalArgumentException.class})
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	ApiResponse customIllegalArgumentExceptionHandler(CustomIllegalArgumentException ex) {

		LOGGER.error("\n\n *********************** " +
				"customIllegalArgumentExceptionHandler(CustomIllegalArgumentException ex)");

		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(HttpStatus.BAD_REQUEST.value());
		apiResponse.setRequestSuccessful(false);

//        Object[] args = new Object[]{ex.getField(), ex.getArgumentSupplied()};
		Object[] args = new Object[]{};

		List customArgs1 = ex.getArgs();
		if (!customArgs1.isEmpty()) {

			List<Object> argsAsList = Arrays.asList(args);

			List<Object> finalList = new ArrayList<>(argsAsList);
			finalList.addAll(customArgs1);

			args = finalList.toArray();
		}
		String localizedErrorMessage;

		if (ex.getCustomMessageCode() != null) {
			localizedErrorMessage = resolveLocalizedErrorMessage(ex.getCustomMessageCode(), args);

		} else {
			localizedErrorMessage = resolveLocalizedErrorMessage(illegalArgumentCode, args);
		}

		apiUtil.getApiErrorsList().add(new ApiError("", localizedErrorMessage));
		VndErrors error = new VndErrors("error", localizedErrorMessage);

		ResponseEntity<?> responseEntity =
				new ResponseEntity<>(error,
						HttpStatus.valueOf(apiResponse.getStatusCode()));
		apiResponse.setResponseEntity(responseEntity);

		apiResponse = apiUtil.arrangeFinalResponse(apiResponse, apiUtil.getApiErrorsList(), apiUtil.getApiWarningsList());

		apiUtil.logRouteEnded();
		return apiResponse;
	}

	@ResponseBody
	@ExceptionHandler({MultipartException.class})
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	ApiResponse multipartExceptionHandler(MultipartException ex) {

		LOGGER.error("\n\n *********************** " +
				"multipartExceptionHandler(MultipartException ex)");

		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(HttpStatus.BAD_REQUEST.value());
		apiResponse.setRequestSuccessful(false);

		String localizedErrorMessage = resolveLocalizedErrorMessage(multipartExceptionCode, null);
		apiUtil.getApiErrorsList().add(new ApiError("", localizedErrorMessage));
		VndErrors error = new VndErrors("error", localizedErrorMessage);

		ResponseEntity<?> responseEntity =
				new ResponseEntity<>(error,
						HttpStatus.valueOf(apiResponse.getStatusCode()));
		apiResponse.setResponseEntity(responseEntity);

		apiResponse = apiUtil.arrangeFinalResponse(apiResponse, apiUtil.getApiErrorsList(), apiUtil.getApiWarningsList());

		apiUtil.logRouteEnded();
		return apiResponse;
	}

	@ResponseBody
	@ExceptionHandler({ConstraintViolationException.class})
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	ApiResponse constraintViolationExceptionHandler(ConstraintViolationException ex) {

		LOGGER.error("\n\n *********************** " +
				"constraintViolationExceptionHandler(ConstraintViolationException ex)");

		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(HttpStatus.BAD_REQUEST.value());
		apiResponse.setRequestSuccessful(false);

		final Set<ConstraintViolation<?>> constraintViolations = ex.getConstraintViolations();

		for (ConstraintViolation<?> constraintViolation : constraintViolations) {

			String localizedErrorMessage = resolveLocalizedErrorMessage(constraintViolation);
			apiUtil.getApiErrorsList().add(new ApiError("", localizedErrorMessage));

		}

		String errMsg = "Validation failed. " + ex.getConstraintViolations().size() + " error(s)";

		ResponseEntity<?> responseEntity =
				new ResponseEntity<>(errMsg,
						HttpStatus.valueOf(apiResponse.getStatusCode()));
		apiResponse.setResponseEntity(responseEntity);

		apiResponse = apiUtil.arrangeFinalResponse(apiResponse, apiUtil.getApiErrorsList(), apiUtil.getApiWarningsList());

		apiUtil.logRouteEnded();

		return apiResponse;
	}

	@ResponseBody
	@ExceptionHandler({MissingServletRequestParameterException.class})
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	ApiResponse missingServletRequestParameterExceptionHandler
			(MissingServletRequestParameterException ex) {

		apiUtil.logRouteStarted();

		LOGGER.error("MissingServletRequestParameterException {}", ex);

		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(HttpStatus.BAD_REQUEST.value());
		apiResponse.setRequestSuccessful(false);

		Object[] args = new Object[]{ex.getParameterType(), ex.getParameterName()};

		String localizedErrorMessage =
				resolveLocalizedErrorMessage(missingServletRequestParameterExceptionCode, args);

		apiUtil.getApiErrorsList().add(new ApiError("", localizedErrorMessage));
		VndErrors error = new VndErrors("error", localizedErrorMessage);

		ResponseEntity<?> responseEntity =
				new ResponseEntity<>(error,
						HttpStatus.valueOf(apiResponse.getStatusCode()));
		apiResponse.setResponseEntity(responseEntity);

		apiResponse = apiUtil.arrangeFinalResponse(apiResponse, apiUtil.getApiErrorsList(), apiUtil.getApiWarningsList());

		apiUtil.logRouteEnded();
		return apiResponse;

	}

	@ResponseBody
	@ExceptionHandler({MissingServletRequestPartException.class})
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	ApiResponse missingServletRequestPartExceptionHandler(MissingServletRequestPartException ex) {

		LOGGER.error("\n\n *********************** " +
				"missingServletRequestPartExceptionHandler(missingServletRequestPartExceptionHandler ex)");

		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(HttpStatus.BAD_REQUEST.value());
		apiResponse.setRequestSuccessful(false);

		Object[] args = new Object[]{ex.getRequestPartName()};

		String localizedErrorMessage = resolveLocalizedErrorMessage(missingServletRequestPartExceptionCode, args);
		apiUtil.getApiErrorsList().add(new ApiError("", localizedErrorMessage));
		VndErrors error = new VndErrors("error", localizedErrorMessage);

		ResponseEntity<?> responseEntity =
				new ResponseEntity<>(error,
						HttpStatus.valueOf(apiResponse.getStatusCode()));
		apiResponse.setResponseEntity(responseEntity);

		apiResponse = apiUtil.arrangeFinalResponse(apiResponse, apiUtil.getApiErrorsList(), apiUtil.getApiWarningsList());

		apiUtil.logRouteEnded();
		return apiResponse;
	}

	@ResponseBody
	@ExceptionHandler({ModelAlreadyExistException.class})
	@ResponseStatus(HttpStatus.CONFLICT)
	ApiResponse modelAlreadyExistExceptionHandler(ModelAlreadyExistException ex) {

		LOGGER.error("\n\n *********************** " +
				"modelAlreadyExistExceptionHandler(ModelAlreadyExistException ex)");


		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(HttpStatus.CONFLICT.value());
		apiResponse.setRequestSuccessful(false);

		Object[] args = new Object[]{ex.getFieldOrClassName(), ex.getArgumentSupplied()};

		String localizedErrorMessage = resolveLocalizedErrorMessage(modelAlreadyExceptionCode, args);
		apiUtil.getApiErrorsList().add(new ApiError("", localizedErrorMessage));
		VndErrors error = new VndErrors("error", localizedErrorMessage);

		ResponseEntity<?> responseEntity =
				new ResponseEntity<>(error,
						HttpStatus.valueOf(apiResponse.getStatusCode()));
		apiResponse.setResponseEntity(responseEntity);

		apiResponse = apiUtil.arrangeFinalResponse(apiResponse, apiUtil.getApiErrorsList(), apiUtil.getApiWarningsList());

		apiUtil.logRouteEnded();
		return apiResponse;
	}

	@ResponseBody
	@ExceptionHandler({InvalidFormatException.class})
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	ApiResponse invalidFormatExceptionHandler(InvalidFormatException ex) {

		LOGGER.error("\n\n *********************** " +
				"invalidFormatExceptionHandler(InvalidFormatException ex)");

		LOGGER.debug("ex {}", ex.getTargetType());
		LOGGER.debug("ex {}", ex.getValue());
		LOGGER.debug("ex {}", ex.getLocation());
		LOGGER.debug("ex {}", ex.getMessage());
		LOGGER.debug("ex {}", ex.getOriginalMessage());
		LOGGER.debug("ex {}", ex.getPath().toString());
		LOGGER.debug("ex {}", ex.getPathReference());
		LOGGER.debug("ex {}", ex.getProcessor());

		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(HttpStatus.BAD_REQUEST.value());
		apiResponse.setRequestSuccessful(false);

		Object[] args = new Object[]{ex.getValue(), ex.getTargetType()};

		String localizedErrorMessage = resolveLocalizedErrorMessage(modelAlreadyExceptionCode, args);
		apiUtil.getApiErrorsList().add(new ApiError("", localizedErrorMessage));
		VndErrors error = new VndErrors("error", localizedErrorMessage);

		ResponseEntity<?> responseEntity =
				new ResponseEntity<>(error,
						HttpStatus.valueOf(apiResponse.getStatusCode()));
		apiResponse.setResponseEntity(responseEntity);

		apiResponse = apiUtil.arrangeFinalResponse(apiResponse, apiUtil.getApiErrorsList(), apiUtil.getApiWarningsList());

		apiUtil.logRouteEnded();
		return apiResponse;
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	@ResponseBody
	public ApiResponse processValidationError(MethodArgumentNotValidException ex) {

		LOGGER.error(" getBindingResult - {}, getMessage - {}, getParameter - {}, getFieldError - {}",
				ex.getBindingResult(), ex.getMessage(), ex.getParameter(), ex.getBindingResult().getFieldError());
		LOGGER.error("");

		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(HttpStatus.BAD_REQUEST.value());
		apiResponse.setRequestSuccessful(false);

		BindingResult result = ex.getBindingResult();

		List<FieldError> fieldErrors = result.getFieldErrors();

		for (FieldError fieldError : fieldErrors) {
			String localizedErrorMessage = resolveLocalizedErrorMessage(fieldError);
			apiUtil.getApiErrorsList().add(new ApiError(fieldError.getField(), localizedErrorMessage));
		}

		String errMsg = "Validation failed. " + ex.getBindingResult().getErrorCount() + " error(s)";

		ResponseEntity<?> responseEntity =
				new ResponseEntity<>(errMsg,
						HttpStatus.valueOf(apiResponse.getStatusCode()));
		apiResponse.setResponseEntity(responseEntity);

		apiResponse = apiUtil.arrangeFinalResponse(apiResponse, apiUtil.getApiErrorsList(), apiUtil.getApiWarningsList());

		apiUtil.logRouteEnded();
		return apiResponse;
	}

	@ExceptionHandler(Exception.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	@ResponseBody
	public ApiResponse handleException(Exception e)*/
/* throws Exception*//*
 {
		LOGGER.info("Handling error: " + e.getClass().getSimpleName() + ", " + e.getMessage());

		ApiResponse apiResponse = apiUtil.arrangeInitialResponse(HttpStatus.BAD_REQUEST.value());
		apiResponse.setRequestSuccessful(false);

		VndErrors error = new VndErrors("error", "Handling error: " + e.getClass().getSimpleName() + ", " + e.getMessage());

		ResponseEntity<?> responseEntity =
				new ResponseEntity<>(error,
						HttpStatus.valueOf(apiResponse.getStatusCode()));
		apiResponse.setResponseEntity(responseEntity);

		apiResponse = apiUtil.arrangeFinalResponse(apiResponse, apiUtil.getApiErrorsList(), apiUtil.getApiWarningsList());

		apiUtil.logRouteEnded();

		return apiResponse;
	}


	private String resolveLocalizedErrorMessage(String code, Object[] args) {
		Locale currentLocale = LocaleContextHolder.getLocale();
		String defaultMessage = messageSource.getMessage(code, args, currentLocale);
		return defaultMessage;


	}

	private String resolveLocalizedErrorMessage(ConstraintViolation constraintViolation) {

		List args = new ArrayList<>();
		final Map<String, Object> attributes = constraintViolation.getConstraintDescriptor().getAttributes();

		if (constraintViolation.getConstraintDescriptor()
				.getAnnotation().annotationType().getSimpleName().equalsIgnoreCase("Size")) {

			LOGGER.debug("this is a @Size annotation");


			if (attributes.containsKey("min")) {
				args.add(attributes.get("min"));
			}
			if (attributes.containsKey("max")) {
				args.add(attributes.get("max"));
			}
			LOGGER.info("args {}", args);
			return resolveLocalizedErrorMessage(constraintViolation.getMessageTemplate(), args.toArray());
		}
		if (constraintViolation.getConstraintDescriptor()
				.getAnnotation().annotationType().getSimpleName().equalsIgnoreCase("NotEmpty")) {
			LOGGER.debug("this is a @NotEmpty annotation");
			return resolveLocalizedErrorMessage(constraintViolation.getMessageTemplate(), Arrays.asList().toArray());

		}
		if (constraintViolation.getConstraintDescriptor()
				.getAnnotation().annotationType().getSimpleName().equalsIgnoreCase("Min")
				|| constraintViolation.getConstraintDescriptor()
				.getAnnotation().annotationType().getSimpleName().equalsIgnoreCase("Max")) {

			LOGGER.debug("this is a @Min or @Max annotation");
			if (attributes.containsKey("value")) {
				args.add(attributes.get("value"));
			}
			return resolveLocalizedErrorMessage(constraintViolation.getMessageTemplate(), args.toArray());

		}
		LOGGER.debug("this is NOT a @Size annotation");
		return resolveLocalizedErrorMessage(constraintViolation.getMessage(), Arrays.asList().toArray());


	}

	private String resolveLocalizedErrorMessage(FieldError fieldError) {
		Locale currentLocale = LocaleContextHolder.getLocale();

		LOGGER.debug("FieldError fieldError {}", fieldError.getArguments());
		LOGGER.debug("FieldError fieldError {}", fieldError.getField());
		LOGGER.debug("FieldError fieldError {}", fieldError.getRejectedValue());
		LOGGER.debug("FieldError fieldError {}", fieldError.getObjectName());
		LOGGER.debug("FieldError fieldError {}", fieldError.getCode());
		LOGGER.debug("FieldError fieldError {}", fieldError.getDefaultMessage());
		LOGGER.debug("FieldError fieldError {}", fieldError.getObjectName());
		for (String s : fieldError.getCodes()) {
			System.err.println("xxx - " + s);
		}
		;
		String defaultMessage = messageSource.getMessage(fieldError.getDefaultMessage(), fieldError.getArguments(), currentLocale);
//        String localizedErrorMessage = messageSource.getMessage(fieldError, currentLocale);
		String localizedErrorMessage = messageSource.getMessage(fieldError.getCode(), fieldError.getArguments(), currentLocale);

		LOGGER.debug("defaultMessage {}", defaultMessage);
		LOGGER.debug("localizedErrorMessage {}", localizedErrorMessage);

		if (defaultMessage.isEmpty()) {
			LOGGER.debug("defaultMessage.isEmpty()");
			//If the message was not found, return the most accurate field error code instead.
			//You can remove this check if you prefer to get the default error message.
			if (localizedErrorMessage.equals(fieldError.getDefaultMessage())) {
				LOGGER.debug("localizedErrorMessage.equals(fieldError.getDefaultMessage())\nlocalizedErrorMessage - " +
						"{}", localizedErrorMessage);
				String[] fieldErrorCodes = fieldError.getCodes();
				localizedErrorMessage = fieldErrorCodes[0];
				return localizedErrorMessage;
			}
		} else {
			LOGGER.debug("defaultMessage.isNotEmpty - {}", defaultMessage);
			return defaultMessage;
		}
		return localizedErrorMessage;
	}
//
    */
/*@Override
    protected ResponseEntity<Object> handleHttpMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex, HttpHeaders headers, HttpStatus status, WebRequest request) {
        String unsupported = "Unsupported content type: " + ex.getContentType();
        String supported = "Supported content types: " + MediaType.toString(ex.getSupportedMediaTypes());
        ErrorMessage errorMessage = new ErrorMessage(unsupported, supported);
        return new ResponseEntity(errorMessage, headers, status);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatus status, WebRequest request) {
        Throwable mostSpecificCause = ex.getMostSpecificCause();
        ErrorMessage errorMessage;
        if (mostSpecificCause != null) {
            String exceptionName = mostSpecificCause.getClass().getName();
            String message = mostSpecificCause.getMessage();
            errorMessage = new ErrorMessage(exceptionName, message);
        } else {
            errorMessage = new ErrorMessage(ex.getMessage());
        }
        return new ResponseEntity(errorMessage, headers, status);
    }*//*



}
*/
