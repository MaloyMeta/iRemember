package com.maloy.iremember.exceptions.client;

import com.maloy.iremember.exceptions.common.NotFoundException;

public class ClientNoteNotFoundException extends NotFoundException {
    public ClientNoteNotFoundException(String message) {
        super(message);
    }
}
