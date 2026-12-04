package com.maloy.iremember.exceptions.client;

import com.maloy.iremember.exceptions.common.NotFoundException;

public class ClientNotFoundException extends NotFoundException {
    public ClientNotFoundException(String message) {
        super(message);
    }
}
