package com.maloy.iremember.exceptions.user;

import com.maloy.iremember.exceptions.common.NotFoundException;

public class UserNotFoundException extends NotFoundException {
    public UserNotFoundException(String message) {
        super(message);
    }
}
