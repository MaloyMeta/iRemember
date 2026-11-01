package com.maloy.iremember.exceptions;

import com.maloy.iremember.dto.exception.ErrorResponse;
import com.maloy.iremember.exceptions.finance.ClientHasTransactionsException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ClientHasTransactionsException.class)
    public ResponseEntity<ErrorResponse> handleHasTransactions(ClientHasTransactionsException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleIntegrity(DataIntegrityViolationException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse("Нельзя удалить: с этой записью связаны другие данные"));
    }
}