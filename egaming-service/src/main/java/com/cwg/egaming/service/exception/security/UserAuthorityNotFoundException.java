package com.cwg.egaming.service.exception.security;

import org.springframework.security.core.AuthenticationException;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: December 22, 2016  21:31 PM
 * -------------------------------------------------------------
 */
public class UserAuthorityNotFoundException extends AuthenticationException {

    public UserAuthorityNotFoundException(String msg) {
        super(msg);
    }

    public UserAuthorityNotFoundException(String msg, Throwable t) {
        super(msg, t);
    }
}
