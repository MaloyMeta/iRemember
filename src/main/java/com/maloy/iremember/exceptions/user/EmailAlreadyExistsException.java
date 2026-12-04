package com.maloy.iremember.exceptions.user;

import com.maloy.iremember.exceptions.common.ConflictException;

public class EmailAlreadyExistsException extends ConflictException {
    public EmailAlreadyExistsException(String message) {
        super(message);
    }
}
