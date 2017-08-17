package com.cwg.egaming.web;

import com.cwg.egaming.domain.util.AppConstant;
import org.mvel2.util.Make;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.support.SpringBootServletInitializer;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 5/17/17
 */

@SpringBootApplication(scanBasePackages = {AppConstant.BASE_PACKAGE})
public class WebAppServer extends SpringBootServletInitializer {

    private static final Logger LOGGER = LoggerFactory.getLogger(WebAppServer.class);

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(WebAppServer.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(WebAppServer.class, args);
    }
}
