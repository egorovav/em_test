package com.example.bankcards.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;


import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class EncryptionServiceTest {

    private EncryptionService encryptionService;

    @BeforeEach
    void setUp() {
        encryptionService = new EncryptionService("testKey1234567890");
    }

    @Test
    void encrypt_Success() {
        // Given
        String plainText = "1234567890123456";

        // When
        String encrypted = encryptionService.encrypt(plainText);

        // Then
        assertNotNull(encrypted);
        assertNotEquals(plainText, encrypted);
    }

    @Test
    void decrypt_Success() {
        // Given
        String plainText = "1234567890123456";
        String encrypted = encryptionService.encrypt(plainText);

        // When
        String decrypted = encryptionService.decrypt(encrypted);

        // Then
        assertEquals(plainText, decrypted);
    }

    @Test
    void maskCardNumber_Success() {
        // Given
        String cardNumber = "1234567890123456";

        // When
        String masked = encryptionService.maskCardNumber(cardNumber);

        // Then
        assertEquals("**** **** **** 3456", masked);
    }

    @Test
    void maskCardNumber_ShortNumber() {
        // Given
        String cardNumber = "1234";

        // When
        String masked = encryptionService.maskCardNumber(cardNumber);

        // Then
        assertEquals("**** **** **** 1234", masked);
    }
}