package com.cwg.egaming.web.util;


import com.cwg.egaming.domain.util.EncDec;
import com.cwg.egaming.service.config.CurrentAppUserDto;
import org.primefaces.context.RequestContext;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.faces.application.FacesMessage;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.List;
import java.util.Map;

public class BaseBackingBean {
	protected String ID = "id";
	protected String ACTION_NAME = "action";
	protected String DEFAULT_URL = "/";

	protected String APP_BASE = "/app/";
	protected String APP_PUBLIC = APP_BASE + "/";
	protected String SELF_URL = "/self";
	protected String PAYMENT_PROCESSOR = APP_BASE+"pay/pay-payment-processor";
	protected String PUBLIC_PAYMENT_PROCESSOR = "/pay/pay-payment-processor";
	protected String PUBLIC_PAYMENT_SELECTION_PAGE = "/pay/option2?cref=";
	protected String PUBLIC_PAYMENT_INITIALIZATION_PAGE = "/pay/build-payment?app-ref=";
	protected String LOGIN_URL = "/account/sign-in";


	protected String WELCOME_TAG_PATH = "/WEB-INF/tags/welcome";

	protected String getPageName(String url) {
		String resp = "";
		if ((url != null) && (url.trim().length() > 3)) {
			String[] x = url.split("/");
			resp = x[2];
		}
		return resp;
	}

	protected boolean isListOkay(List<?> list) {
		return (list != null) && (!list.isEmpty());
	}

	
	protected String requestParamMap(String param) {
		Map<String,String> params = FacesContext.getCurrentInstance().getExternalContext()
				.getRequestParameterMap();
		String action = params.get(param);
		return action;
	}
	
	protected String getValueFromParam(String param) {
		Map<String,String> params = FacesContext.getCurrentInstance().getExternalContext()
				.getRequestParameterMap();
		String action = params.get(param);
		return action;
	}

	protected String getRgParam(String str) {
		HttpServletRequest req = (HttpServletRequest) FacesContext
				.getCurrentInstance().getExternalContext().getRequest();
		return req.getParameter(str);
	}

	protected void redirect(String url) {
		ExternalContext context = FacesContext.getCurrentInstance()
				.getExternalContext();
		try {
			context.redirect(new StringBuilder()
					.append(context.getRequestContextPath()).append(url)
					.toString());
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	protected void redirect(String viewId, Map<String, String> params) {
		ExternalContext context = FacesContext.getCurrentInstance()
				.getExternalContext();
		try {
			String url = getUrlWithParam(viewId, params);
			context.redirect(new StringBuilder()
					.append(context.getRequestContextPath()).append(url)
					.toString());
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	protected String getUrlWithParam(String viewId, Map<String, String> params) {
		StringBuilder sb = new StringBuilder();
		sb.append(viewId);

		String paramSeparator = "?";
		for (Map.Entry nameValue : params.entrySet()) {
			String key = (String) nameValue.getKey();
			String value = (String) nameValue.getValue();
			value = encodeUrlParam(value);
			sb.append(paramSeparator).append(key).append("=").append(value);
			paramSeparator = "&";
		}

		return sb.toString();
	}

	private String encodeUrlParam(String paramString) {
		String encodeUrl = encodeUrl(paramString);
		encodeUrl = stringExists(encodeUrl) ? encodeUrl : "";
		return encodeUrl;
	}

	protected String getParamValue(String paramIn) {
		Map params = FacesContext.getCurrentInstance().getExternalContext()
				.getRequestParameterMap();

		String parameterOne = (String) params.get(paramIn);
		return parameterOne;
	}

	protected void addInfoMessage(String summary) {
		FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_INFO,
				summary, null);

		FacesContext.getCurrentInstance().addMessage(null, message);
	}

	protected void addErrorMessage(String summary) {
		FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_ERROR,
				summary, null);

		FacesContext.getCurrentInstance().addMessage(null, message);
	}

	protected void addWarnMessage(String summary) {
		FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_WARN,
				summary, null);

		FacesContext.getCurrentInstance().addMessage(null, message);
	}

	public Long convertToLong(String str) {
		Long l = null;
		try {
			l = Long.valueOf(str);
		} catch (NumberFormatException nfe) {
			l = new Long("-1");
		}
		return l;
	}

	public Long convertToLong(String str, long defValue) {
		Long l = null;
		try {
			l = Long.valueOf(str);
		} catch (NumberFormatException nfe) {
			l = new Long(defValue);
		}
		return l;
	}

	protected boolean stringExists(String str) {
		return (str != null) && (!str.isEmpty());
	}

	protected boolean isExists(String str) {
		return (str != null) && (!str.isEmpty());
	}

	protected String encodeUrl(String url) {
		String encodedUrl = null;
		try {
			encodedUrl = URLEncoder.encode(url, "UTF-8");
		} catch (UnsupportedEncodingException e) {
		}
		return encodedUrl;
	}

	protected String decodeUrl(String url) {
		String encodedUrl = null;
		try {
			encodedUrl = URLDecoder.decode(url, "UTF-8");
		} catch (UnsupportedEncodingException e) {
		}
		return encodedUrl;
	}


	public void hideWidget(String widgetId) {
		RequestContext context = RequestContext.getCurrentInstance();

		context.execute(new StringBuilder().append("PF('").append(widgetId)
				.append("').hide();").toString());
	}

	public String getRequestParameter(String param) {
		Map params = FacesContext.getCurrentInstance().getExternalContext()
				.getRequestParameterMap();

		String action = (String) params.get(param);
		return action;
	}

	protected String getCurrentSession(){
		return ((HttpSession)(FacesContext.getCurrentInstance()
		.getExternalContext().getSession(false))).getId();
	}

	public void addToSession(String key, Object value) {
		if ((stringExists(key)) && (value != null))
			FacesContext.getCurrentInstance().getExternalContext()
					.getSessionMap().put(key, value);
	}

	public Object getFromSession(String key) {
		if (stringExists(key)) {
			return FacesContext.getCurrentInstance().getExternalContext()
					.getSessionMap().get(key);
		}
		return null;
	}

	public void removeFromSession(String key) {
		if (stringExists(key)) {
			FacesContext.getCurrentInstance().getExternalContext()
					.getSessionMap().remove(key);
		}
	}

	protected String getWebAppFilePath(final String location) {
		return FacesContext.getCurrentInstance()
				.getExternalContext()
				.getRealPath(location);
	}

	protected String encryptAndEncodeItem(String item) {
		return EncDec.INSTANCE.encryptAndEncode(item);
	}

	protected String decryptAndDecodeItem(String item) {
		return EncDec.INSTANCE.decodeAndDecrypt(item);
	}

	protected CurrentAppUserDto getCurrentAppUserDto() {
		return (CurrentAppUserDto) SecurityContextHolder
				.getContext()
				.getAuthentication()
				.getPrincipal();
	}

	protected CurrentAppUserDto getCurrentAppUserDTO() {
		CurrentAppUserDto currentAppUserDto = null;
		try {
			currentAppUserDto = (CurrentAppUserDto) SecurityContextHolder
					.getContext()
					.getAuthentication()
					.getPrincipal();
		}catch (Exception ex){
			return currentAppUserDto;
		}
		return currentAppUserDto;
	}


}
