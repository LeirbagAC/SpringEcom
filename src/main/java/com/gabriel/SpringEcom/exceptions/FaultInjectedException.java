package com.gabriel.SpringEcom.exceptions;

public class FaultInjectedException extends RuntimeException {
    public FaultInjectedException(String message) {
        super(message);
    }

    public FaultInjectedException(String message, Throwable cause) {
        super(message, cause);
    }
}
