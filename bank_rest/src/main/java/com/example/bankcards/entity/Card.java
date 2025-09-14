package com.example.bankcards.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "cards")
public class Card {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "card_number", nullable = false, unique = true)
    @NotBlank
    private String encryptedCardNumber;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull
    private User owner;
    
    @Column(name = "expiry_date", nullable = false)
    @NotNull
    private LocalDate expiryDate;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @NotNull
    private CardStatus status;
    
    @Column(name = "balance", nullable = false, precision = 19, scale = 2)
    @NotNull
    @Positive
    private BigDecimal balance;
    
    public Card() {}
    
    public Card(String encryptedCardNumber, User owner, LocalDate expiryDate, CardStatus status, BigDecimal balance) {
        this.encryptedCardNumber = encryptedCardNumber;
        this.owner = owner;
        this.expiryDate = expiryDate;
        this.status = status;
        this.balance = balance;
    }
    
    public String getMaskedCardNumber() {
        if (encryptedCardNumber == null || encryptedCardNumber.length() < 4) {
            return "****";
        }
        String lastFour = encryptedCardNumber.substring(encryptedCardNumber.length() - 4);
        return "**** **** **** " + lastFour;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getEncryptedCardNumber() {
        return encryptedCardNumber;
    }
    
    public void setEncryptedCardNumber(String encryptedCardNumber) {
        this.encryptedCardNumber = encryptedCardNumber;
    }
    
    public User getOwner() {
        return owner;
    }
    
    public void setOwner(User owner) {
        this.owner = owner;
    }
    
    public LocalDate getExpiryDate() {
        return expiryDate;
    }
    
    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }
    
    public CardStatus getStatus() {
        return status;
    }
    
    public void setStatus(CardStatus status) {
        this.status = status;
    }
    
    public BigDecimal getBalance() {
        return balance;
    }
    
    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}