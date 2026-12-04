package com.maloy.iremember.exceptions.finance;

import com.maloy.iremember.exceptions.common.NotFoundException;

public class TransactionNotFoundException extends NotFoundException {
    public TransactionNotFoundException(String message) {
        super(message);
    }
}
