package com.cwg.egaming.service.exception;

import lombok.Getter;
import lombok.Setter;

/**
 * This exception is thrown if the wanted domain object is not found.
 *
 * @author .: Clement Nosariemen Ojo
 * @email ..: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @created : Jul 3, 2015 6:12:12 PM
 */
public class ModelNotFoundException extends Exception {

    //@formatter:off
    @Getter@Setter private String className;
    @Getter@Setter private String argumentSupplied;
    //@formatter:on


    public ModelNotFoundException(String className, String argumentSupplied) {
        this.className = className;
        this.argumentSupplied = argumentSupplied;
    }

}


