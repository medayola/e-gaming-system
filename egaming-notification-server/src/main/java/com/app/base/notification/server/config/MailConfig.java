package com.app.base.notification.server.config;


import com.app.base.notification.server.util.MessagingConstant;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import javax.inject.Inject;
import java.util.Properties;

/**
 * Mail sender configuration for sending emails.
 * Relies on the JavaMail API and Spring's JavaMail support.
 * Used by the Spring Integration "Signup Pipeline" and the "Invite" module.
 * @author Keith Donald
 */
@Configuration
@ComponentScan({MessagingConstant.BASE_PACKAGE})
public class MailConfig {

	@Inject
	private Environment environment;
	/**
	 * The Java Mail sender.
	 * It's not generally expected for mail sending to work in embedded mode.
	 * Since this mail sender is always invoked asynchronously, this won't cause problems for the developer.
	 */
	@Bean
	public JavaMailSender mailSender() {
		JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
		mailSender.setDefaultEncoding("UTF-8");
		mailSender.setHost(environment.getProperty("email.host"));
		mailSender.setPort(environment.getProperty("email.port", Integer.class, 25));
		mailSender.setUsername(environment.getProperty("email.username"));
		mailSender.setPassword(environment.getProperty("email.password"));

		Properties properties = new Properties();
		properties.put("mail.smtp.auth", environment.getProperty("email.smtpAuth"));
//		properties.put("mail.smtp.starttls.enable", true);
		properties.put("mail.smtp.starttls.enable", environment.getProperty("email.enableSsl"));
		properties.put("mail.smtps.ssl.trust", "*");
		properties.put("mail.debug", true);
		mailSender.setJavaMailProperties(properties);
		return mailSender;
	}

}