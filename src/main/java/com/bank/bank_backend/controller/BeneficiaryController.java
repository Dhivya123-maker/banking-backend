package com.bank.bank_backend.controller;

import com.bank.bank_backend.exception.BusinessException;
import com.bank.bank_backend.model.entity.dto.*;
import com.bank.bank_backend.security.JwtTokenProvider;
import com.bank.bank_backend.service.BeneficiaryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/beneficiaries")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*", maxAge = 3600)
public class BeneficiaryController {

    private final BeneficiaryService beneficiaryService;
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
     * Get all beneficiaries
     */
    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<BeneficiaryDTO>>> getAllBeneficiaries(
            @RequestHeader("Authorization") String authHeader) {

        Long userId = extractUserId(authHeader);
        log.info("Get all beneficiaries for user: {}", userId);

        return ResponseEntity.ok(beneficiaryService.getAllBeneficiaries(userId));
    }

    /**
     * Get favorite beneficiaries
     */
    @GetMapping("/favorites")
    public ResponseEntity<ApiResponse<List<BeneficiaryDTO>>> getFavoriteBeneficiaries(
            @RequestHeader("Authorization") String authHeader) {

        Long userId = extractUserId(authHeader);
        log.info("Get favorite beneficiaries for user: {}", userId);

        return ResponseEntity.ok(beneficiaryService.getFavoriteBeneficiaries(userId));
    }

    /**
     * Get frequently used beneficiaries
     */
    @GetMapping("/frequently-used")
    public ResponseEntity<ApiResponse<List<BeneficiaryDTO>>> getFrequentlyUsed(
            @RequestHeader("Authorization") String authHeader) {

        Long userId = extractUserId(authHeader);
        log.info("Get frequently used beneficiaries for user: {}", userId);

        return ResponseEntity.ok(beneficiaryService.getFrequentlyUsed(userId));
    }

    /**
     * Search beneficiaries
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<BeneficiaryDTO>>> searchBeneficiaries(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam String q) {

        Long userId = extractUserId(authHeader);
        log.info("Search beneficiaries for user: {} with term: {}", userId, q);

        return ResponseEntity.ok(beneficiaryService.searchBeneficiaries(userId, q));
    }

    /**
     * Get beneficiary by ID
     */
    @GetMapping("/{beneficiaryId}")
    public ResponseEntity<ApiResponse<BeneficiaryDTO>> getBeneficiaryById(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long beneficiaryId) {

        Long userId = extractUserId(authHeader);
        log.info("Get beneficiary {} for user: {}", beneficiaryId, userId);

        return ResponseEntity.ok(beneficiaryService.getBeneficiaryById(userId, beneficiaryId));
    }

    /**
     * Add beneficiary
     */
    @PostMapping("/add")
    public ResponseEntity<ApiResponse<BeneficiaryDTO>> addBeneficiary(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody AddBeneficiaryRequest request) {

        Long userId = extractUserId(authHeader);
        log.info("Add beneficiary for user: {}", userId);

        return ResponseEntity.ok(beneficiaryService.addBeneficiary(userId, request));
    }

    /**
     * Update beneficiary
     */
    @PutMapping("/{beneficiaryId}")
    public ResponseEntity<ApiResponse<BeneficiaryDTO>> updateBeneficiary(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long beneficiaryId,
            @RequestBody UpdateBeneficiaryRequest request) {

        Long userId = extractUserId(authHeader);
        log.info("Update beneficiary {} for user: {}", beneficiaryId, userId);

        return ResponseEntity.ok(beneficiaryService.updateBeneficiary(userId, beneficiaryId, request));
    }

    /**
     * Delete beneficiary
     */
    @DeleteMapping("/{beneficiaryId}")
    public ResponseEntity<ApiResponse<String>> deleteBeneficiary(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long beneficiaryId) {

        Long userId = extractUserId(authHeader);
        log.info("Delete beneficiary {} for user: {}", beneficiaryId, userId);

        return ResponseEntity.ok(beneficiaryService.deleteBeneficiary(userId, beneficiaryId));
    }

    /**
     * Toggle favorite status
     */
    @PutMapping("/{beneficiaryId}/toggle-favorite")
    public ResponseEntity<ApiResponse<BeneficiaryDTO>> toggleFavorite(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long beneficiaryId) {

        Long userId = extractUserId(authHeader);
        log.info("Toggle favorite for beneficiary {} for user: {}", beneficiaryId, userId);

        return ResponseEntity.ok(beneficiaryService.toggleFavorite(userId, beneficiaryId));
    }
}