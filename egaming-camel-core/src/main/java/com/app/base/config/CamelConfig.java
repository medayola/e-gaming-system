package com.app.base.config;


import com.cwg.egaming.domain.util.AppConstant;
import org.apache.camel.CamelContext;
import org.apache.camel.component.metrics.routepolicy.MetricsRoutePolicyFactory;
import org.apache.camel.component.properties.PropertiesComponent;
import org.apache.camel.processor.interceptor.Tracer;
import org.apache.camel.spring.javaconfig.CamelConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 6/16/17
 */
@Configuration
@ComponentScan(basePackages = AppConstant.API_BASE_PACKAGE)//here so as to look for Camel routes annotated with @Component.
public class CamelConfig  extends CamelConfiguration {

    private static final Logger LOGGER = LoggerFactory.getLogger(CamelConfig.class);

    @Value("${logging.trace.enabled}")
    private Boolean tracingEnabled;

    @Override
    protected void setupCamelContext(CamelContext camelContext) throws Exception {
        LOGGER.debug("************ about setting up CamelContext *************");
        PropertiesComponent pc = new PropertiesComponent();
        pc.setLocation("classpath:application.yml");
        camelContext.addComponent("properties", pc);
        // see if trace logging is turned on
        if (tracingEnabled) {
            camelContext.setTracing(true);
        }

        // enable performance metrics: http://www.davsclaus.com/2014/09/more-metrics-in-apache-camel-214.html
        camelContext.addRoutePolicyFactory(new MetricsRoutePolicyFactory());

        LOGGER.debug("************ finished setting up CamelContext *************");

        super.setupCamelContext(camelContext);
    }

    @Bean
    public Tracer camelTracer() {
        LOGGER.debug("************ about setting up camelTracer *************");
        Tracer tracer = new Tracer();
        tracer.setTraceExceptions(false);
        tracer.setTraceInterceptors(true);
//        tracer.setLogName(AppConstant.BASE_PACKAGE + ".api.trace");
        LOGGER.debug("************ finished setting up camelTracer *************");
        return tracer;
    }
}
