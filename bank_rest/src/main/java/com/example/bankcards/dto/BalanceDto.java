package com.example.bankcards.dto;

import java.math.BigDecimal;

public class BalanceDto {
    
    private Long cardId;
    private String maskedCardNumber;
    private BigDecimal balance;
    
    public BalanceDto() {}
    
    public BalanceDto(Long cardId, String maskedCardNumber, BigDecimal balance) {
        this.cardId = cardId;
        this.maskedCardNumber = maskedCardNumber;
        this.balance = balance;
    }
    
    public Long getCardId() {
        return cardId;
    }
    
    public void setCardId(Long cardId) {
        this.cardId = cardId;
    }
    
    public String getMaskedCardNumber() {
        return maskedCardNumber;
    }
    
    public void setMaskedCardNumber(String maskedCardNumber) {
        this.maskedCardNumber = maskedCardNumber;
    }
    
    public BigDecimal getBalance() {
        return balance;
    }
    
    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}