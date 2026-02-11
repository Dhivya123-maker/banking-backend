package com.bank.bank_backend.controller;

import com.bank.bank_backend.model.entity.dto.*;
import com.bank.bank_backend.security.JwtTokenProvider;
import com.bank.bank_backend.service.CardService;
import com.bank.bank_backend.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/cards")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*", maxAge = 3600)
public class CardController {

    private final CardService cardService;
    private final JwtTokenProvider jwtTokenProvider;

    private Long extractUserId(String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            Long userId = jwtTokenProvider.getUserIdFromToken(token);

            if (userId == null) {
                throw new BusinessException("Invalid authentication token");
            }

            return userId;
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            throw new BusinessException("Session expired. Please login again.");
        } catch (Exception e) {
            throw new BusinessException("Invalid authentication token");
        }
    }

    /**
     * Get all cards for user
     */
    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<CardDTO>>> getAllCards(
            @RequestHeader("Authorization") String authHeader) {

        Long userId = extractUserId(authHeader);
        log.info("Get all cards for user: {}", userId);

        return ResponseEntity.ok(cardService.getAllCards(userId));
    }

    /**
     * Get active cards only
     */
    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<CardDTO>>> getActiveCards(
            @RequestHeader("Authorization") String authHeader) {

        Long userId = extractUserId(authHeader);
        log.info("Get active cards for user: {}", userId);

        return ResponseEntity.ok(cardService.getActiveCards(userId));
    }

    /**
     * Get card by ID
     */
    @GetMapping("/{cardId}")
    public ResponseEntity<ApiResponse<CardDTO>> getCardById(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long cardId) {

        Long userId = extractUserId(authHeader);
        log.info("Get card {} for user: {}", cardId, userId);

        return ResponseEntity.ok(cardService.getCardById(userId, cardId));
    }

    /**
     * Add new card
     */
    @PostMapping("/add")
    public ResponseEntity<ApiResponse<CardDTO>> addCard(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody AddCardRequest request) {

        Long userId = extractUserId(authHeader);
        log.info("Add card for user: {}", userId);

        return ResponseEntity.ok(cardService.addCard(userId, request));
    }

    /**
     * Update card status (block/unblock)
     */
    @PutMapping("/{cardId}/status")
    public ResponseEntity<ApiResponse<CardDTO>> updateCardStatus(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long cardId,
            @RequestBody Map<String, String> body) {

        Long userId = extractUserId(authHeader);
        String status = body.get("status");

        log.info("Update card {} status to {} for user: {}", cardId, status, userId);

        return ResponseEntity.ok(cardService.updateCardStatus(userId, cardId, status));
    }

    /**
     * Set card as primary
     */
    @PutMapping("/{cardId}/set-primary")
    public ResponseEntity<ApiResponse<CardDTO>> setPrimaryCard(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long cardId) {

        Long userId = extractUserId(authHeader);
        log.info("Set card {} as primary for user: {}", cardId, userId);

        return ResponseEntity.ok(cardService.setPrimaryCard(userId, cardId));
    }

    /**
     * Update card limits
     */
    @PutMapping("/{cardId}/limits")
    public ResponseEntity<ApiResponse<CardDTO>> updateCardLimits(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long cardId,
            @RequestBody UpdateCardLimitsRequest request) {

        Long userId = extractUserId(authHeader);
        log.info("Update limits for card {} for user: {}", cardId, userId);

        return ResponseEntity.ok(cardService.updateCardLimits(userId, cardId, request));
    }

    /**
     * Update card settings (ATM, Online, etc.)
     */
    @PutMapping("/{cardId}/settings")
    public ResponseEntity<ApiResponse<CardDTO>> updateCardSettings(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long cardId,
            @RequestBody UpdateCardSettingsRequest request) {

        Long userId = extractUserId(authHeader);
        log.info("Update settings for card {} for user: {}", cardId, userId);

        return ResponseEntity.ok(cardService.updateCardSettings(userId, cardId, request));
    }

    /**
     * Get card transactions
     */
    @GetMapping("/{cardId}/transactions")
    public ResponseEntity<ApiResponse<List<CardTransactionDTO>>> getCardTransactions(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long cardId) {

        Long userId = extractUserId(authHeader);
        log.info("Get transactions for card {} for user: {}", cardId, userId);

        return ResponseEntity.ok(cardService.getCardTransactions(userId, cardId));
    }
}