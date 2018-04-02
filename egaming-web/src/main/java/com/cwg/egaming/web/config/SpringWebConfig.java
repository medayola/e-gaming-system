package com.cwg.egaming.web.config;


import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.web.config.security.MultiAppSecurityConfiguration;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JSR310Module;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.embedded.ConfigurableEmbeddedServletContainer;
import org.springframework.boot.context.embedded.EmbeddedServletContainerCustomizer;
import org.springframework.boot.web.servlet.ErrorPage;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.*;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.faces.mvc.JsfView;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.DefaultServletHandlerConfigurer;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;
import org.springframework.web.servlet.mvc.SimpleControllerHandlerAdapter;
import org.springframework.web.servlet.view.UrlBasedViewResolver;

import java.util.List;


/**
 * author   : Clement Nosariemen Ojo
 * email    : clement.ojo@live.com, clement.ojo@cwlgroup.com
 * date     : May 11, 2016  10:05 AM
 */
@Configuration
@ComponentScan(
		basePackages = {AppConstant.BASE_PACKAGE},
		scopedProxy = ScopedProxyMode.TARGET_CLASS)
//@PropertySource("classpath:application.yml")
@Import({
		MultiAppSecurityConfiguration.class
})

public class         SpringWebConfig extends WebMvcConfigurerAdapter {

	/*@Value("${biller.image.file.path}")
	private String billerImagePath;
*/

	private static final Logger LOGGER = LoggerFactory.getLogger(SpringWebConfig.class);
	private static final String MESSAGE_SOURCE_BASE_NAME = "i18n/messages";

	@Bean
	public static PropertySourcesPlaceholderConfigurer placeHolderConfigurer() {
		return new PropertySourcesPlaceholderConfigurer();
	}

	@Bean
	public UrlBasedViewResolver faceletsViewResolver() {
		UrlBasedViewResolver resolver = new UrlBasedViewResolver();
		resolver.setViewClass(JsfView.class);
		//resolver.setPrefix("/WEB-INF/");
		resolver.setSuffix(".xhtml");

		return resolver;
	}

	@Bean
	public SimpleControllerHandlerAdapter simpleControllerHandlerAdapter() {
		return new SimpleControllerHandlerAdapter();
	}

	@Override
	public void addViewControllers(ViewControllerRegistry registry) {
		registry.addViewController("/").setViewName("forward:/index.xhtml");
	}


	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		LOGGER.debug("about to addResourceHandlers");

        registry.addResourceHandler("/resources/**")
                .addResourceLocations("/resources/")
		        .setCachePeriod(0);

		/*registry.addResourceHandler("/biller-logo*//**")
				.addResourceLocations("file:"+billerImagePath);*/

		super.addResourceHandlers(registry);

//		registry.addResourceHandler("/**")
//		 		.addResourceLocations("/")
//				.setCachePeriod(0);

		LOGGER.debug("finished doing addResourceHandlers");
	}

	@Override
	public void configureDefaultServletHandling(DefaultServletHandlerConfigurer configurer) {
		configurer.enable();
	}

	@Bean
	public MessageSource messageSource() {
		LOGGER.debug("inside messageSource");

		ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();

		messageSource.setBasename(MESSAGE_SOURCE_BASE_NAME);
		messageSource.setUseCodeAsDefaultMessage(true);
		LOGGER.debug("leaving messageSource");

		return messageSource;
	}

	@Override
	public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
		LOGGER.debug("inside configureMessageConverters");
		com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();

		objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
		objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
		objectMapper.registerModule(new JSR310Module());

		objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

		MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
		converter.setObjectMapper(objectMapper);

		converters.add(converter);
		LOGGER.debug("leaving configureMessageConverters");

	}

	@Bean
	public EmbeddedServletContainerCustomizer containerCustomizer() {

		return new EmbeddedServletContainerCustomizer() {
			@Override
			public void customize(ConfigurableEmbeddedServletContainer container)
			{
				ErrorPage error401Page = new ErrorPage(HttpStatus.UNAUTHORIZED, "/error/404.xhtml");
				ErrorPage error404Page = new ErrorPage(HttpStatus.NOT_FOUND, "/error/404.xhtml");
				ErrorPage error500Page = new ErrorPage(HttpStatus.INTERNAL_SERVER_ERROR, "/error/500.xhtml");
				ErrorPage error503Page = new ErrorPage(RuntimeException.class,"/error/500.xhtml");

				container.addErrorPages(error401Page,error404Page,error500Page,error503Page);

			}
		};
	}


}