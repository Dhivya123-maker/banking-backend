package com.bank.bank_backend.controller;

import com.bank.bank_backend.exception.BusinessException;
import com.bank.bank_backend.model.entity.dto.*;
import com.bank.bank_backend.security.JwtTokenProvider;
import com.bank.bank_backend.service.QRPaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/qr-payments")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*", maxAge = 3600)
public class QRPaymentController {

    private final QRPaymentService qrPaymentService;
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
     * Generate QR Code
     */
    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<QRPaymentDTO>> generateQRCode(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody GenerateQRRequest request) {

        Long userId = extractUserId(authHeader);
        log.info("Generate QR code for user: {}", userId);

        return ResponseEntity.ok(qrPaymentService.generateQRCode(userId, request));
    }

    /**
     * Scan QR Code
     */
    @PostMapping("/scan")
    public ResponseEntity<ApiResponse<QRPaymentDTO>> scanQRCode(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody ScanQRRequest request) {

        Long userId = extractUserId(authHeader);
        log.info("Scan QR code for user: {}", userId);

        return ResponseEntity.ok(qrPaymentService.scanQRCode(userId, request));
    }

    /**
     * Pay via QR Code
     */
    @PostMapping("/pay")
    public ResponseEntity<ApiResponse<QRPaymentDTO>> payViaQRCode(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody PayQRRequest request) {

        Long userId = extractUserId(authHeader);
        log.info("Pay via QR code for user: {}", userId);

        return ResponseEntity.ok(qrPaymentService.payViaQRCode(userId, request));
    }

    /**
     * Get QR payment history
     */
    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<QRPaymentDTO>>> getQRPaymentHistory(
            @RequestHeader("Authorization") String authHeader) {

        Long userId = extractUserId(authHeader);
        log.info("Get QR payment history for user: {}", userId);

        return ResponseEntity.ok(qrPaymentService.getQRPaymentHistory(userId));
    }

    /**
     * Get active QR codes
     */
    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<QRPaymentDTO>>> getActiveQRCodes(
            @RequestHeader("Authorization") String authHeader) {

        Long userId = extractUserId(authHeader);
        log.info("Get active QR codes for user: {}", userId);

        return ResponseEntity.ok(qrPaymentService.getActiveQRCodes(userId));
    }

    /**
     * Get QR payment by ID
     */
    @GetMapping("/{qrPaymentId}")
    public ResponseEntity<ApiResponse<QRPaymentDTO>> getQRPaymentById(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long qrPaymentId) {

        Long userId = extractUserId(authHeader);
        log.info("Get QR payment {} for user: {}", qrPaymentId, userId);

        return ResponseEntity.ok(qrPaymentService.getQRPaymentById(userId, qrPaymentId));
    }
}