package com.bank.bank_backend.controller;

import com.bank.bank_backend.model.entity.dto.*;
import com.bank.bank_backend.security.JwtTokenProvider;
import com.bank.bank_backend.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
@Slf4j
public class AccountController {

    private final AccountService accountService;
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * Get logged-in user's account details
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<AccountDTO>> getMyAccount(
            @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.replace("Bearer ", "");
        log.info("Token received: {}", token.substring(0, 20) + "...");

        Long userId = jwtTokenProvider.getUserIdFromToken(token);
        log.info("Extracted userId: {}", userId);

        return ResponseEntity.ok(accountService.getMyAccount(userId));
    }

    /**
     * Get recent transactions
     */
    @GetMapping("/transactions/recent")
    public ResponseEntity<ApiResponse<List<TransactionDTO>>> getRecentTransactions(
            @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtTokenProvider.getUserIdFromToken(token);

        log.info("Get recent transactions request from user: {}", userId);

        return ResponseEntity.ok(accountService.getRecentTransactions(userId));
    }

    /**
     * Send money to another account
     */
    @PostMapping("/transactions/send-money")
    public ResponseEntity<ApiResponse<TransactionDTO>> sendMoney(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody SendMoneyRequest request) {

        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtTokenProvider.getUserIdFromToken(token);

        log.info("Send money request from user: {} to account: {}", userId, request.getToAccountNumber());

        return ResponseEntity.ok(accountService.sendMoney(userId, request));
    }

    /**
     * Get all transactions with filters
     */
    @GetMapping("/transactions/all")
    public ResponseEntity<ApiResponse<List<TransactionDTO>>> getAllTransactions(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtTokenProvider.getUserIdFromToken(token);

        log.info("Get all transactions request from user: {} with filters - type: {}, status: {}, startDate: {}, endDate: {}",
                userId, type, status, startDate, endDate);

        return ResponseEntity.ok(accountService.getAllTransactions(userId, type, status, startDate, endDate));
    }


    /**
     * Download account statement as PDF
     */
    @GetMapping("/statement/download")
    public ResponseEntity<byte[]> downloadStatement(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtTokenProvider.getUserIdFromToken(token);

        log.info("Download statement request from user: {} for period {} to {}", userId, startDate, endDate);

        byte[] pdfBytes = accountService.generateStatement(userId, startDate, endDate);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "statement_" + startDate + "_to_" + endDate + ".pdf");
        headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }
}