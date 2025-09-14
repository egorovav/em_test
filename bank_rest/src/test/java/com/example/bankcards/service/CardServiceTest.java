package com.example.bankcards.service;

import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.*;
import com.example.bankcards.repository.CardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private EncryptionService encryptionService;

    @InjectMocks
    private CardService cardService;

    private User user;
    private Card card1;
    private Card card2;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("testuser");

        card1 = new Card();
        card1.setId(1L);
        card1.setEncryptedCardNumber("encrypted123");
        card1.setOwner(user);
        card1.setStatus(CardStatus.ACTIVE);
        card1.setBalance(new BigDecimal("1000.00"));
        card1.setExpiryDate(LocalDate.now().plusYears(1));

        card2 = new Card();
        card2.setId(2L);
        card2.setEncryptedCardNumber("encrypted456");
        card2.setOwner(user);
        card2.setStatus(CardStatus.ACTIVE);
        card2.setBalance(new BigDecimal("500.00"));
        card2.setExpiryDate(LocalDate.now().plusYears(1));
    }

    @Test
    void transferBetweenCards_Success() {
        // Given
        TransferRequest request = new TransferRequest(1L, 2L, new BigDecimal("100.00"));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card1));
        when(cardRepository.findById(2L)).thenReturn(Optional.of(card2));

        // When
        String result = cardService.transferBetweenCards(request, user);

        // Then
        assertEquals("Transfer completed successfully", result);
        assertEquals(new BigDecimal("900.00"), card1.getBalance());
        assertEquals(new BigDecimal("600.00"), card2.getBalance());
        verify(cardRepository, times(2)).save(any(Card.class));
    }

    @Test
    void transferBetweenCards_InsufficientFunds() {
        // Given
        TransferRequest request = new TransferRequest(1L, 2L, new BigDecimal("1500.00"));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card1));
        when(cardRepository.findById(2L)).thenReturn(Optional.of(card2));

        // When & Then
        assertThrows(InsufficientFundsException.class, () -> 
            cardService.transferBetweenCards(request, user));
    }

    @Test
    void transferBetweenCards_SameCard() {
        // Given
        TransferRequest request = new TransferRequest(1L, 1L, new BigDecimal("100.00"));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card1));

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> 
            cardService.transferBetweenCards(request, user));
    }

    @Test
    void transferBetweenCards_BlockedCard() {
        // Given
        card1.setStatus(CardStatus.BLOCKED);
        TransferRequest request = new TransferRequest(1L, 2L, new BigDecimal("100.00"));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card1));
        when(cardRepository.findById(2L)).thenReturn(Optional.of(card2));

        // When & Then
        assertThrows(InvalidCardStatusException.class, () -> 
            cardService.transferBetweenCards(request, user));
    }

    @Test
    void blockCard_Success() {
        // Given
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card1));
        when(cardRepository.save(card1)).thenReturn(card1);
        when(encryptionService.decrypt(any())).thenReturn("1234567890123456");
        when(encryptionService.maskCardNumber(any())).thenReturn("**** **** **** 3456");

        // When
        var result = cardService.blockCard(1L, user);

        // Then
        assertEquals(CardStatus.BLOCKED, card1.getStatus());
        verify(cardRepository).save(card1);
    }

    @Test
    void blockCard_CardNotFound() {
        // Given
        when(cardRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(CardNotFoundException.class, () -> 
            cardService.blockCard(1L, user));
    }

    @Test
    void getCardBalance_Success() {
        // Given
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card1));
        when(encryptionService.decrypt(any())).thenReturn("1234567890123456");
        when(encryptionService.maskCardNumber(any())).thenReturn("**** **** **** 3456");

        // When
        var result = cardService.getCardBalance(1L, user);

        // Then
        assertEquals(new BigDecimal("1000.00"), result.getBalance());
        assertEquals("**** **** **** 3456", result.getMaskedCardNumber());
    }
}