package com.maloy.iremember.exceptions.client;

import com.maloy.iremember.exceptions.common.ConflictException;

public class ClientNoteAlreadyExistsException extends ConflictException {
    public ClientNoteAlreadyExistsException(String message) {
        super(message);
    }
}
