package com.bank.bank_backend.service;

import com.bank.bank_backend.exception.BusinessException;
import com.bank.bank_backend.model.entity.*;
import com.bank.bank_backend.model.entity.dto.*;
import com.bank.bank_backend.repository.*;
import com.bank.bank_backend.config.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class QRPaymentService {

    private final QRPaymentRepository qrPaymentRepository;
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final SecurityUtil securityUtil;

    /**
     * Generate QR Code
     */
    @Transactional
    public ApiResponse<QRPaymentDTO> generateQRCode(Long userId, GenerateQRRequest request) {
        log.info("Generating QR code for user: {}", userId);

        // Validate request
        validateGenerateQRRequest(request);

        // Get user details
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("User not found"));

        // Get user's account
        Account account = accountRepository.findByUserId(userId).stream()
                .filter(acc -> "ACTIVE".equals(acc.getAccountStatus()))
                .findFirst()
                .orElseThrow(() -> new BusinessException("No active account found"));

        // Generate unique QR code
        String qrCode = generateUniqueQRCode();

        // Build QR data
        String qrData = buildQRData(request, account, user);

        // Create QR payment record
        QRPayment qrPayment = new QRPayment();
        qrPayment.setUserId(userId);
        qrPayment.setQrCode(qrCode);
        qrPayment.setQrType(request.getQrType() != null ? request.getQrType() : "RECEIVE");
        qrPayment.setAmount(request.getAmount());
        qrPayment.setMerchantName(request.getMerchantName() != null ? request.getMerchantName() : user.getFullName());
        qrPayment.setMerchantUpi(request.getMerchantUpi());
        qrPayment.setAccountNumber(account.getAccountNumber());
        qrPayment.setIfscCode(account.getIfscCode());
        qrPayment.setQrData(qrData);
        qrPayment.setPaymentStatus("PENDING");

        // Set expiry time (default 30 minutes)
        int expiryMinutes = request.getExpiryMinutes() != null ? request.getExpiryMinutes() : 30;
        qrPayment.setExpiresAt(LocalDateTime.now().plusMinutes(expiryMinutes));

        qrPayment = qrPaymentRepository.save(qrPayment);

        log.info("QR code generated successfully: {}", qrCode);

        QRPaymentDTO dto = convertToDTO(qrPayment);

        return ApiResponse.success(dto, "QR code generated successfully");
    }

    /**
     * Scan QR Code
     */
    public ApiResponse<QRPaymentDTO> scanQRCode(Long userId, ScanQRRequest request) {
        log.info("Scanning QR code for user: {}", userId);

        if (request.getQrCode() == null || request.getQrCode().trim().isEmpty()) {
            throw new BusinessException("QR code is required");
        }

        // Find QR payment
        QRPayment qrPayment = qrPaymentRepository.findByQrCode(request.getQrCode())
                .orElseThrow(() -> new BusinessException("Invalid QR code"));

        // Check if expired
        if (qrPayment.getExpiresAt() != null && LocalDateTime.now().isAfter(qrPayment.getExpiresAt())) {
            qrPayment.setIsExpired(1);
            qrPayment.setPaymentStatus("EXPIRED");
            qrPaymentRepository.save(qrPayment);
            throw new BusinessException("QR code has expired");
        }

        // Check if already used
        if (!"PENDING".equals(qrPayment.getPaymentStatus())) {
            throw new BusinessException("QR code has already been used or is no longer valid");
        }

        // Don't allow self-payment
        if (qrPayment.getUserId().equals(userId)) {
            throw new BusinessException("You cannot pay to your own QR code");
        }

        log.info("QR code scanned successfully");

        QRPaymentDTO dto = convertToDTO(qrPayment);

        return ApiResponse.success(dto, "QR code scanned successfully");
    }

    /**
     * Pay via QR Code
     */
    @Transactional
    public ApiResponse<QRPaymentDTO> payViaQRCode(Long userId, PayQRRequest request) {
        log.info("Processing QR payment for user: {}", userId);

        // Get user and verify MPIN
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("User not found"));

        if (!securityUtil.verifyMPIN(request.getMpin(), user.getMpinHash(), user.getMpinSalt())) {
            throw new BusinessException("Invalid MPIN");
        }

        // Find QR payment
        QRPayment qrPayment = qrPaymentRepository.findByQrCode(request.getQrCode())
                .orElseThrow(() -> new BusinessException("Invalid QR code"));

        // Check if expired
        if (qrPayment.getExpiresAt() != null && LocalDateTime.now().isAfter(qrPayment.getExpiresAt())) {
            qrPayment.setIsExpired(1);
            qrPayment.setPaymentStatus("EXPIRED");
            qrPaymentRepository.save(qrPayment);
            throw new BusinessException("QR code has expired");
        }

        // Check if already used
        if (!"PENDING".equals(qrPayment.getPaymentStatus())) {
            throw new BusinessException("QR code has already been used");
        }

        // Don't allow self-payment
        if (qrPayment.getUserId().equals(userId)) {
            throw new BusinessException("You cannot pay to your own QR code");
        }

        // Get payer's account
        Account payerAccount = accountRepository.findByUserId(userId).stream()
                .filter(acc -> "ACTIVE".equals(acc.getAccountStatus()))
                .findFirst()
                .orElseThrow(() -> new BusinessException("No active account found"));

        // Determine payment amount
        BigDecimal paymentAmount = request.getAmount() != null ? request.getAmount() : qrPayment.getAmount();

        if (paymentAmount == null || paymentAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Invalid payment amount");
        }

        // Check balance
        if (payerAccount.getBalance().compareTo(paymentAmount) < 0) {
            throw new BusinessException("Insufficient balance");
        }

        // Get receiver's account
        Account receiverAccount = accountRepository.findByAccountNumber(qrPayment.getAccountNumber())
                .orElseThrow(() -> new BusinessException("Receiver account not found"));

        // Deduct from payer
        payerAccount.setBalance(payerAccount.getBalance().subtract(paymentAmount));
        accountRepository.save(payerAccount);

        // Add to receiver
        receiverAccount.setBalance(receiverAccount.getBalance().add(paymentAmount));
        accountRepository.save(receiverAccount);

        // Create transaction for payer (debit)
        Transaction payerTransaction = Transaction.builder()
                .accountId(payerAccount.getAccountId())
                .transactionType("WITHDRAWAL")
                .amount(paymentAmount)
                .balanceBefore(payerAccount.getBalance().add(paymentAmount))
                .balanceAfter(payerAccount.getBalance())
                .beneficiaryAccount(receiverAccount.getAccountNumber())
                .beneficiaryName(qrPayment.getMerchantName())
                .status("SUCCESS")
                .description("QR Payment to " + qrPayment.getMerchantName())
                .referenceNumber("QR" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .channel("MOBILE_APP")
                .build();

        payerTransaction = transactionRepository.save(payerTransaction);

        // Create transaction for receiver (credit)
        Transaction receiverTransaction = Transaction.builder()
                .accountId(receiverAccount.getAccountId())
                .transactionType("DEPOSIT")
                .amount(paymentAmount)
                .balanceBefore(receiverAccount.getBalance().subtract(paymentAmount))
                .balanceAfter(receiverAccount.getBalance())
                .beneficiaryAccount(payerAccount.getAccountNumber())
                .beneficiaryName(user.getFullName())
                .status("SUCCESS")
                .description("QR Payment from " + user.getFullName())
                .referenceNumber(payerTransaction.getReferenceNumber())
                .channel("MOBILE_APP")
                .build();

        transactionRepository.save(receiverTransaction);

        // Update QR payment
        qrPayment.setTransactionId(payerTransaction.getTransactionId());
        qrPayment.setPaymentStatus("SUCCESS");
        qrPayment.setCompletedAt(LocalDateTime.now());
        qrPayment = qrPaymentRepository.save(qrPayment);

        log.info("QR payment completed successfully");

        QRPaymentDTO dto = convertToDTO(qrPayment);

        return ApiResponse.success(dto, "Payment successful");
    }

    /**
     * Get QR payment history
     */
    public ApiResponse<List<QRPaymentDTO>> getQRPaymentHistory(Long userId) {
        log.info("Getting QR payment history for user: {}", userId);

        List<QRPayment> qrPayments = qrPaymentRepository.findByUserIdOrderByCreatedAtDesc(userId);

        List<QRPaymentDTO> qrPaymentDTOs = qrPayments.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ApiResponse.success(qrPaymentDTOs, "QR payment history retrieved successfully");
    }

    /**
     * Get active QR codes
     */
    public ApiResponse<List<QRPaymentDTO>> getActiveQRCodes(Long userId) {
        log.info("Getting active QR codes for user: {}", userId);

        List<QRPayment> qrPayments = qrPaymentRepository.findActiveQRCodes(userId);

        List<QRPaymentDTO> qrPaymentDTOs = qrPayments.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ApiResponse.success(qrPaymentDTOs, "Active QR codes retrieved successfully");
    }

    /**
     * Get QR payment by ID
     */
    public ApiResponse<QRPaymentDTO> getQRPaymentById(Long userId, Long qrPaymentId) {
        log.info("Getting QR payment {} for user: {}", qrPaymentId, userId);

        QRPayment qrPayment = qrPaymentRepository.findById(qrPaymentId)
                .orElseThrow(() -> new BusinessException("QR payment not found"));

        QRPaymentDTO dto = convertToDTO(qrPayment);

        return ApiResponse.success(dto, "QR payment retrieved successfully");
    }
    /**
     * Validate generate QR request
     */
    private void validateGenerateQRRequest(GenerateQRRequest request) {
        if (request.getQrType() == null) {
            request.setQrType("RECEIVE");
        }

        if (!"PAYMENT".equals(request.getQrType()) &&
                !"RECEIVE".equals(request.getQrType()) &&
                !"MERCHANT".equals(request.getQrType())) {
            throw new BusinessException("Invalid QR type");
        }

        if ("PAYMENT".equals(request.getQrType()) && request.getAmount() != null) {
            throw new BusinessException("Amount should not be specified for payment QR type");
        }

        if (request.getAmount() != null && request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Amount must be greater than 0");
        }
    }

    /**
     * Generate unique QR code
     */
    private String generateUniqueQRCode() {
        String qrCode;
        do {
            qrCode = "QR" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (qrPaymentRepository.existsByQrCode(qrCode));
        return qrCode;
    }

    /**
     * Build QR data (simplified version)
     */
    private String buildQRData(GenerateQRRequest request, Account account, User user) {
        StringBuilder qrData = new StringBuilder();
        qrData.append("upi://pay?");
        qrData.append("pa=").append(account.getAccountNumber()).append("@bank");
        qrData.append("&pn=").append(user.getFullName());
        if (request.getAmount() != null) {
            qrData.append("&am=").append(request.getAmount());
        }
        qrData.append("&cu=INR");
        return qrData.toString();
    }

    /**
     * Convert QRPayment to DTO
     */
    private QRPaymentDTO convertToDTO(QRPayment qrPayment) {
        return QRPaymentDTO.builder()
                .qrPaymentId(qrPayment.getQrPaymentId())
                .qrCode(qrPayment.getQrCode())
                .qrType(qrPayment.getQrType())
                .amount(qrPayment.getAmount())
                .merchantName(qrPayment.getMerchantName())
                .merchantUpi(qrPayment.getMerchantUpi())
                .accountNumber(qrPayment.getAccountNumber())
                .ifscCode(qrPayment.getIfscCode())
                .transactionId(qrPayment.getTransactionId())
                .paymentStatus(qrPayment.getPaymentStatus())
                .qrData(qrPayment.getQrData())
                .isExpired(qrPayment.getIsExpired() == 1)
                .expiresAt(qrPayment.getExpiresAt())
                .createdAt(qrPayment.getCreatedAt())
                .completedAt(qrPayment.getCompletedAt())
                .build();
    }
}