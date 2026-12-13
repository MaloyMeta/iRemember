package com.maloy.iremember.exceptions.client;

public class ClientContactRequiredException extends RuntimeException {
    public ClientContactRequiredException(String message) {
        super(message);
    }
}
