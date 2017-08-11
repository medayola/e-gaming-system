package com.cwg.egaming.oauth.config;

import org.springframework.security.oauth2.provider.client.JdbcClientDetailsService;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: September 06, 2016  11:08 AM
 * -------------------------------------------------------------
 */

@Service
public class XCustomClientDetailsService extends JdbcClientDetailsService {

	public XCustomClientDetailsService(DataSource dataSource) {
		super(dataSource);
	}
}