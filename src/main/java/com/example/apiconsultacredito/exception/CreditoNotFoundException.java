package com.example.apiconsultacredito.exception;

public class CreditoNotFoundException extends RuntimeException {
    
    public CreditoNotFoundException(String message) {
        super(message);
    }
    
    public CreditoNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}