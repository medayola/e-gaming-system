package com.cwg.egaming.api;


import com.cwg.egaming.domain.util.AppConstant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.oauth2.resource.ResourceServerProperties;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.config.annotation.web.configuration.EnableOAuth2Client;
import org.springframework.security.oauth2.config.annotation.web.configuration.EnableResourceServer;
import org.springframework.security.oauth2.provider.token.ResourceServerTokenServices;
import org.springframework.validation.beanvalidation.MethodValidationPostProcessor;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: August 23, 2016  11:39 PM
 * -------------------------------------------------------------
 */
@SpringBootApplication(scanBasePackages = {AppConstant.BASE_PACKAGE})
@EnableResourceServer
@EnableOAuth2Client
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true, securedEnabled = true)
public class ApiServer {

	private static final Logger LOGGER = LoggerFactory.getLogger(ApiServer.class);
	@Autowired
	private ResourceServerProperties sso;

	public static void main(String[] args) {
		ConfigurableApplicationContext context = SpringApplication.run(ApiServer.class, args);
	}

	@Bean
	public ResourceServerTokenServices myUserInfoTokenServices() {
		LOGGER.debug("about calling ResourceServerTokenServices myUserInfoTokenServices");
		return new CustomUserInfoTokenServices(sso.getUserInfoUri(), sso.getClientId());
	}


	/**
	 * this gives us the ability to use @Validated in our restControllers
	 * source: https://raymondhlee.wordpress.com/2015/08/29/validating-spring-mvc-request-mapping-method-parameters/
	 *
	 * @return
	 */
	@Bean
	public MethodValidationPostProcessor methodValidationPostProcessor() {
		return new MethodValidationPostProcessor();
	}


}
