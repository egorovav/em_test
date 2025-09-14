package com.example.bankcards.service;

import com.example.bankcards.dto.BalanceDto;
import com.example.bankcards.dto.CardDto;
import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.exception.AccessDeniedException;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.InsufficientFundsException;
import com.example.bankcards.exception.InvalidCardStatusException;
import com.example.bankcards.service.EncryptionService;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.CardRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class CardService {
    
    private final CardRepository cardRepository;
    private final EncryptionService encryptionService;
    
    public CardService(CardRepository cardRepository, EncryptionService encryptionService) {
        this.cardRepository = cardRepository;
        this.encryptionService = encryptionService;
    }
    
    public CardDto createCard(CreateCardRequest request, User owner) {
        String cardNumber = generateCardNumber();
        String encryptedCardNumber = encryptionService.encrypt(cardNumber);
        
        Card card = new Card(
                encryptedCardNumber,
                owner,
                request.getExpiryDate(),
                CardStatus.ACTIVE,
                request.getInitialBalance()
        );
        
        Card savedCard = cardRepository.save(card);
        return mapToDto(savedCard);
    }
    
    public Page<CardDto> getUserCards(User user, Pageable pageable) {
        return cardRepository.findByOwner(user, pageable)
                .map(this::mapToDto);
    }
    
    public Page<CardDto> getUserCardsByStatus(User user, CardStatus status, Pageable pageable) {
        return cardRepository.findByOwnerAndStatus(user, status, pageable)
                .map(this::mapToDto);
    }
    
    public CardDto blockCard(Long cardId, User user) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException(cardId));
        
        if (!card.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException();
        }
        
        card.setStatus(CardStatus.BLOCKED);
        Card savedCard = cardRepository.save(card);
        return mapToDto(savedCard);
    }
    
    public String transferBetweenCards(TransferRequest request, User user) {
        Card fromCard = cardRepository.findById(request.getFromCardId())
                .orElseThrow(() -> new CardNotFoundException(request.getFromCardId()));
        Card toCard = cardRepository.findById(request.getToCardId())
                .orElseThrow(() -> new CardNotFoundException(request.getToCardId()));
        
        // Проверка что карты разные
        if (request.getFromCardId().equals(request.getToCardId())) {
            throw new IllegalArgumentException("Cannot transfer to the same card");
        }
        
        // Проверка что обе карты принадлежат пользователю
        if (!fromCard.getOwner().getId().equals(user.getId()) || 
            !toCard.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException();
        }
        
        // Проверка статуса карт
        if (fromCard.getStatus() != CardStatus.ACTIVE) {
            throw new InvalidCardStatusException("Source card must be active. Current status: " + fromCard.getStatus());
        }
        if (toCard.getStatus() != CardStatus.ACTIVE) {
            throw new InvalidCardStatusException("Destination card must be active. Current status: " + toCard.getStatus());
        }
        
        // Проверка баланса
        if (fromCard.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientFundsException(fromCard.getBalance(), request.getAmount());
        }
        
        // Выполнение перевода
        fromCard.setBalance(fromCard.getBalance().subtract(request.getAmount()));
        toCard.setBalance(toCard.getBalance().add(request.getAmount()));
        
        cardRepository.save(fromCard);
        cardRepository.save(toCard);
        
        return "Transfer completed successfully";
    }
    
    public BalanceDto getCardBalance(Long cardId, User user) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException(cardId));
        
        if (!card.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException();
        }
        
        String decryptedCardNumber = encryptionService.decrypt(card.getEncryptedCardNumber());
        String maskedCardNumber = encryptionService.maskCardNumber(decryptedCardNumber);
        
        return new BalanceDto(card.getId(), maskedCardNumber, card.getBalance());
    }
    
    private String generateCardNumber() {
        Random random = new Random();
        StringBuilder cardNumber = new StringBuilder();
        
        for (int i = 0; i < 16; i++) {
            cardNumber.append(random.nextInt(10));
        }
        
        return cardNumber.toString();
    }
    
    private CardDto mapToDto(Card card) {
        String decryptedCardNumber = encryptionService.decrypt(card.getEncryptedCardNumber());
        String maskedCardNumber = encryptionService.maskCardNumber(decryptedCardNumber);
        
        return new CardDto(
                card.getId(),
                maskedCardNumber,
                card.getOwner().getFullName(),
                card.getExpiryDate(),
                card.getStatus(),
                card.getBalance()
        );
    }
}