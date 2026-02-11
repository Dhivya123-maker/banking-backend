package com.bank.bank_backend.service;

import com.bank.bank_backend.config.SecurityUtil;
import com.bank.bank_backend.exception.BusinessException;
import com.bank.bank_backend.model.entity.User;
import com.bank.bank_backend.model.entity.dto.*;
import com.bank.bank_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.CallableStatement;
import java.sql.Types;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final JdbcTemplate jdbcTemplate;
    private final SecurityUtil securityUtil;

    /**
     * Get user by ID
     */
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("User not found"));
    }

    /**
     * Get user by mobile number
     */
    public User getUserByMobile(String mobileNumber) {
        return userRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> new BusinessException("User not found"));
    }

    /**
     * Get user profile (returns DTO)
     */

    public ApiResponse<UserProfileDTO> getUserProfile(Long userId) {
        log.info("Getting profile for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("User not found"));

        UserProfileDTO profile = UserProfileDTO.builder()
                .userId(user.getUserId())
                .customerId(user.getCustomerId())
                .fullName(user.getFullName())
                .mobileNumber(user.getMobileNumber())
                .email(user.getEmail())
                .dateOfBirth(user.getDateOfBirth() != null ? user.getDateOfBirth().toString() : null)  // ← Fix here
                .gender(user.getGender())
                .address(user.getAddress())
                .city(user.getCity())
                .state(user.getState())
                .pincode(user.getPincode())
                .kycStatus(user.getKycStatus())
                .accountStatus(user.getAccountStatus())
                .profileImagePath(user.getProfileImagePath())
                .build();

        return ApiResponse.success(profile, "Profile retrieved successfully");
    }

    /**
     * Update user profile (using DTO)
     */
    @Transactional
    public ApiResponse<UserProfileDTO> updateProfileWithDTO(Long userId, UpdateProfileRequest request) {
        log.info("Updating profile for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("User not found"));

        // Update fields
        if (request.getFullName() != null && !request.getFullName().isEmpty()) {
            user.setFullName(request.getFullName());
        }
        if (request.getEmail() != null && !request.getEmail().isEmpty()) {
            user.setEmail(request.getEmail());
        }
        if (request.getAddress() != null && !request.getAddress().isEmpty()) {
            user.setAddress(request.getAddress());
        }
        if (request.getCity() != null && !request.getCity().isEmpty()) {
            user.setCity(request.getCity());
        }
        if (request.getState() != null && !request.getState().isEmpty()) {
            user.setState(request.getState());
        }
        if (request.getPincode() != null && !request.getPincode().isEmpty()) {
            user.setPincode(request.getPincode());
        }

        userRepository.save(user);

        log.info("Profile updated successfully for user: {}", userId);

        return getUserProfile(userId);
    }

    /**
     * Update user profile (legacy method - kept for backward compatibility)
     */
    @Transactional
    public User updateProfile(Long userId, User updatedUser) {
        User user = getUserById(userId);

        if (updatedUser.getFullName() != null) {
            user.setFullName(updatedUser.getFullName());
        }
        if (updatedUser.getAddress() != null) {
            user.setAddress(updatedUser.getAddress());
        }
        if (updatedUser.getCity() != null) {
            user.setCity(updatedUser.getCity());
        }
        if (updatedUser.getState() != null) {
            user.setState(updatedUser.getState());
        }
        if (updatedUser.getPincode() != null) {
            user.setPincode(updatedUser.getPincode());
        }

        return userRepository.save(user);
    }

    /**
     * Change MPIN
     */
    @Transactional
    public ApiResponse<String> changeMpin(Long userId, ChangeMpinRequest request) {
        log.info("Changing MPIN for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("User not found"));

        // Verify current MPIN
        String currentHash = securityUtil.hashMpin(request.getCurrentMpin(), user.getMpinSalt());
        if (!currentHash.equals(user.getMpinHash())) {
            throw new BusinessException("Current MPIN is incorrect");
        }

        // Check if new MPIN is same as current MPIN
        if (request.getCurrentMpin().equals(request.getNewMpin())) {
            throw new BusinessException("New MPIN cannot be the same as current MPIN. Please choose a different MPIN.");
        }

        // Validate new MPIN
        if (request.getNewMpin() == null || request.getNewMpin().length() != 6) {
            throw new BusinessException("New MPIN must be 6 digits");
        }

        if (!request.getNewMpin().matches("\\d{6}")) {
            throw new BusinessException("MPIN must contain only digits");
        }

        // Hash new MPIN
        String newHash = securityUtil.hashMpin(request.getNewMpin(), user.getMpinSalt());
        user.setMpinHash(newHash);

        userRepository.save(user);

        log.info("MPIN changed successfully for user: {}", userId);

        return ApiResponse.success(null, "MPIN changed successfully");
    }

    /**
     * Enable biometric authentication
     */
    @Transactional
    public Map<String, String> enableBiometric(Long userId, String publicKey) {
        log.info("Enabling biometric for user: {}", userId);

        String result = jdbcTemplate.execute(
                con -> {
                    CallableStatement cs = con.prepareCall(
                            "{CALL PKG_USER.ENABLE_BIOMETRIC(?, ?, ?)}"
                    );
                    cs.setLong(1, userId);
                    cs.setString(2, publicKey);
                    cs.registerOutParameter(3, Types.VARCHAR);
                    return cs;
                },
                (CallableStatement cs) -> {
                    cs.execute();
                    return cs.getString(3);
                }
        );

        if (!result.equals("SUCCESS")) {
            throw new BusinessException(result);
        }

        Map<String, String> response = new HashMap<>();
        response.put("message", "Biometric authentication enabled successfully");

        log.info("Biometric enabled successfully for user: {}", userId);
        return response;
    }

    /**
     * Disable biometric authentication
     */
    @Transactional
    public Map<String, String> disableBiometric(Long userId) {
        log.info("Disabling biometric for user: {}", userId);

        String result = jdbcTemplate.execute(
                con -> {
                    CallableStatement cs = con.prepareCall(
                            "{CALL PKG_USER.DISABLE_BIOMETRIC(?, ?)}"
                    );
                    cs.setLong(1, userId);
                    cs.registerOutParameter(2, Types.VARCHAR);
                    return cs;
                },
                (CallableStatement cs) -> {
                    cs.execute();
                    return cs.getString(2);
                }
        );

        if (!result.equals("SUCCESS")) {
            throw new BusinessException(result);
        }

        Map<String, String> response = new HashMap<>();
        response.put("message", "Biometric authentication disabled successfully");

        log.info("Biometric disabled successfully for user: {}", userId);
        return response;
    }
}