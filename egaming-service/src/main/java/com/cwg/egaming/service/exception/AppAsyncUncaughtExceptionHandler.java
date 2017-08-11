package com.cwg.egaming.service.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;

import java.lang.reflect.Method;

/**
 * @Author: Josiah Adetayo
 * @Email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @Created: 5/9/17
 */

public class AppAsyncUncaughtExceptionHandler implements AsyncUncaughtExceptionHandler {

    private final static Logger LOGGER = LoggerFactory.getLogger(AppAsyncUncaughtExceptionHandler.class);

    @Override
    public void handleUncaughtException(Throwable throwable, Method method, Object... objects) {
        LOGGER.error("\n****************************************************************\n" +
                "   Cause: {}\n   Method Name: {}\n   Object: {}\n" +
                "*********************************************************************\n",
                throwable.getLocalizedMessage(), method.getName(), objects);
        throwable.printStackTrace();
    }
}
