package com.cwg.egaming.service.exception.security;

import org.springframework.security.core.AuthenticationException;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: December 22, 2016  21:31 PM
 * -------------------------------------------------------------
 */
public class UserDetailNotFoundException extends AuthenticationException {

    public UserDetailNotFoundException(String msg) {
        super(msg);
    }

    public UserDetailNotFoundException(String msg, Throwable t) {
        super(msg, t);
    }
}
