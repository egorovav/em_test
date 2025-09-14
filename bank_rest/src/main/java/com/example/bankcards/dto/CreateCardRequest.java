package com.example.bankcards.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

public class CreateCardRequest {
    
    @NotNull
    @Positive
    private BigDecimal initialBalance;
    
    @NotNull
    @Future(message = "Expiry date must be in the future")
    private LocalDate expiryDate;
    
    public CreateCardRequest() {}
    
    public CreateCardRequest(BigDecimal initialBalance, LocalDate expiryDate) {
        this.initialBalance = initialBalance;
        this.expiryDate = expiryDate;
    }
    
    public BigDecimal getInitialBalance() {
        return initialBalance;
    }
    
    public void setInitialBalance(BigDecimal initialBalance) {
        this.initialBalance = initialBalance;
    }
    
    public LocalDate getExpiryDate() {
        return expiryDate;
    }
    
    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }
}