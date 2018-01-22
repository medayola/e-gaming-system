package com.cwg.egaming.service.config;


import com.cwg.egaming.domain.util.AppConstant;
import com.zaxxer.hikari.HikariDataSource;
import org.dozer.DozerBeanMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import java.io.PrintWriter;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: July 7/23/2016 2:47 AM
 */
@Configuration
@EnableJpaRepositories(basePackages = {AppConstant.BASE_PACKAGE})
@EntityScan(basePackages = AppConstant.BASE_PACKAGE)
@EnableTransactionManagement
public class PersistenceConfig {

    @Value("${spring.datasource.username}")
    private String user;

    @Value("${spring.datasource.password}")
    private String password;

    @Value("${spring.datasource.url}")
    private String dataSourceUrl;

    @Value("${spring.datasource.driverClassName}")
    private String driverClassName;

    @Value("${spring.datasource.poolName}")
    private String poolName;

    @Value("${spring.datasource.connectionTimeout}")
    private int connectionTimeout;

    @Value("${spring.datasource.maxLifetime}")
    private int maxLifetime;

    @Value("${spring.datasource.maximumPoolSize}")
    private int maximumPoolSize;

    @Value("${spring.datasource.minimumIdle}")
    private int minimumIdle;

    @Value("${spring.datasource.idleTimeout}")
    private int idleTimeout;

    @Bean
    public HikariDataSource primaryDataSource() {
        final HikariDataSource ds = new HikariDataSource();
        ds.setDriverClassName(driverClassName);
        ds.setJdbcUrl(dataSourceUrl);

        ds.setUsername(user);
        ds.setPassword(password);
        ds.addDataSourceProperty("logWriter", new PrintWriter(System.out) + " \n************ HikariDatasource ******\n\n");

        ds.addDataSourceProperty("cachePrepStmts", true);
        ds.addDataSourceProperty("prepStmtCacheSize", 250);
        ds.addDataSourceProperty("prepStmtCacheSqlLimit", 2048);
        ds.addDataSourceProperty("useServerPrepStmts", true);

        ds.addDataSourceProperty("poolName", poolName);
        ds.addDataSourceProperty("maximumPoolSize", maximumPoolSize);
        ds.addDataSourceProperty("minimumIdle", minimumIdle);
        ds.addDataSourceProperty("connectionTimeout", connectionTimeout);
        ds.addDataSourceProperty("idleTimeout", idleTimeout);

        return ds;
    }

}