package com.cwg.egaming.web.config.security.auth;


import com.cwg.egaming.domain.util.AppUtil;
import com.cwg.egaming.service.config.security.auth.CustomUserDetailsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: July 7/30/2016 10:01 AM
 */
@Service
public class WebAppAuthenticationProvider implements AuthenticationProvider {

    private static final Logger LOGGER = LoggerFactory.getLogger(WebAppAuthenticationProvider.class);

    // Inject the CustomUserDetailsService
    @Autowired
    private CustomUserDetailsService xCustomUserDetailsService;

    /**
     * This method will be invoke from the class that controls the user view
     * @param authentication
     * @return
     * @throws AuthenticationException
     */
    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String username = authentication.getName().trim();
        String password = authentication.getCredentials().toString();

        LOGGER.info("\n*********************************Performing Web Application Authentication  for {} using the" +
                " AuthenticationProvider", username);
        // Check that the username and password has some content
        if (AppUtil.INSTANCE.isNullOrEmpty(username) && AppUtil.INSTANCE.isNullOrEmpty(password)) {
            LOGGER.error("The user entered an invalid email and password '{}'", username);
            throw new BadCredentialsException("Please enter a valid email and password to proceed");
        }

        return xCustomUserDetailsService.doAuthentication(username,password);
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return authentication.equals(UsernamePasswordAuthenticationToken.class);
    }
}
