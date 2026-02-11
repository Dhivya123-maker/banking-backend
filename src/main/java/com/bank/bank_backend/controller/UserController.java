package com.bank.bank_backend.controller;

import com.bank.bank_backend.model.entity.dto.*;
import com.bank.bank_backend.model.entity.User;
import com.bank.bank_backend.security.CurrentUser;
import com.bank.bank_backend.security.JwtTokenProvider;
import com.bank.bank_backend.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*", maxAge = 3600)
public class UserController {

    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;

    // ========================================
    // SPECIFIC ROUTES FIRST (before /{userId})
    // ========================================

    /**
     * Get current user profile - NEW METHOD
     */
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<User>> getCurrentUser(@CurrentUser Long userId) {
        log.info("Get current user profile: {}", userId);
        User user = userService.getUserById(userId);
        return ResponseEntity.ok(ApiResponse.success(user, "User profile retrieved"));
    }

    /**
     * Get user profile DTO - NEW METHOD (for profile page)
     */
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<UserProfileDTO>> getUserProfile(
            @RequestHeader("Authorization") String authHeader) {

        log.info("=== GET /api/users/profile called ===");

        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtTokenProvider.getUserIdFromToken(token);

        log.info("Get profile request from user: {}", userId);

        return ResponseEntity.ok(userService.getUserProfile(userId));
    }

    /**
     * Update user profile DTO - NEW METHOD (for profile page)
     */
    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<UserProfileDTO>> updateProfileDTO(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody UpdateProfileRequest request) {

        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtTokenProvider.getUserIdFromToken(token);

        log.info("Update profile request from user: {}", userId);

        return ResponseEntity.ok(userService.updateProfileWithDTO(userId, request));
    }

    /**
     * Change MPIN - NEW METHOD
     */
    @PostMapping("/change-mpin")
    public ResponseEntity<ApiResponse<String>> changeMpin(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody ChangeMpinRequest request) {

        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtTokenProvider.getUserIdFromToken(token);

        log.info("Change MPIN request from user: {}", userId);

        return ResponseEntity.ok(userService.changeMpin(userId, request));
    }

    // ========================================
    // GENERIC ROUTES LAST (after specific ones)
    // ========================================

    /**
     * Get user by ID - EXISTING METHOD
     */
    @GetMapping("/{userId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<User>> getUserById(
            @PathVariable Long userId,
            @CurrentUser Long currentUserId) {
        log.info("Get user by ID: {}", userId);

        // Users can only access their own profile
        if (!userId.equals(currentUserId)) {
            return ResponseEntity.status(403)
                    .body(ApiResponse.error("Access denied", "FORBIDDEN"));
        }

        User user = userService.getUserById(userId);
        return ResponseEntity.ok(ApiResponse.success(user, "User retrieved"));
    }

    /**
     * Update user profile - EXISTING METHOD
     */
    @PutMapping("/{userId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<User>> updateProfile(
            @PathVariable Long userId,
            @RequestBody User updatedUser,
            @CurrentUser Long currentUserId) {
        log.info("Update user profile: {}", userId);

        if (!userId.equals(currentUserId)) {
            return ResponseEntity.status(403)
                    .body(ApiResponse.error("Access denied", "FORBIDDEN"));
        }

        User user = userService.updateProfile(userId, updatedUser);
        return ResponseEntity.ok(ApiResponse.success(user, "Profile updated successfully"));
    }

    /**
     * Enable biometric authentication - EXISTING METHOD
     */
    @PostMapping("/{userId}/biometric/enable")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, String>>> enableBiometric(
            @PathVariable Long userId,
            @RequestBody Map<String, String> request,
            @CurrentUser Long currentUserId) {
        log.info("Enable biometric for user: {}", userId);

        if (!userId.equals(currentUserId)) {
            return ResponseEntity.status(403)
                    .body(ApiResponse.error("Access denied", "FORBIDDEN"));
        }

        String publicKey = request.get("publicKey");
        Map<String, String> result = userService.enableBiometric(userId, publicKey);
        return ResponseEntity.ok(ApiResponse.success(result, "Biometric enabled"));
    }

    /**
     * Disable biometric authentication - EXISTING METHOD
     */
    @PostMapping("/{userId}/biometric/disable")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, String>>> disableBiometric(
            @PathVariable Long userId,
            @CurrentUser Long currentUserId) {
        log.info("Disable biometric for user: {}", userId);

        if (!userId.equals(currentUserId)) {
            return ResponseEntity.status(403)
                    .body(ApiResponse.error("Access denied", "FORBIDDEN"));
        }

        Map<String, String> result = userService.disableBiometric(userId);
        return ResponseEntity.ok(ApiResponse.success(result, "Biometric disabled"));
    }
}