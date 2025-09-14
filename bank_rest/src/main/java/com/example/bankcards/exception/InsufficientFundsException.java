package com.example.bankcards.exception;

import java.math.BigDecimal;

public class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException(String message) {
        super(message);
    }
    
    public InsufficientFundsException(BigDecimal available, BigDecimal requested) {
        super("Insufficient funds. Available: " + available + ", Requested: " + requested);
    }
}