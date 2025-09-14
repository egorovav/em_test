package com.example.bankcards.service;

import com.example.bankcards.dto.AdminCreateCardRequest;
import com.example.bankcards.dto.CardDto;
import com.example.bankcards.dto.UserDto;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.UserNotFoundException;
import com.example.bankcards.service.EncryptionService;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class AdminService {
    
    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final EncryptionService encryptionService;
    
    public AdminService(CardRepository cardRepository, UserRepository userRepository, EncryptionService encryptionService) {
        this.cardRepository = cardRepository;
        this.userRepository = userRepository;
        this.encryptionService = encryptionService;
    }
    
    public CardDto createCardForUser(AdminCreateCardRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new UserNotFoundException(request.getUserId()));
        
        String cardNumber = generateCardNumber();
        String encryptedCardNumber = encryptionService.encrypt(cardNumber);
        
        Card card = new Card(
                encryptedCardNumber,
                user,
                request.getExpiryDate(),
                CardStatus.ACTIVE,
                request.getInitialBalance()
        );
        
        Card savedCard = cardRepository.save(card);
        return mapToCardDto(savedCard);
    }
    
    public Page<CardDto> getAllCards(Pageable pageable) {
        return cardRepository.findAll(pageable)
                .map(this::mapToCardDto);
    }
    
    public CardDto activateCard(Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException(cardId));
        
        card.setStatus(CardStatus.ACTIVE);
        Card savedCard = cardRepository.save(card);
        return mapToCardDto(savedCard);
    }
    
    public CardDto blockCard(Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException(cardId));
        
        card.setStatus(CardStatus.BLOCKED);
        Card savedCard = cardRepository.save(card);
        return mapToCardDto(savedCard);
    }
    
    public String deleteCard(Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException(cardId));
        
        cardRepository.delete(card);
        return "Card deleted successfully";
    }
    
    public Page<UserDto> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable)
                .map(this::mapToUserDto);
    }
    
    public UserDto toggleUserStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        
        user.setEnabled(!user.isEnabled());
        User savedUser = userRepository.save(user);
        return mapToUserDto(savedUser);
    }
    
    private String generateCardNumber() {
        Random random = new Random();
        StringBuilder cardNumber = new StringBuilder();
        
        for (int i = 0; i < 16; i++) {
            cardNumber.append(random.nextInt(10));
        }
        
        return cardNumber.toString();
    }
    
    private CardDto mapToCardDto(Card card) {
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
    
    private UserDto mapToUserDto(User user) {
        return new UserDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.isEnabled(),
                user.getRoles().stream()
                        .map(Role::getName)
                        .map(Enum::name)
                        .toList()
        );
    }
}