package com.bank.bank_backend.service;

import com.bank.bank_backend.exception.BusinessException;
import com.bank.bank_backend.model.entity.Beneficiary;
import com.bank.bank_backend.model.entity.dto.*;
import com.bank.bank_backend.repository.BeneficiaryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BeneficiaryService {

    private final BeneficiaryRepository beneficiaryRepository;

    /**
     * Get all beneficiaries for user
     */
    public ApiResponse<List<BeneficiaryDTO>> getAllBeneficiaries(Long userId) {
        log.info("Getting all beneficiaries for user: {}", userId);

        List<Beneficiary> beneficiaries = beneficiaryRepository.findByUserIdOrderByCreatedAtDesc(userId);

        List<BeneficiaryDTO> beneficiaryDTOs = beneficiaries.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ApiResponse.success(beneficiaryDTOs, "Beneficiaries retrieved successfully");
    }

    /**
     * Get favorite beneficiaries
     */
    public ApiResponse<List<BeneficiaryDTO>> getFavoriteBeneficiaries(Long userId) {
        log.info("Getting favorite beneficiaries for user: {}", userId);

        List<Beneficiary> beneficiaries = beneficiaryRepository.findFavoritesByUserId(userId);

        List<BeneficiaryDTO> beneficiaryDTOs = beneficiaries.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ApiResponse.success(beneficiaryDTOs, "Favorite beneficiaries retrieved successfully");
    }

    /**
     * Get frequently used beneficiaries
     */
    public ApiResponse<List<BeneficiaryDTO>> getFrequentlyUsed(Long userId) {
        log.info("Getting frequently used beneficiaries for user: {}", userId);

        List<Beneficiary> beneficiaries = beneficiaryRepository.findFrequentlyUsed(userId);

        // Get top 5
        List<BeneficiaryDTO> beneficiaryDTOs = beneficiaries.stream()
                .limit(5)
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ApiResponse.success(beneficiaryDTOs, "Frequently used beneficiaries retrieved successfully");
    }

    /**
     * Search beneficiaries
     */
    public ApiResponse<List<BeneficiaryDTO>> searchBeneficiaries(Long userId, String searchTerm) {
        log.info("Searching beneficiaries for user: {} with term: {}", userId, searchTerm);

        List<Beneficiary> beneficiaries = beneficiaryRepository.searchByName(userId, searchTerm);

        List<BeneficiaryDTO> beneficiaryDTOs = beneficiaries.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ApiResponse.success(beneficiaryDTOs, "Search results retrieved successfully");
    }

    /**
     * Get beneficiary by ID
     */
    public ApiResponse<BeneficiaryDTO> getBeneficiaryById(Long userId, Long beneficiaryId) {
        log.info("Getting beneficiary {} for user: {}", beneficiaryId, userId);

        Beneficiary beneficiary = beneficiaryRepository.findById(beneficiaryId)
                .orElseThrow(() -> new BusinessException("Beneficiary not found"));

        // Verify ownership
        if (!beneficiary.getUserId().equals(userId)) {
            throw new BusinessException("Access denied");
        }

        BeneficiaryDTO dto = convertToDTO(beneficiary);

        return ApiResponse.success(dto, "Beneficiary retrieved successfully");
    }

    /**
     * Add beneficiary
     */
    @Transactional
    public ApiResponse<BeneficiaryDTO> addBeneficiary(Long userId, AddBeneficiaryRequest request) {
        log.info("Adding beneficiary for user: {}", userId);

        // Validate input
        validateBeneficiaryRequest(request);

        // Check if beneficiary already exists
        if (beneficiaryRepository.existsByUserIdAndAccountNumber(userId, request.getAccountNumber())) {
            throw new BusinessException("Beneficiary with this account number already exists");
        }

        // Create beneficiary
        Beneficiary beneficiary = new Beneficiary();
        beneficiary.setUserId(userId);
        beneficiary.setBeneficiaryName(request.getBeneficiaryName());
        beneficiary.setAccountNumber(request.getAccountNumber());
        beneficiary.setIfscCode(request.getIfscCode().toUpperCase());
        beneficiary.setBankName(request.getBankName());
        beneficiary.setBranchName(request.getBranchName());
        beneficiary.setMobileNumber(request.getMobileNumber());
        beneficiary.setEmail(request.getEmail());
        beneficiary.setNickname(request.getNickname());
        beneficiary.setBeneficiaryType(request.getBeneficiaryType() != null ? request.getBeneficiaryType() : "BANK");

        beneficiary = beneficiaryRepository.save(beneficiary);

        log.info("Beneficiary added successfully: {}", beneficiary.getBeneficiaryId());

        BeneficiaryDTO dto = convertToDTO(beneficiary);

        return ApiResponse.success(dto, "Beneficiary added successfully");
    }

    /**
     * Update beneficiary
     */
    @Transactional
    public ApiResponse<BeneficiaryDTO> updateBeneficiary(Long userId, Long beneficiaryId, UpdateBeneficiaryRequest request) {
        log.info("Updating beneficiary {} for user: {}", beneficiaryId, userId);

        Beneficiary beneficiary = beneficiaryRepository.findById(beneficiaryId)
                .orElseThrow(() -> new BusinessException("Beneficiary not found"));

        // Verify ownership
        if (!beneficiary.getUserId().equals(userId)) {
            throw new BusinessException("Access denied");
        }

        // Update fields
        if (request.getBeneficiaryName() != null) {
            beneficiary.setBeneficiaryName(request.getBeneficiaryName());
        }
        if (request.getMobileNumber() != null) {
            beneficiary.setMobileNumber(request.getMobileNumber());
        }
        if (request.getEmail() != null) {
            beneficiary.setEmail(request.getEmail());
        }
        if (request.getNickname() != null) {
            beneficiary.setNickname(request.getNickname());
        }

        beneficiary = beneficiaryRepository.save(beneficiary);

        log.info("Beneficiary updated successfully");

        BeneficiaryDTO dto = convertToDTO(beneficiary);

        return ApiResponse.success(dto, "Beneficiary updated successfully");
    }

    /**
     * Delete beneficiary
     */
    @Transactional
    public ApiResponse<String> deleteBeneficiary(Long userId, Long beneficiaryId) {
        log.info("Deleting beneficiary {} for user: {}", beneficiaryId, userId);

        Beneficiary beneficiary = beneficiaryRepository.findById(beneficiaryId)
                .orElseThrow(() -> new BusinessException("Beneficiary not found"));

        // Verify ownership
        if (!beneficiary.getUserId().equals(userId)) {
            throw new BusinessException("Access denied");
        }

        beneficiaryRepository.delete(beneficiary);

        log.info("Beneficiary deleted successfully");

        return ApiResponse.success(null, "Beneficiary deleted successfully");
    }

    /**
     * Toggle favorite status
     */
    @Transactional
    public ApiResponse<BeneficiaryDTO> toggleFavorite(Long userId, Long beneficiaryId) {
        log.info("Toggling favorite for beneficiary {} for user: {}", beneficiaryId, userId);

        Beneficiary beneficiary = beneficiaryRepository.findById(beneficiaryId)
                .orElseThrow(() -> new BusinessException("Beneficiary not found"));

        // Verify ownership
        if (!beneficiary.getUserId().equals(userId)) {
            throw new BusinessException("Access denied");
        }

        // Toggle favorite
        beneficiary.setIsFavorite(beneficiary.getIsFavorite() == 1 ? 0 : 1);
        beneficiary = beneficiaryRepository.save(beneficiary);

        log.info("Favorite status toggled successfully");

        BeneficiaryDTO dto = convertToDTO(beneficiary);

        return ApiResponse.success(dto, "Favorite status updated successfully");
    }

    /**
     * Update beneficiary transaction stats
     * Called internally after a successful transaction
     */
    @Transactional
    public void updateTransactionStats(Long beneficiaryId, BigDecimal amount) {
        log.info("Updating transaction stats for beneficiary: {}", beneficiaryId);

        beneficiaryRepository.findById(beneficiaryId).ifPresent(beneficiary -> {
            beneficiary.setLastTransactionDate(LocalDateTime.now());
            beneficiary.setTotalTransactions(beneficiary.getTotalTransactions() + 1);
            beneficiary.setTotalAmount(beneficiary.getTotalAmount().add(amount));
            beneficiaryRepository.save(beneficiary);
        });
    }

    /**
     * Validate beneficiary request
     */
    private void validateBeneficiaryRequest(AddBeneficiaryRequest request) {
        if (request.getBeneficiaryName() == null || request.getBeneficiaryName().trim().isEmpty()) {
            throw new BusinessException("Beneficiary name is required");
        }

        if (request.getAccountNumber() == null || request.getAccountNumber().trim().isEmpty()) {
            throw new BusinessException("Account number is required");
        }

        // Validate account number format (9-18 digits)
        if (!request.getAccountNumber().matches("^[0-9]{9,18}$")) {
            throw new BusinessException("Invalid account number format");
        }

        if (request.getIfscCode() == null || request.getIfscCode().trim().isEmpty()) {
            throw new BusinessException("IFSC code is required");
        }

        // Validate IFSC code format
        if (!request.getIfscCode().matches("^[A-Z]{4}0[A-Z0-9]{6}$")) {
            throw new BusinessException("Invalid IFSC code format");
        }

        // Validate mobile number if provided
        if (request.getMobileNumber() != null && !request.getMobileNumber().isEmpty()) {
            if (!request.getMobileNumber().matches("^[6-9][0-9]{9}$")) {
                throw new BusinessException("Invalid mobile number format");
            }
        }

        // Validate email if provided
        if (request.getEmail() != null && !request.getEmail().isEmpty()) {
            if (!request.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                throw new BusinessException("Invalid email format");
            }
        }
    }

    /**
     * Convert Beneficiary to DTO
     */
    private BeneficiaryDTO convertToDTO(Beneficiary beneficiary) {
        return BeneficiaryDTO.builder()
                .beneficiaryId(beneficiary.getBeneficiaryId())
                .beneficiaryName(beneficiary.getBeneficiaryName())
                .accountNumber(beneficiary.getAccountNumber())
                .ifscCode(beneficiary.getIfscCode())
                .bankName(beneficiary.getBankName())
                .branchName(beneficiary.getBranchName())
                .mobileNumber(beneficiary.getMobileNumber())
                .email(beneficiary.getEmail())
                .nickname(beneficiary.getNickname())
                .isVerified(beneficiary.getIsVerified() == 1)
                .isFavorite(beneficiary.getIsFavorite() == 1)
                .beneficiaryType(beneficiary.getBeneficiaryType())
                .lastTransactionDate(beneficiary.getLastTransactionDate())
                .totalTransactions(beneficiary.getTotalTransactions())
                .totalAmount(beneficiary.getTotalAmount())
                .createdAt(beneficiary.getCreatedAt())
                .build();
    }
}