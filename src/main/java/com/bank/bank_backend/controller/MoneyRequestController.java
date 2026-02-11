package com.bank.bank_backend.controller;

import com.bank.bank_backend.model.entity.dto.*;
import com.bank.bank_backend.security.JwtTokenProvider;
import com.bank.bank_backend.service.MoneyRequestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/money-requests")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*", maxAge = 3600)
public class MoneyRequestController {

    private final MoneyRequestService moneyRequestService;
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * Create a new money request
     */
    @PostMapping("/create")
    public ResponseEntity<ApiResponse<MoneyRequestDTO>> createMoneyRequest(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody CreateMoneyRequestRequest request) {

        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtTokenProvider.getUserIdFromToken(token);

        log.info("Create money request from user: {}", userId);

        return ResponseEntity.ok(moneyRequestService.createMoneyRequest(userId, request));
    }

    /**
     * Get all money requests (sent and received)
     */
    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<MoneyRequestDTO>>> getAllMoneyRequests(
            @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtTokenProvider.getUserIdFromToken(token);

        log.info("Get all money requests for user: {}", userId);

        return ResponseEntity.ok(moneyRequestService.getAllMoneyRequests(userId));
    }

    /**
     * Get pending money requests (received)
     */
    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<List<MoneyRequestDTO>>> getPendingRequests(
            @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtTokenProvider.getUserIdFromToken(token);

        log.info("Get pending money requests for user: {}", userId);

        return ResponseEntity.ok(moneyRequestService.getPendingRequests(userId));
    }

    /**
     * Accept a money request
     */
    @PostMapping("/{requestId}/accept")
    public ResponseEntity<ApiResponse<MoneyRequestDTO>> acceptMoneyRequest(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long requestId,
            @RequestBody Map<String, String> body) {

        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtTokenProvider.getUserIdFromToken(token);

        String mpin = body.get("mpin");

        log.info("User {} accepting money request {}", userId, requestId);

        return ResponseEntity.ok(moneyRequestService.acceptMoneyRequest(userId, requestId, mpin));
    }

    /**
     * Reject a money request
     */
    @PostMapping("/{requestId}/reject")
    public ResponseEntity<ApiResponse<MoneyRequestDTO>> rejectMoneyRequest(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long requestId) {

        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtTokenProvider.getUserIdFromToken(token);

        log.info("User {} rejecting money request {}", userId, requestId);

        return ResponseEntity.ok(moneyRequestService.rejectMoneyRequest(userId, requestId));
    }

    /**
     * Cancel a money request
     */
    @PostMapping("/{requestId}/cancel")
    public ResponseEntity<ApiResponse<MoneyRequestDTO>> cancelMoneyRequest(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long requestId) {

        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtTokenProvider.getUserIdFromToken(token);

        log.info("User {} cancelling money request {}", userId, requestId);

        return ResponseEntity.ok(moneyRequestService.cancelMoneyRequest(userId, requestId));
    }
}