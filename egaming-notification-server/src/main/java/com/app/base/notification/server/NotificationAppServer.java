package com.app.base.notification.server;

import com.app.base.notification.server.util.MessagingConstant;
import com.cwg.egaming.domain.util.AppConstant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.actuate.autoconfigure.MetricFilterAutoConfiguration;
import org.springframework.boot.actuate.autoconfigure.MetricRepositoryAutoConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.hazelcast.HazelcastAutoConfiguration;
import org.springframework.boot.autoconfigure.liquibase.LiquibaseProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 6/15/17
 */
@SpringBootApplication(scanBasePackages = {AppConstant.BASE_PACKAGE, MessagingConstant.BASE_PACKAGE})
@EnableScheduling()
@EnableAutoConfiguration(exclude = {
        MetricFilterAutoConfiguration.class,
        MetricRepositoryAutoConfiguration.class,
        HazelcastAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.SecurityAutoConfiguration.class,
        org.springframework.boot.actuate.autoconfigure.ManagementWebSecurityAutoConfiguration.class
})
@EnableConfigurationProperties({LiquibaseProperties.class})
public class NotificationAppServer {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationAppServer.class);

    public static void main(String[] args) {
        SpringApplication.run(NotificationAppServer.class, args);
    }
}
