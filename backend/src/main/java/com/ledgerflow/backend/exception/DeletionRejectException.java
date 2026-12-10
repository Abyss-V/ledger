package com.ledgerflow.backend.exception;

public class DeletionRejectException extends RuntimeException {
    public DeletionRejectException(String message) {
        super(message);
    }
}
