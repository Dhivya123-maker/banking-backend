package com.bank.bank_backend.controller;


import com.bank.bank_backend.model.entity.dto.*;
import com.bank.bank_backend.service.AuthService;
import com.bank.bank_backend.service.OTPService;
import com.bank.bank_backend.util.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {

    private final AuthService authService;
    private final OTPService otpService;

    /**
     * Register new user
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Map<String, Object>>> register(
            @Valid @RequestBody RegisterRequest request) {
        log.info("Registration request received for mobile: {}", request.getMobileNumber());
        ApiResponse<Map<String, Object>> response = authService.register(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Send OTP for registration
     */
    @PostMapping("/send-otp")
    public ResponseEntity<ApiResponse<Map<String, String>>> sendOTP(
            @Valid @RequestBody OTPRequest request,
            HttpServletRequest httpRequest) {
        log.info("OTP request received for mobile: {}", request.getMobileNumber());
        String ipAddress = SecurityUtils.getClientIP(httpRequest);
        Map<String, String> result = otpService.generateOTP(request, ipAddress);
        return ResponseEntity.ok(ApiResponse.success(result, "OTP sent successfully"));
    }

    /**
     * Verify OTP
     */
    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> verifyOTP(
            @Valid @RequestBody OTPVerifyRequest request) {
        log.info("OTP verification request for mobile: {}", request.getMobileNumber());
        boolean isValid = otpService.verifyOTP(request);
        Map<String, Boolean> result = Map.of("verified", isValid);

        if (isValid) {
            return ResponseEntity.ok(ApiResponse.success(result, "OTP verified successfully"));
        } else {
            return ResponseEntity.ok(ApiResponse.error("Invalid or expired OTP", "OTP_INVALID"));
        }
    }

    /**
     * Resend OTP
     */
    @PostMapping("/resend-otp")
    public ResponseEntity<ApiResponse<Map<String, String>>> resendOTP(
            @Valid @RequestBody OTPRequest request) {
        log.info("Resend OTP request for mobile: {}", request.getMobileNumber());
        Map<String, String> result = otpService.resendOTP(request);
        return ResponseEntity.ok(ApiResponse.success(result, "OTP resent successfully"));
    }

    /**
     * Login with MPIN
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {
        log.info("Login request received for mobile: {}", request.getMobileNumber());
        String ipAddress = SecurityUtils.getClientIP(httpRequest);
        ApiResponse<LoginResponse> response = authService.login(request, ipAddress);
        return ResponseEntity.ok(response);
    }

    /**
     * Login with Biometric
     */
    @PostMapping("/login/biometric")
    public ResponseEntity<ApiResponse<LoginResponse>> loginBiometric(
            @Valid @RequestBody BiometricLoginRequest request,
            HttpServletRequest httpRequest) {
        log.info("Biometric login request for user: {}", request.getUserId());
        String ipAddress = SecurityUtils.getClientIP(httpRequest);
        ApiResponse<LoginResponse> response = authService.loginBiometric(request, ipAddress);
        return ResponseEntity.ok(response);
    }

    /**
     * Initiate MPIN reset
     */
    @PostMapping("/forgot-mpin")
    public ResponseEntity<ApiResponse<Map<String, String>>> forgotMPIN(
            @Valid @RequestBody MPINResetRequest request) {
        log.info("Forgot MPIN request for mobile: {}", request.getMobileNumber());
        ApiResponse<Map<String, String>> response = authService.initiateMPINReset(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Complete MPIN reset
     */
    @PostMapping("/reset-mpin")
    public ResponseEntity<ApiResponse<String>> resetMPIN(
            @Valid @RequestBody MPINResetCompleteRequest request) {
        log.info("Reset MPIN request received");
        ApiResponse<String> response = authService.completeMPINReset(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Logout
     */



    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout(@RequestHeader("Authorization") String authHeader) {
        return ResponseEntity.ok(authService.logout(authHeader));
    }

}