package com.example.bankcards.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

public class AdminCreateCardRequest {
    
    @NotNull
    private Long userId;
    
    @NotNull
    @Positive
    private BigDecimal initialBalance;
    
    @NotNull
    @Future(message = "Expiry date must be in the future")
    private LocalDate expiryDate;
    
    public AdminCreateCardRequest() {}
    
    public AdminCreateCardRequest(Long userId, BigDecimal initialBalance, LocalDate expiryDate) {
        this.userId = userId;
        this.initialBalance = initialBalance;
        this.expiryDate = expiryDate;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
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