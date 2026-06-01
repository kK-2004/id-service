package com.kk2004.idservice.sdk;

public class IdClientException extends RuntimeException {
    public IdClientException(String message) {
        super(message);
    }

    public IdClientException(String message, Throwable cause) {
        super(message, cause);
    }
}
