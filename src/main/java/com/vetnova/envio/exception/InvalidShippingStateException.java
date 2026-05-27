package com.vetnova.envio.exception;

public class InvalidShippingStateException extends RuntimeException {
    public InvalidShippingStateException(String message) {
        super(message);
    }
}
