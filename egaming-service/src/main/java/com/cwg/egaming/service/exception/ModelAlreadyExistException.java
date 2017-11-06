package com.cwg.egaming.service.exception;

import lombok.Getter;
import lombok.Setter;


/**
 * This exception is thrown if the wanted model already exists.
 *
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: December 22, 2016  21:31 PM
 * -------------------------------------------------------------
 */
public class ModelAlreadyExistException extends Exception {

    //@formatter:off
    @Getter@Setter private String fieldOrClassName;
    @Getter@Setter private String argumentSupplied;
    //@formatter:on

    public ModelAlreadyExistException(String fieldOrClassName, String argumentSupplied) {
        this.fieldOrClassName = fieldOrClassName;
        this.argumentSupplied = argumentSupplied;
    }
}
