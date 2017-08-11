package com.cwg.egaming.oauth;


import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.oauth.config.XTrustProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.config.annotation.web.configuration.EnableAuthorizationServer;
import org.springframework.security.oauth2.config.annotation.web.configuration.EnableResourceServer;
import org.springframework.security.oauth2.provider.OAuth2Authentication;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.net.ssl.HttpsURLConnection;
import java.security.Principal;

@RestController
@EnableResourceServer
@EnableAuthorizationServer
@SpringBootApplication(scanBasePackages = {AppConstant.BASE_PACKAGE})
//@EnableConfigurationProperties({SupersunProperties.class, LiquibaseProperties.class})
public class OAuthServer {

	private static final Logger LOGGER = LoggerFactory.getLogger(OAuthServer.class);

	static {
		// for localhost testing only
		LOGGER.warn("Will now disable hostname check in SSL, only to be used during development");
		HttpsURLConnection.setDefaultHostnameVerifier((hostname, sslSession) -> true);
		XTrustProvider.install();
		LOGGER.warn("finished disabling hostname check in SSL, only to be used during development");
	}

	public static void main(String[] args) {

		SpringApplication.run(OAuthServer.class, args);
	}

	//http://41.78.157.183:9999/uaa/user
	//@PreAuthorize("#oauth2.hasScope('ui')")
	@RequestMapping("/user")
	public Principal user(Principal user, OAuth2Authentication auth) {

		LOGGER.info("about getting user details");

		Authentication a = SecurityContextHolder.getContext().getAuthentication();

		String clientId = ((OAuth2Authentication) a).getOAuth2Request().getClientId();

		Authentication userAuthentication = ((OAuth2Authentication) a).getUserAuthentication();
//        CurrentAppUserDto currentAppUserDto = (CurrentAppUserDto)userAuthentication.getPrincipal();

		//      OAuth2Request oAuth2Request = auth.getOAuth2Request();
//        User oAuth2Requestx = (User) auth.getPrincipal();
//        CurrentAppUserDto oAuth2Requestx = (CurrentAppUserDto)auth.getPrincipal();

		LOGGER.info(" principal --- {}", user);
//        LOGGER.info(" oAuth2Requestx --- {}", oAuth2Requestx);
		LOGGER.info(" auth --- {}", auth);
		LOGGER.info(" auth.getOAuth2Request --- {}", auth.getOAuth2Request());
		LOGGER.info(" clientId --- {}", clientId);
		LOGGER.info(" getUserAuthentication --- {}", userAuthentication);
//        LOGGER.info(" currentAppUserDto --- {}", currentAppUserDto);


		return user;
	}
}
