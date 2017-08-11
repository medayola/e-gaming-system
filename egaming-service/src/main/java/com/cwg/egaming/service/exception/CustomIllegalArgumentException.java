package com.cwg.egaming.service.exception;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: December 22, 2016  21:31 PM
 * -------------------------------------------------------------
 */
public class CustomIllegalArgumentException extends Exception {

    //@formatter:off
    @Getter@Setter private String field;
    @Getter@Setter private String argumentSupplied;
    @Getter@Setter private String customMessageCode;
    @Getter@Setter private List args = new ArrayList<>();;
    //@formatter:on

    public CustomIllegalArgumentException(String field, String argumentSupplied) {
        this.field = field;
        this.argumentSupplied = argumentSupplied;
    }

    public CustomIllegalArgumentException(String customMessageCode, List<?> args) {
        this.field = field;
        this.argumentSupplied = argumentSupplied;
        this.customMessageCode = customMessageCode;
        this.args = args;
    }

    public CustomIllegalArgumentException(String field,
                                          String argumentSupplied,
                                          String customMessageCode, List<?> args) {
        this.field = field;
        this.argumentSupplied = argumentSupplied;
        this.customMessageCode = customMessageCode;
        this.args = args;
    }


}