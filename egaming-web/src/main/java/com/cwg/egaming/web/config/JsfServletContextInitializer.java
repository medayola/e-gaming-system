package com.cwg.egaming.web.config;

import com.cwg.egaming.web.util.CustomViewScope;
import org.ocpsoft.rewrite.servlet.RewriteFilter;
import org.primefaces.webapp.filter.FileUploadFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.CustomScopeConfigurer;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletContextInitializer;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.faces.mvc.JsfView;
import org.springframework.web.servlet.ViewResolver;
import org.springframework.web.servlet.view.InternalResourceViewResolver;
import org.springframework.web.servlet.view.JstlView;
import org.springframework.web.servlet.view.UrlBasedViewResolver;

import javax.faces.webapp.FacesServlet;
import javax.servlet.DispatcherType;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;

//import org.springframework.boot.context.embedded.ServletContextInitializer;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: July 7/25/2016 11:13 PM
 */
@Configuration
public class JsfServletContextInitializer implements ServletContextInitializer {

    private final static Logger LOGGER = LoggerFactory.getLogger(JsfServletContextInitializer.class);

    @Value("${captcha.private.key}")
    private String PRIVATE_CAPTCHA_KEY;

    @Value("${captcha.public.key}")
    private String PUBLIC_CAPTCHA_KEY;

    @Bean
    public static CustomScopeConfigurer getCustomScopeConfigurer() {
        System.err.println("======================== CONFIGURING THE VIEW SCOPE ==================================");

        Map<String, Object> map = new HashMap<>();
        map.put("view", new CustomViewScope());

        CustomScopeConfigurer cScope = new CustomScopeConfigurer();
        cScope.setScopes(map);
        System.err.println("======================= VIEW SCOPE CONFIGURATION COMPLETED ===========================");
        return cScope;
    }

    @Override
    public void onStartup(ServletContext servletContext) throws ServletException {
        System.err.println("-------------------CONFIGURING JSF SERVLET CONTEXT -------------------------------------");
        //http://stackoverflow.com/questions/3642919/javax-faces-application-viewexpiredexception-view-could-not-be-restored
        servletContext.setInitParameter("com.sun.faces.enableRestoreView11Compatibility", "true");
        servletContext.setInitParameter("com.sun.faces.forceLoadConfiguration", Boolean.TRUE.toString());
        servletContext.setInitParameter("primefaces.CLIENT_SIDE_VALIDATION", "true");
        servletContext.setInitParameter("javax.faces.DEFAULT_SUFFIX", ".xhtml");
        servletContext.setInitParameter("javax.faces.STATE_SAVING_METHOD", "server"); // Options are server and client
        servletContext.setInitParameter("javax.faces.PROJECT_STAGE", "Development");
        servletContext.setInitParameter("facelets.DEVELOPMENT", "true");
        servletContext.setInitParameter("javax.faces.FACELETS_REFRESH_PERIOD", "1");
        servletContext.setInitParameter("javax.faces.DATETIMECONVERTER_DEFAULT_TIMEZONE_IS_SYSTEM_TIMEZONE", "true");
        servletContext.setInitParameter("primefaces.UPLOADER", "auto");
        servletContext.setInitParameter("primefaces.FONT_AWESOME", "true");
        servletContext.setInitParameter("javax.faces.FACELETS_LIBRARIES","/WEB-INF/springsecurity.taglib.xml;/WEB-INF/primefaces-atlantis.taglib.xml");
        servletContext.setInitParameter("primefaces.PUBLIC_CAPTCHA_KEY",PUBLIC_CAPTCHA_KEY);
        servletContext.setInitParameter("primefaces.PRIVATE_CAPTCHA_KEY",PRIVATE_CAPTCHA_KEY);
        /**
        * This will make all primefaces components use the default css that is bundled with our bootstrap theme...
        */
        servletContext.setInitParameter("primefaces.THEME", "atlantis-steel");
        System.err.println("----------------------------------------------------------------------------------------");
        System.err.println("---------------------JSF ServletContext LOADED SUCCESSFULLY-----------------------------");
    }

    //JSF CONFIG START
    @Value("${spring.mvc.view.prefix}")
    private String prefix;
    @Value("${spring.mvc.view.suffix}")
    private String suffix;

    @Bean
    public ServletRegistrationBean servletRegistrationBean() {
        FacesServlet servlet = new FacesServlet();
        ServletRegistrationBean servletRegistrationBean =
                new ServletRegistrationBean(servlet, "*.xhtml");
        servletRegistrationBean.addUrlMappings("*.jsf");
        return servletRegistrationBean;
    }

    @Bean
    public FilterRegistrationBean rewriteFilter() {
        FilterRegistrationBean rwFilter = new FilterRegistrationBean(new RewriteFilter());
        rwFilter.setDispatcherTypes(EnumSet.of(DispatcherType.FORWARD, DispatcherType.REQUEST,
                DispatcherType.ASYNC, DispatcherType.ERROR));
        rwFilter.addUrlPatterns("/*");
        return rwFilter;
    }

    //This is here to accommodate spring mvc, rest and others
    @Bean
    public ViewResolver resolver() {
        InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
        viewResolver.setViewClass(JstlView.class);
        viewResolver.setPrefix(prefix);
        viewResolver.setSuffix(suffix);
        return viewResolver;
    }

    @Bean
    public FilterRegistrationBean filterRegistrationBean() {

        FilterRegistrationBean registration = new FilterRegistrationBean();
        registration.setFilter(fileUploadFilter());
        //registration.addUrlPatterns("/url/*");
        //registration.addInitParameter("paramName", "paramValue");
        registration.setName("PrimeFaces FileUpload Filter");
        registration.setOrder(1);
        return registration;
    }

    @Bean
    public FileUploadFilter fileUploadFilter(){
        return new FileUploadFilter();
    }


    @Bean
    public UrlBasedViewResolver faceletsViewResolver() {
        UrlBasedViewResolver resolver = new UrlBasedViewResolver();
        resolver.setViewClass(JsfView.class);
        resolver.setSuffix(".xhtml");

        return resolver;
    }

    /*@Bean
    public EmbeddedServletContainerCustomizer containerCustomizer() {

        return (container -> {
            ErrorPage error401Page = new ErrorPage(HttpStatus.UNAUTHORIZED, "/error/401.html");
            ErrorPage error404Page = new ErrorPage(HttpStatus.NOT_FOUND, "/error/404.html");
            ErrorPage error500Page = new ErrorPage(HttpStatus.INTERNAL_SERVER_ERROR, "/error/500.html");

            container.addErrorPages(error401Page, error404Page, error500Page);
        });
    }*/


}
