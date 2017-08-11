package com.cwg.egaming.oauth.config;


import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.config.security.auth.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.config.annotation.configurers.ClientDetailsServiceConfigurer;
import org.springframework.security.oauth2.config.annotation.web.configuration.AuthorizationServerConfigurerAdapter;
import org.springframework.security.oauth2.config.annotation.web.configuration.EnableAuthorizationServer;
import org.springframework.security.oauth2.config.annotation.web.configurers.AuthorizationServerEndpointsConfigurer;
import org.springframework.security.oauth2.config.annotation.web.configurers.AuthorizationServerSecurityConfigurer;
import org.springframework.security.oauth2.provider.token.TokenStore;
import org.springframework.security.oauth2.provider.token.store.JdbcTokenStore;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import javax.sql.DataSource;


/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: September 06, 2016  5:40 PM
 * -------------------------------------------------------------
 */
@WebAppConfiguration
public class OAuth2ConfigCustomUserDet {

	@Configuration
	@EnableAuthorizationServer
	@EnableWebMvc
	static class AuthorizationServerConfig extends AuthorizationServerConfigurerAdapter {

		@Autowired
		@Qualifier("authenticationManagerBean")
		private AuthenticationManager authenticationManager;

		/**
		 * THIS WILL ALWAYS USE THE USER DETAIL SERVICE BEAN
		 * CREATED IN WebSecurityConfig class below
		 */
		@Autowired
//        private UserDetailsService userDetailsService;
//        private XCustomUserDetailsService userDetailsService;
		private CustomUserDetailsService userDetailsService;

		@Autowired
		private DataSource dataSource;

		@Override
		public void configure(ClientDetailsServiceConfigurer clients) throws Exception {
			clients.withClientDetails(clientDetailsService());
		}

		@Override
		public void configure(AuthorizationServerEndpointsConfigurer endpoints) throws Exception {
			endpoints
					.tokenStore(tokenStore())

					.authenticationManager(this.authenticationManager)
					.userDetailsService(this.userDetailsService);

			endpoints
					.pathMapping("/oauth/confirm_access", "/api/oauth2/confirm_access")
					.pathMapping("/oauth/token", "/api/oauth2/token")
					.pathMapping("/oauth/check_token", "/api/oauth2/check_token")
					.pathMapping("/oauth/token_key", "/api/oauth2/token_key")
					.pathMapping("/oauth/authorize", "/api/oauth2/authorize");
		}

		@Bean
		public TokenStore tokenStore() {
			return new JdbcTokenStore(dataSource);
		}

		@Bean
		public XCustomClientDetailsService clientDetailsService() {
			return new XCustomClientDetailsService(dataSource);
		}

		@Override
		public void configure(AuthorizationServerSecurityConfigurer oauthServer) throws Exception {
			oauthServer
					.tokenKeyAccess("permitAll()")
					.checkTokenAccess("isAuthenticated()");
		}
	}

	@Configuration
	@EnableWebSecurity
	@EnableGlobalMethodSecurity(prePostEnabled = true, securedEnabled = true)
	public static class WebSecurityConfig extends WebSecurityConfigurerAdapter {


		//@AUTHOR JHIPSTER -- SecurityConfiguration
		@Override
		public void configure(WebSecurity web) throws Exception {
			web.ignoring()
					.antMatchers(HttpMethod.OPTIONS, "/**")
					.antMatchers("/app/**/*.{js,html}")
					.antMatchers("/bower_components/**")
					.antMatchers("/i18n/**")
					.antMatchers("/content/**")
					.antMatchers("/swagger-ui/index.html")
					.antMatchers("/test/**")
					.antMatchers("/h2-console/**");
		}

		//@formatter:off
        @Override
        protected void configure(HttpSecurity http) throws Exception {
            http
                    .authorizeRequests()
                    .anyRequest().authenticated()
            //@AUTHOR JHIPSTER -- SecurityConfiguration
            .and()
                    .authorizeRequests()
                    .antMatchers("/login").permitAll()
                    .antMatchers("/login.srf").permitAll()
                    .antMatchers("/api/register").permitAll()
                    .antMatchers("/api/activate").permitAll()
                    .antMatchers("/api/authenticate").permitAll()
                    .antMatchers("/api/account/reset_password/init").permitAll()
                    .antMatchers("/api/account/reset_password/finish").permitAll()
                    .antMatchers("/api/profile-info").permitAll()
                    .antMatchers("/api/**").authenticated()
                    .antMatchers("/websocket/tracker").hasAuthority(AppConstant.AuthoritiesConstants.ADMIN)
                    .antMatchers("/websocket/**").permitAll()
                    .antMatchers("/management/**").hasAuthority(AppConstant.AuthoritiesConstants.ADMIN)
                    .antMatchers("/v2/api-docs/**").permitAll()
                    .antMatchers("/swagger-resources/configuration/ui").permitAll()
                    .antMatchers("/swagger-ui/index.html").hasAuthority(AppConstant.AuthoritiesConstants.ADMIN);

        }
        //@formatter:on


		@Override
		protected void configure(AuthenticationManagerBuilder auth) throws Exception {
			auth
					.userDetailsService(userDetailsService())
					.passwordEncoder(passwordEncoder());
		}

		@Bean
		@Override
		public AuthenticationManager authenticationManagerBean() throws Exception {
			// Expose the Global AuthenticationManager
			return super.authenticationManagerBean();
		}

		@Bean
		public PasswordEncoder passwordEncoder() {
			return new BCryptPasswordEncoder();
		}

		@Bean
//       public XCustomUserDetailsService userDetailsService() {
//           return new XCustomUserDetailsService();
//       }
		public CustomUserDetailsService userDetailsService() {
			return new CustomUserDetailsService();
		}
	}
}
