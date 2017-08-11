package com.cwg.egaming.service.exception;

/**
 * This exception is thrown if the image type submitted is invalid.
 *
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: December 22, 2016  21:31 PM
 * -------------------------------------------------------------
 */
public class InvalidImageTypeException extends Exception {

    public InvalidImageTypeException(String message) {
        super("could not process image of type => " + message);
    }

}