package com.maloy.iremember.exceptions.finance;

public class ClientHasTransactionsException extends RuntimeException {
    public ClientHasTransactionsException(String message) {
        super(message);
    }
}
