package com.pacelink.core.model;

public class InvalidActivityException extends RuntimeException {

    public InvalidActivityException(String message) {
        super(message);
    }

    public InvalidActivityException(String message, Throwable cause) {
        super(message, cause);
    }
}