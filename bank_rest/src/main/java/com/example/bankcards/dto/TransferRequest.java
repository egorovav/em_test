package com.example.bankcards.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;

public class TransferRequest {
    
    @NotNull
    private Long fromCardId;
    
    @NotNull
    private Long toCardId;
    
    @NotNull
    @Positive
    @DecimalMin(value = "0.01", message = "Amount must be at least 0.01")
    private BigDecimal amount;
    
    public TransferRequest() {}
    
    public TransferRequest(Long fromCardId, Long toCardId, BigDecimal amount) {
        this.fromCardId = fromCardId;
        this.toCardId = toCardId;
        this.amount = amount;
    }
    
    public Long getFromCardId() {
        return fromCardId;
    }
    
    public void setFromCardId(Long fromCardId) {
        this.fromCardId = fromCardId;
    }
    
    public Long getToCardId() {
        return toCardId;
    }
    
    public void setToCardId(Long toCardId) {
        this.toCardId = toCardId;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}