package com.example.bankcards.controller;

import com.example.bankcards.dto.AdminCreateCardRequest;
import com.example.bankcards.dto.CardDto;
import com.example.bankcards.dto.UserDto;
import com.example.bankcards.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Admin", description = "Административные функции")
@SecurityRequirement(name = "Bearer Authentication")
public class AdminController {
    
    private final AdminService adminService;
    
    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }
    
    @PostMapping("/cards")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Создать карту", description = "Создание карты для пользователя")
    public ResponseEntity<CardDto> createCard(@Valid @RequestBody AdminCreateCardRequest request) {
        CardDto card = adminService.createCardForUser(request);
        return ResponseEntity.ok(card);
    }
    
    @GetMapping("/cards")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Все карты", description = "Просмотр всех карт в системе")
    public ResponseEntity<Page<CardDto>> getAllCards(Pageable pageable) {
        Page<CardDto> cards = adminService.getAllCards(pageable);
        return ResponseEntity.ok(cards);
    }
    
    @PutMapping("/cards/{cardId}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Активировать карту", description = "Активация заблокированной карты")
    public ResponseEntity<CardDto> activateCard(@PathVariable Long cardId) {
        CardDto card = adminService.activateCard(cardId);
        return ResponseEntity.ok(card);
    }
    
    @PutMapping("/cards/{cardId}/block")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Заблокировать карту", description = "Блокировка карты")
    public ResponseEntity<CardDto> blockCard(@PathVariable Long cardId) {
        CardDto card = adminService.blockCard(cardId);
        return ResponseEntity.ok(card);
    }
    
    @DeleteMapping("/cards/{cardId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Удалить карту", description = "Удаление карты из системы")
    public ResponseEntity<String> deleteCard(@PathVariable Long cardId) {
        String result = adminService.deleteCard(cardId);
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Все пользователи", description = "Просмотр всех пользователей")
    public ResponseEntity<Page<UserDto>> getAllUsers(Pageable pageable) {
        Page<UserDto> users = adminService.getAllUsers(pageable);
        return ResponseEntity.ok(users);
    }
    
    @PutMapping("/users/{userId}/toggle-status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Изменить статус пользователя", description = "Активировать/деактивировать пользователя")
    public ResponseEntity<UserDto> toggleUserStatus(@PathVariable Long userId) {
        UserDto user = adminService.toggleUserStatus(userId);
        return ResponseEntity.ok(user);
    }
}