package com.cwg.egaming.web.config;

import org.springframework.web.WebApplicationInitializer;
import org.springframework.web.context.request.RequestContextListener;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.DispatcherServlet;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.ServletRegistration.Dynamic;


/**
 * WebApplicationInitializer class to register:
 * DispatcherServlet,
 * ContextLoaderListener
 * RequestContextListener
 *
 * @author Oli
 */
public class SpringWebInitializer implements WebApplicationInitializer {
	public void onStartup(ServletContext servletContext)
			throws ServletException {
		AnnotationConfigWebApplicationContext ctx =
				new AnnotationConfigWebApplicationContext();

		//ctx.register(SpringAppConfig.class);
		ctx.setServletContext(servletContext);

		//https://stackoverflow.com/questions/22729725/why-this-spring-application-with-java-based-configuration-dont-work-properly
		//servletContext.addListener(new ContextLoaderListener(ctx));
		servletContext.addListener(new RequestContextListener());

		Dynamic dynamic = servletContext.addServlet("dispatcher",
				new DispatcherServlet(ctx));
		dynamic.addMapping("/");
		dynamic.setLoadOnStartup(1);
	}



}