package com.cwg.egaming.service.exception;

import lombok.Getter;
import lombok.Setter;

/**
 * @author : Clement Nosariemen Ojo
 * @email :: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date ::: January 14, 2017  6:03 PM
 * -------------------------------------------------------------
 */
public class SystemMalfunctionException extends Exception{

	//@formatter:off
    @Getter@Setter private String className;
    @Getter@Setter private String argumentSupplied;
    //@formatter:on


	public SystemMalfunctionException(String className, String argumentSupplied) {
		this.className = className;
		this.argumentSupplied = argumentSupplied;
	}
}
