package com.maloy.iremember.exceptions.finance;

import com.maloy.iremember.exceptions.common.ConflictException;

public class ClientHasTransactionsException extends ConflictException {
    public ClientHasTransactionsException(String message) {
        super(message);
    }
}
