package com.maloy.iremember.exceptions.user;

import com.maloy.iremember.exceptions.common.ConflictException;

public class CompanyAlreadyExistsException extends ConflictException {
    public CompanyAlreadyExistsException(String message) {
        super(message);
    }
}
