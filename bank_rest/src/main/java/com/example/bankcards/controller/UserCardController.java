package com.example.bankcards.controller;

import com.example.bankcards.dto.BalanceDto;
import com.example.bankcards.dto.CardDto;
import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user/cards")
@Tag(name = "User Cards", description = "Управление картами пользователя")
@SecurityRequirement(name = "Bearer Authentication")
public class UserCardController {
    
    private final CardService cardService;
    
    public UserCardController(CardService cardService) {
        this.cardService = cardService;
    }
    
    // Создание карт доступно только администраторам через /api/admin/cards
    
    @GetMapping
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Мои карты", description = "Получить список своих карт с пагинацией")
    public ResponseEntity<Page<CardDto>> getMyCards(@AuthenticationPrincipal User user,
                                                   Pageable pageable) {
        Page<CardDto> cards = cardService.getUserCards(user, pageable);
        return ResponseEntity.ok(cards);
    }
    
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Карты по статусу", description = "Получить свои карты по статусу")
    public ResponseEntity<Page<CardDto>> getCardsByStatus(@PathVariable CardStatus status,
                                                         @AuthenticationPrincipal User user,
                                                         Pageable pageable) {
        Page<CardDto> cards = cardService.getUserCardsByStatus(user, status, pageable);
        return ResponseEntity.ok(cards);
    }
    
    @PutMapping("/{cardId}/block")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Заблокировать карту", description = "Запросить блокировку своей карты")
    public ResponseEntity<CardDto> blockCard(@PathVariable Long cardId,
                                           @AuthenticationPrincipal User user) {
        CardDto card = cardService.blockCard(cardId, user);
        return ResponseEntity.ok(card);
    }
    
    @PostMapping("/transfer")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Перевод между картами", description = "Перевод средств между своими картами")
    public ResponseEntity<String> transferBetweenCards(@Valid @RequestBody TransferRequest request,
                                                      @AuthenticationPrincipal User user) {
        String result = cardService.transferBetweenCards(request, user);
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/{cardId}/balance")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Баланс карты", description = "Получить баланс конкретной карты")
    public ResponseEntity<BalanceDto> getCardBalance(@PathVariable Long cardId,
                                                    @AuthenticationPrincipal User user) {
        BalanceDto balance = cardService.getCardBalance(cardId, user);
        return ResponseEntity.ok(balance);
    }
}