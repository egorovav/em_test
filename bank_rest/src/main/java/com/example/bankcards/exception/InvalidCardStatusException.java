package com.example.bankcards.exception;

public class InvalidCardStatusException extends RuntimeException {
    public InvalidCardStatusException(String message) {
        super(message);
    }
    
    public InvalidCardStatusException(String currentStatus, String requiredStatus) {
        super("Invalid card status. Current: " + currentStatus + ", Required: " + requiredStatus);
    }
}