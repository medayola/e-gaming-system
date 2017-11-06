package com.cwg.egaming.web.config.security;

import com.cwg.egaming.web.config.security.auth.WebAppAuthenticationProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;

import java.util.Arrays;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: July 7/30/2016 10:43 AM
 */
@EnableWebSecurity
public class MultiAppSecurityConfiguration {

    private static final Logger LOGGER = LoggerFactory.getLogger(MultiAppSecurityConfiguration.class);

    @Configuration
    @EnableGlobalMethodSecurity(prePostEnabled = true, securedEnabled = true)
    public static class FormLoginWebSecurityConfigurerAdapter extends WebSecurityConfigurerAdapter {

        @Override
        public void configure(WebSecurity web)
                throws Exception {
            web.ignoring()
                    .antMatchers("/resources/**",
                            "/bootstrap/**",
                            "/javax.faces.resource/**",
                            "**.ico",
                            "/**/favicon.ico",
                            "/css/**",
                            "/images/**",
                            "/js/**"
                    );
        }

        @Override
        protected void configure(HttpSecurity http)
                throws Exception {
            http
                    //	just for easier debugging, not used in production
                    .csrf()
                    .disable()
                    .authorizeRequests()
                    .antMatchers("/").permitAll()
                    .antMatchers("/api/v1/egms/**").permitAll()
                    .antMatchers("/account/**").permitAll()
                    .antMatchers("/ss/**").permitAll()
                    .antMatchers("/pay/**").permitAll()
                    //.antMatchers("/forgotPassword").permitAll()
                    .antMatchers("/index").permitAll()
                    .antMatchers("/forgotPassword").permitAll()
                    .antMatchers("/api/v1/route-manager/**").permitAll()
                    .antMatchers("/app/**").authenticated()
                    .antMatchers("/oauth/authorize/**").permitAll()
                    .anyRequest().authenticated()//remove this line and all other stuff like css not loaded will load, but use fine regex and put those exclusion lists up above in the configure method...
                    .and()
                    .formLogin()
                    .loginPage("/")
                    .loginProcessingUrl("/j_spring_security_check")
                    .failureUrl("/account/sign-in?status=error")
                    .defaultSuccessUrl("/profile")
                    .usernameParameter("loginForm:j_id_8")
                    .passwordParameter("loginForm:j_id_a")
                    .permitAll()
                    .and()
                    .logout()
                    .logoutUrl("/logout")
                    .logoutSuccessUrl("/account/sign-in?status=logout")
                    .invalidateHttpSession(true).deleteCookies("JSESSIONID")
                    .permitAll()
                    .deleteCookies("JSESSIONID");


        }

        @Bean
        public AuthenticationProvider webAppAuthenticationProvider()
                throws Exception {
            return new WebAppAuthenticationProvider();
        }

        //

        /**
         * AuthenticationProviders are usually tried in order until one provides a non-null response. A non-null response
         * indicates the provider had authority to decide on the authentication request and no further providers are tried.
         * <p>
         * http://stackoverflow.com/questions/9303502/multiple-authentication-providers-in-spring-security
         * you can specify as many providers as you want.
         * They will be checked in same order you declared them inside the authentication-manager tag.
         * Once a successful authentication is made, it will stop polling the providers.
         * If any provider throws an AccountStatusException it will also break the polling.
         *
         * @return
         * @throws Exception
         */
        @Bean
        public AuthenticationManager authenticationManager()
                throws Exception {
            AuthenticationManager authenticationManager = new ProviderManager(
                    Arrays.asList(
//						apiUsernamePasswordAuthenticationProvider(),
//						tokenAuthenticationProvider(),
                            webAppAuthenticationProvider()
                    ));
            return authenticationManager;
        }

    }

}
