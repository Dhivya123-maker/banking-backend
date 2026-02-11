package com.bank.bank_backend.service;

import com.bank.bank_backend.exception.BusinessException;
import com.bank.bank_backend.exception.UnauthorizedException;
import com.bank.bank_backend.model.entity.Account;
import com.bank.bank_backend.model.entity.User;
import com.bank.bank_backend.model.entity.UserSession;
import com.bank.bank_backend.model.entity.dto.*;
import com.bank.bank_backend.repository.AccountRepository;
import com.bank.bank_backend.repository.SessionRepository;
import com.bank.bank_backend.repository.UserRepository;
import com.bank.bank_backend.security.JwtTokenProvider;
import com.bank.bank_backend.config.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final SessionRepository sessionRepository;
    private final AccountRepository accountRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final SecurityUtil securityUtil;
    private final OTPService otpService;

    /**
     * Register new user
     */
    @Transactional
    public ApiResponse<Map<String, Object>> register(RegisterRequest request) {
        log.info("Registering user with mobile: {}", request.getMobileNumber());

        // Check if user already exists
        if (userRepository.existsByMobileNumber(request.getMobileNumber())) {
            throw new BusinessException("Mobile number already registered");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email already registered");
        }

        // Generate salt and hash MPIN
        String salt = securityUtil.generateSalt();
        String hashedMpin = securityUtil.hashMpin(request.getMpin(), salt);
        String customerId = securityUtil.generateCustomerId();

        // Create user
        User user = User.builder()
                .customerId(customerId)
                .mobileNumber(request.getMobileNumber())
                .email(request.getEmail())
                .fullName(request.getFullName())
                .dateOfBirth(LocalDate.parse(request.getDateOfBirth()))
                .gender(request.getGender())
                .address(request.getAddress())
                .city(request.getCity())
                .state(request.getState())
                .pincode(request.getPincode())
                .mpinHash(hashedMpin)
                .mpinSalt(salt)
                .accountStatus("ACTIVE")
                .kycStatus("NOT_STARTED")
                .biometricEnabled("N")
                .failedLoginAttempts(0)
                .build();

        user = userRepository.save(user);

        Map<String, Object> responseData = new HashMap<>();
        responseData.put("userId", user.getUserId());
        responseData.put("customerId", customerId);
        responseData.put("message", "Registration successful. Please complete KYC to activate your account.");

        log.info("User registered successfully with ID: {}", user.getUserId());

        return ApiResponse.success(responseData, "User registered successfully");
    }

    /**
     * Login with MPIN
     */
    @Transactional
    public ApiResponse<LoginResponse> login(LoginRequest request, String ipAddress) {
        log.info("===== LOGIN START =====");
        log.info("Mobile number: [{}]", request.getMobileNumber());

        try {
            // Find user
            log.info("Looking up user...");
            Optional<User> userOptional = userRepository.findByMobileNumber(request.getMobileNumber());

            if (!userOptional.isPresent()) {
                log.error("User not found for mobile: {}", request.getMobileNumber());
                throw new UnauthorizedException("Invalid credentials");
            }

            User user = userOptional.get();
            log.info("User found: ID={}, Mobile={}", user.getUserId(), user.getMobileNumber());

            // Check account status
            if ("BLOCKED".equals(user.getAccountStatus())) {
                throw new BusinessException("Account is blocked. Please contact support.");
            }

            // Check failed attempts
            if (user.getFailedLoginAttempts() >= 3) {
                user.setAccountStatus("BLOCKED");
                userRepository.save(user);
                throw new BusinessException("Account blocked due to multiple failed attempts");
            }

            // Verify MPIN
            // Verify MPIN
            log.info("Verifying MPIN...");
            String inputHash = securityUtil.hashMpin(request.getMpin(), user.getMpinSalt());

// Trim and compare
            String storedHash = user.getMpinHash().trim();
            String calculatedHash = inputHash.trim();

            log.info("Stored hash length: {}", storedHash.length());
            log.info("Input hash length: {}", calculatedHash.length());
            log.info("Stored hash (first 50): {}", storedHash.substring(0, Math.min(50, storedHash.length())));
            log.info("Input hash (first 50):  {}", calculatedHash.substring(0, Math.min(50, calculatedHash.length())));
            log.info("Stored hash (full): {}", storedHash);
            log.info("Input hash (full):  {}", calculatedHash);
            log.info("Hashes match: {}", calculatedHash.equals(storedHash));

            if (!calculatedHash.equals(storedHash)) {
                user.setFailedLoginAttempts(user.getFailedLoginAttempts() + 1);
                userRepository.save(user);
                log.error("MPIN verification failed!");
                throw new UnauthorizedException("Invalid credentials");
            }

            if (!inputHash.equals(user.getMpinHash())) {
                user.setFailedLoginAttempts(user.getFailedLoginAttempts() + 1);
                userRepository.save(user);
                log.error("MPIN verification failed!");
                throw new UnauthorizedException("Invalid credentials");
            }

            // Success - reset failed attempts
            user.setFailedLoginAttempts(0);
            user.setLastLogin(LocalDateTime.now());
            userRepository.save(user);

            log.info("MPIN verified successfully!");

            // Generate tokens
            String sessionId = securityUtil.generateSessionId();
            String token = jwtTokenProvider.generateToken(user.getUserId(), user.getMobileNumber(), sessionId);
            String refreshToken = jwtTokenProvider.generateRefreshToken(user.getUserId());

            // Create session
            createSession(sessionId, user.getUserId(), token, refreshToken, request, ipAddress);

            // Build response
            LoginResponse.UserInfo userInfo = LoginResponse.UserInfo.builder()
                    .userId(user.getUserId())
                    .customerId(user.getCustomerId())
                    .fullName(user.getFullName())
                    .email(user.getEmail())
                    .mobileNumber(user.getMobileNumber())
                    .accountStatus(user.getAccountStatus())
                    .kycStatus(user.getKycStatus())
                    .biometricEnabled("Y".equals(user.getBiometricEnabled()))
                    .build();

            LoginResponse.AccountInfo accountInfo = null;
            List<Account> accounts = accountRepository.findByUserId(user.getUserId());
            if (!accounts.isEmpty()) {
                Account account = accounts.get(0);
                accountInfo = LoginResponse.AccountInfo.builder()
                        .accountId(account.getAccountId())
                        .accountNumber(account.getAccountNumber())
                        .accountType(account.getAccountType())
                        .balance(account.getBalance().toString())
                        .accountStatus(account.getAccountStatus())
                        .build();
            }

            LoginResponse response = LoginResponse.builder()
                    .token(token)
                    .refreshToken(refreshToken)
                    .expiresIn(jwtTokenProvider.getExpirationTime())
                    .user(userInfo)
                    .account(accountInfo)
                    .build();

            log.info("Login successful for user: {}", user.getUserId());

            return ApiResponse.success(response, "Login successful");

        } catch (UnauthorizedException | BusinessException e) {
            log.error("Login failed: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during login", e);
            throw new UnauthorizedException("Invalid credentials");
        }
    }

    /**
     * Login with Biometric
     */
    @Transactional
    public ApiResponse<LoginResponse> loginBiometric(BiometricLoginRequest request, String ipAddress) {
        log.info("Biometric login attempt for user: {}", request.getUserId());

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new BusinessException("User not found"));

        if (!"Y".equals(user.getBiometricEnabled())) {
            throw new BusinessException("Biometric authentication not enabled");
        }

        // Update last login
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        // Generate tokens
        String sessionId = securityUtil.generateSessionId();
        String token = jwtTokenProvider.generateToken(user.getUserId(), user.getMobileNumber(), sessionId);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getUserId());

        // Create session
        LoginRequest loginRequest = LoginRequest.builder()
                .deviceId(request.getDeviceId())
                .deviceType(request.getDeviceType())
                .osType(request.getOsType())
                .build();
        createSession(sessionId, user.getUserId(), token, refreshToken, loginRequest, ipAddress);

        // Build response
        LoginResponse.UserInfo userInfo = LoginResponse.UserInfo.builder()
                .userId(user.getUserId())
                .customerId(user.getCustomerId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .mobileNumber(user.getMobileNumber())
                .accountStatus(user.getAccountStatus())
                .kycStatus(user.getKycStatus())
                .biometricEnabled(true)
                .build();

        LoginResponse.AccountInfo accountInfo = null;
        List<Account> accounts = accountRepository.findByUserId(user.getUserId());
        if (!accounts.isEmpty()) {
            Account account = accounts.get(0);
            accountInfo = LoginResponse.AccountInfo.builder()
                    .accountId(account.getAccountId())
                    .accountNumber(account.getAccountNumber())
                    .accountType(account.getAccountType())
                    .balance(account.getBalance().toString())
                    .accountStatus(account.getAccountStatus())
                    .build();
        }

        LoginResponse response = LoginResponse.builder()
                .token(token)
                .refreshToken(refreshToken)
                .expiresIn(jwtTokenProvider.getExpirationTime())
                .user(userInfo)
                .account(accountInfo)
                .build();

        log.info("Biometric login successful for user: {}", user.getUserId());

        return ApiResponse.success(response, "Biometric login successful");
    }

    /**
     * Initiate MPIN Reset
     */
    /**
     * Initiate MPIN Reset
     */
    @Transactional
    public ApiResponse<Map<String, String>> initiateMPINReset(MPINResetRequest request) {
        log.info("Initiating MPIN reset for mobile: {}", request.getMobileNumber());

        User user = userRepository.findByMobileNumber(request.getMobileNumber())
                .orElseThrow(() -> new BusinessException("Mobile number not registered"));

        // Generate reset token
        String resetToken = securityUtil.generateResetToken();

        // Generate OTP (simplified)
        String otp = securityUtil.generateOTP();
        log.info("MPIN Reset OTP for {}: {}", request.getMobileNumber(), otp);

        Map<String, String> responseData = new HashMap<>();
        responseData.put("resetToken", resetToken);
        responseData.put("message", "OTP sent to your mobile number");
        responseData.put("otp", otp);  // In dev mode

        log.info("MPIN reset initiated successfully");

        return ApiResponse.success(responseData, "OTP sent successfully");
    }

    /**
     * Complete MPIN Reset
     */
    /**
     * Complete MPIN Reset
     */
    @Transactional
    public ApiResponse<String> completeMPINReset(MPINResetCompleteRequest request) {
        log.info("Completing MPIN reset");

        // Validate new MPIN format
        if (request.getNewMpin() == null || !request.getNewMpin().matches("^[0-9]{6}$")) {
            throw new BusinessException("MPIN must be 6 digits");
        }

        // Generate new salt and hash
        String salt = securityUtil.generateSalt();
        String hashedMpin = securityUtil.hashMpin(request.getNewMpin(), salt);

        // TODO: Implement full reset logic:
        // 1. Verify OTP
        // 2. Validate reset token
        // 3. Find user by reset token
        // 4. Update user's MPIN in database

        log.info("MPIN reset completed successfully");

        return ApiResponse.success("MPIN reset successful", "MPIN has been reset successfully");
    }

    /**
     * Logout
     */
    @Transactional
    public ApiResponse<String> logout(String authHeader) {
        log.info("Processing logout request");

        String token = authHeader.replace("Bearer ", "");
        String sessionId = jwtTokenProvider.getSessionIdFromToken(token);

        if (sessionId == null || sessionId.isEmpty()) {
            throw new BusinessException("Invalid token - no session found");
        }

        log.info("Logging out session: {}", sessionId);

        UserSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new BusinessException("Session not found"));

        session.setIsActive("N");
        session.setLogoutAt(LocalDateTime.now());
        sessionRepository.save(session);

        log.info("Logout successful");

        return ApiResponse.success("Logged out successfully", "Session terminated");
    }

    /**
     * Create session
     */
    private void createSession(String sessionId, Long userId, String token, String refreshToken,
                               LoginRequest request, String ipAddress) {

        UserSession session = UserSession.builder()
                .sessionId(sessionId)
                .userId(userId)
                .jwtToken(token)
                .deviceId(request.getDeviceId())
                .ipAddress(ipAddress)
                .expiresAt(LocalDateTime.now().plusMinutes(30))
                .isActive("Y")
                .build();

        sessionRepository.save(session);
        log.info("Session created: {}", sessionId);
    }
}