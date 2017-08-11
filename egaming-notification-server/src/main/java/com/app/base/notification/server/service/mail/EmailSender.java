package com.app.base.notification.server.service.mail;


import com.app.base.notification.server.dto.GenericMailDto;
import com.app.base.notification.server.dto.XNotificationUser;
import org.apache.camel.Body;
import org.apache.commons.lang.CharEncoding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.core.env.Environment;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.javamail.MimeMessagePreparator;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring4.SpringTemplateEngine;

import javax.inject.Inject;
import javax.mail.Message;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Date;
import java.util.Locale;


/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: November 20, 2016  1:55 AM
 * -------------------------------------------------------------
 */
@Service
public class EmailSender {
    private static final Logger LOGGER = LoggerFactory.getLogger(EmailSender.class);

    @Inject
    private JavaMailSender mailSender; // MailSender interface defines a strategy

    @Inject
    private Environment environment;

    @Inject
    private SpringTemplateEngine templateEngine;

	@Inject
	private MessageSource messageSource;

	private static final String USER = "user";
	private static final String BASE_URL = "baseUrl";



    public void processEmail(@Body GenericMailDto genericMailDto){
        LOGGER.info("about sending email");

        MimeMessagePreparator messagePreparator = mimeMessage -> {
            MimeMessageHelper message = new MimeMessageHelper(mimeMessage);
            message.setReplyTo(new InternetAddress(environment.getProperty("email.replyTo")));
            message.setPriority(1);
            //message.setBcc("");
            message.setFrom(new InternetAddress(environment.getProperty("email.from")));
            message.setSubject(genericMailDto.getEmailSubject());
            message.setSentDate(new Date());

            int size = genericMailDto.getEmailRecipients().size();
            InternetAddress[] addressTo = new InternetAddress[size];
            for (int i = 0; i < size; i++)
            {
                addressTo[i] = new InternetAddress(genericMailDto.getEmailRecipients().get(i));
            }
            mimeMessage.addRecipients(Message.RecipientType.TO, addressTo);

            message.setText(genericMailDto.getEmailBody(), true);
        };
        mailSender.send(messagePreparator);

        LOGGER.info("finished sending email");
    }



	@Async
	public void sendEmail(String to, String subject, String content, boolean isMultipart, boolean isHtml) {
		LOGGER.debug("Send e-mail[multipart '{}' and html '{}'] to '{}' with subject '{}' and content={}",
				isMultipart, isHtml, to, subject, content);

		// Prepare message using a Spring helper
		MimeMessage mimeMessage = mailSender.createMimeMessage();
		try {
			MimeMessageHelper message = new MimeMessageHelper(mimeMessage, isMultipart, CharEncoding.UTF_8);
			message.setTo(to);
			message.setFrom(environment.getProperty("email.from"));
			message.setSubject(subject);
			message.setText(content, isHtml);
			mailSender.send(mimeMessage);
			LOGGER.debug("Sent e-mail to User '{}'", to);
		} catch (Exception e) {
			LOGGER.warn("E-mail could not be sent to user '{}'", to, e);
		}
	}

	@Async
	public void sendActivationEmail(XNotificationUser user, String baseUrl) {
		LOGGER.debug("Sending activation e-mail to '{}'", user.getEmail());
		Locale locale = Locale.forLanguageTag(user.getLangKey());
		Context context = new Context(locale);
//		OfflineSpringWebContext context = new OfflineSpringWebContext();
		context.setVariable(USER, user);
		context.setVariable(BASE_URL, baseUrl);
		String content = templateEngine.process("activationEmail", context);
		String subject = messageSource.getMessage("email.activation.title", null, locale);
		sendEmail(user.getEmail(), subject, content, false, true);
	}

}

