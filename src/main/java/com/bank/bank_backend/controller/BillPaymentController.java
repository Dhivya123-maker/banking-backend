package com.bank.bank_backend.controller;

import com.bank.bank_backend.exception.BusinessException;
import com.bank.bank_backend.model.entity.dto.*;
import com.bank.bank_backend.security.JwtTokenProvider;
import com.bank.bank_backend.service.BillPaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bills")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*", maxAge = 3600)
public class BillPaymentController {

    private final BillPaymentService billPaymentService;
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
     * Get all active billers
     */
    @GetMapping("/billers")
    public ResponseEntity<ApiResponse<List<BillerDTO>>> getAllBillers() {
        log.info("Get all billers");
        return ResponseEntity.ok(billPaymentService.getAllBillers());
    }

    /**
     * Get billers by category
     */
    @GetMapping("/billers/category/{category}")
    public ResponseEntity<ApiResponse<List<BillerDTO>>> getBillersByCategory(
            @PathVariable String category) {
        log.info("Get billers by category: {}", category);
        return ResponseEntity.ok(billPaymentService.getBillersByCategory(category));
    }

    /**
     * Search billers
     */
    @GetMapping("/billers/search")
    public ResponseEntity<ApiResponse<List<BillerDTO>>> searchBillers(
            @RequestParam String q) {
        log.info("Search billers with term: {}", q);
        return ResponseEntity.ok(billPaymentService.searchBillers(q));
    }

    /**
     * Get saved billers for user
     */
    @GetMapping("/saved")
    public ResponseEntity<ApiResponse<List<SavedBillerDTO>>> getSavedBillers(
            @RequestHeader("Authorization") String authHeader) {
        Long userId = extractUserId(authHeader);
        log.info("Get saved billers for user: {}", userId);
        return ResponseEntity.ok(billPaymentService.getSavedBillers(userId));
    }

    /**
     * Save a biller
     */
    @PostMapping("/saved")
    public ResponseEntity<ApiResponse<SavedBillerDTO>> saveBiller(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody SaveBillerRequest request) {
        Long userId = extractUserId(authHeader);
        log.info("Save biller for user: {}", userId);
        return ResponseEntity.ok(billPaymentService.saveBiller(userId, request));
    }

    /**
     * Remove saved biller
     */
    @DeleteMapping("/saved/{savedBillerId}")
    public ResponseEntity<ApiResponse<String>> removeSavedBiller(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long savedBillerId) {
        Long userId = extractUserId(authHeader);
        log.info("Remove saved biller {} for user: {}", savedBillerId, userId);
        return ResponseEntity.ok(billPaymentService.removeSavedBiller(userId, savedBillerId));
    }

    /**
     * Pay bill
     */
    @PostMapping("/pay")
    public ResponseEntity<ApiResponse<BillPaymentDTO>> payBill(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody PayBillRequest request) {
        Long userId = extractUserId(authHeader);
        log.info("Pay bill for user: {}", userId);
        return ResponseEntity.ok(billPaymentService.payBill(userId, request));
    }

    /**
     * Get payment history
     */
    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<BillPaymentDTO>>> getPaymentHistory(
            @RequestHeader("Authorization") String authHeader) {
        Long userId = extractUserId(authHeader);
        log.info("Get payment history for user: {}", userId);
        return ResponseEntity.ok(billPaymentService.getPaymentHistory(userId));
    }

    /**
     * Get payment by ID
     */
    @GetMapping("/history/{paymentId}")
    public ResponseEntity<ApiResponse<BillPaymentDTO>> getPaymentById(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long paymentId) {
        Long userId = extractUserId(authHeader);
        log.info("Get payment {} for user: {}", paymentId, userId);
        return ResponseEntity.ok(billPaymentService.getPaymentById(userId, paymentId));
    }
}