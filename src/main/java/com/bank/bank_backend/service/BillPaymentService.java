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
public class BillPaymentService {

    private final BillerRepository billerRepository;
    private final SavedBillerRepository savedBillerRepository;
    private final BillPaymentRepository billPaymentRepository;
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final SecurityUtil securityUtil;

    /**
     * Get all active billers
     */
    public ApiResponse<List<BillerDTO>> getAllBillers() {
        log.info("Getting all active billers");

        List<Biller> billers = billerRepository.findAllActive();

        List<BillerDTO> billerDTOs = billers.stream()
                .map(this::convertBillerToDTO)
                .collect(Collectors.toList());

        return ApiResponse.success(billerDTOs, "Billers retrieved successfully");
    }

    /**
     * Get billers by category
     */
    public ApiResponse<List<BillerDTO>> getBillersByCategory(String category) {
        log.info("Getting billers for category: {}", category);

        List<Biller> billers = billerRepository.findByCategory(category);

        List<BillerDTO> billerDTOs = billers.stream()
                .map(this::convertBillerToDTO)
                .collect(Collectors.toList());

        return ApiResponse.success(billerDTOs, "Billers retrieved successfully");
    }

    /**
     * Search billers by name
     */
    public ApiResponse<List<BillerDTO>> searchBillers(String searchTerm) {
        log.info("Searching billers with term: {}", searchTerm);

        List<Biller> billers = billerRepository.searchByName(searchTerm);

        List<BillerDTO> billerDTOs = billers.stream()
                .map(this::convertBillerToDTO)
                .collect(Collectors.toList());

        return ApiResponse.success(billerDTOs, "Search results retrieved successfully");
    }

    /**
     * Get saved billers for user
     */
    public ApiResponse<List<SavedBillerDTO>> getSavedBillers(Long userId) {
        log.info("Getting saved billers for user: {}", userId);

        List<SavedBiller> savedBillers = savedBillerRepository.findByUserId(userId);

        List<SavedBillerDTO> savedBillerDTOs = savedBillers.stream()
                .map(this::convertSavedBillerToDTO)
                .collect(Collectors.toList());

        return ApiResponse.success(savedBillerDTOs, "Saved billers retrieved successfully");
    }

    /**
     * Save a biller
     */
    @Transactional
    public ApiResponse<SavedBillerDTO> saveBiller(Long userId, SaveBillerRequest request) {
        log.info("Saving biller for user: {}", userId);

        // Validate biller exists
        Biller biller = billerRepository.findById(request.getBillerId())
                .orElseThrow(() -> new BusinessException("Biller not found"));

        // Check if already saved
        if (savedBillerRepository.existsByUserIdAndBillerIdAndConsumerNumber(userId, request.getBillerId(), request.getConsumerNumber())) {
            throw new BusinessException("This biller is already saved");
        }

        // Generate ID manually
        Long nextId = savedBillerRepository.count() + 1;

        // Create saved biller
        SavedBiller savedBiller = new SavedBiller();
        savedBiller.setSavedBillerId(nextId); // ← Set ID manually
        savedBiller.setUserId(userId);
        savedBiller.setBillerId(request.getBillerId());
        savedBiller.setConsumerNumber(request.getConsumerNumber());
        savedBiller.setNickname(request.getNickname());
        savedBiller.setCreatedAt(LocalDateTime.now()); // ← Set timestamp

        savedBiller = savedBillerRepository.save(savedBiller);

        log.info("Biller saved successfully: {}", savedBiller.getSavedBillerId());

        SavedBillerDTO dto = convertSavedBillerToDTO(savedBiller);

        return ApiResponse.success(dto, "Biller saved successfully");
    }

    /**
     * Remove saved biller
     */
    @Transactional
    public ApiResponse<String> removeSavedBiller(Long userId, Long savedBillerId) {
        log.info("Removing saved biller {} for user: {}", savedBillerId, userId);

        SavedBiller savedBiller = savedBillerRepository.findById(savedBillerId)
                .orElseThrow(() -> new BusinessException("Saved biller not found"));

        // Verify ownership
        if (!savedBiller.getUserId().equals(userId)) {
            throw new BusinessException("Access denied");
        }

        savedBillerRepository.delete(savedBiller);

        log.info("Saved biller removed successfully");

        return ApiResponse.success(null, "Biller removed successfully");
    }

    /**
     * Pay bill
     */
    @Transactional
    public ApiResponse<BillPaymentDTO> payBill(Long userId, PayBillRequest request) {
        log.info("Processing bill payment for user: {}", userId);

        // Verify user's MPIN
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("User not found"));

        String inputHash = securityUtil.hashMpin(request.getMpin(), user.getMpinSalt());
        if (!inputHash.equals(user.getMpinHash())) {
            throw new BusinessException("Invalid MPIN");
        }

        // Validate biller
        Biller biller = billerRepository.findById(request.getBillerId())
                .orElseThrow(() -> new BusinessException("Biller not found"));

        // Validate amount
        if (request.getAmount().compareTo(biller.getMinAmount()) < 0) {
            throw new BusinessException("Amount must be at least " + biller.getMinAmount());
        }

        if (request.getAmount().compareTo(biller.getMaxAmount()) > 0) {
            throw new BusinessException("Amount cannot exceed " + biller.getMaxAmount());
        }

        // Get user's account
        List<Account> accounts = accountRepository.findByUserId(userId);
        if (accounts.isEmpty()) {
            throw new BusinessException("Account not found");
        }
        Account account = accounts.get(0);

        // Check balance
        if (account.getBalance().compareTo(request.getAmount()) < 0) {
            throw new BusinessException("Insufficient balance");
        }

        // Check account status
        if (!"ACTIVE".equals(account.getAccountStatus())) {
            throw new BusinessException("Account is not active");
        }

        BigDecimal balanceBefore = account.getBalance();

        // Deduct amount from account
        account.setBalance(account.getBalance().subtract(request.getAmount()));
        account.setAvailableBalance(account.getAvailableBalance().subtract(request.getAmount()));
        account.setLastTransaction(LocalDateTime.now());
        accountRepository.save(account);

        // Create transaction record
        String referenceNumber = "BILL" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Transaction transaction = Transaction.builder()
                .accountId(account.getAccountId())
                .transactionType("BILL_PAYMENT")
                .amount(request.getAmount())
                .balanceBefore(balanceBefore)
                .balanceAfter(account.getBalance())
                .referenceNumber(referenceNumber)
                .beneficiaryAccount(request.getConsumerNumber())
                .beneficiaryName(biller.getBillerName())
                .description("Bill payment - " + biller.getBillerName())
                .status("SUCCESS")
                .channel("WEB")
                .completedAt(LocalDateTime.now())
                .build();

        transaction = transactionRepository.save(transaction);

        // Create bill payment record
        String confirmationNumber = "CONF" + System.currentTimeMillis();

        BillPayment billPayment = new BillPayment();
        billPayment.setUserId(userId);
        billPayment.setBillerId(request.getBillerId());
        billPayment.setAccountId(account.getAccountId());
        billPayment.setConsumerNumber(request.getConsumerNumber());
        billPayment.setAmount(request.getAmount());
        billPayment.setPaymentStatus("SUCCESS");
        billPayment.setTransactionId(transaction.getTransactionId());
        billPayment.setBillMonth(request.getBillMonth());
        billPayment.setBillYear(request.getBillYear());
        billPayment.setPaidDate(LocalDateTime.now());
        billPayment.setReferenceNumber(referenceNumber);
        billPayment.setConfirmationNumber(confirmationNumber);
        billPayment.setRemarks("Bill payment successful");

        billPayment = billPaymentRepository.save(billPayment);

        // Save biller if requested
        if (Boolean.TRUE.equals(request.getSaveBiller())) {
            if (!savedBillerRepository.existsByUserIdAndBillerIdAndConsumerNumber(userId, request.getBillerId(), request.getConsumerNumber())) {
                // Generate ID manually
                Long nextId = savedBillerRepository.count() + 1;

                SavedBiller savedBiller = new SavedBiller();
                savedBiller.setSavedBillerId(nextId); // Set ID manually
                savedBiller.setUserId(userId);
                savedBiller.setBillerId(request.getBillerId());
                savedBiller.setConsumerNumber(request.getConsumerNumber());
                savedBiller.setNickname(request.getNickname());
                savedBiller.setCreatedAt(LocalDateTime.now());
                savedBillerRepository.save(savedBiller);
            }
        }
        log.info("Bill payment completed successfully: {}", billPayment.getPaymentId());

        BillPaymentDTO dto = convertBillPaymentToDTO(billPayment);

        return ApiResponse.success(dto, "Bill payment successful");
    }

    /**
     * Get payment history
     */
    public ApiResponse<List<BillPaymentDTO>> getPaymentHistory(Long userId) {
        log.info("Getting payment history for user: {}", userId);

        List<BillPayment> payments = billPaymentRepository.findByUserId(userId);

        List<BillPaymentDTO> paymentDTOs = payments.stream()
                .map(this::convertBillPaymentToDTO)
                .collect(Collectors.toList());

        return ApiResponse.success(paymentDTOs, "Payment history retrieved successfully");
    }

    /**
     * Get payment by ID
     */
    public ApiResponse<BillPaymentDTO> getPaymentById(Long userId, Long paymentId) {
        log.info("Getting payment {} for user: {}", paymentId, userId);

        BillPayment payment = billPaymentRepository.findById(paymentId)
                .orElseThrow(() -> new BusinessException("Payment not found"));

        // Verify ownership
        if (!payment.getUserId().equals(userId)) {
            throw new BusinessException("Access denied");
        }

        BillPaymentDTO dto = convertBillPaymentToDTO(payment);

        return ApiResponse.success(dto, "Payment retrieved successfully");
    }

    /**
     * Convert Biller to DTO
     */
    private BillerDTO convertBillerToDTO(Biller biller) {
        return BillerDTO.builder()
                .billerId(biller.getBillerId())
                .billerName(biller.getBillerName())
                .billerCategory(biller.getBillerCategory())
                .billerCode(biller.getBillerCode())
                .billerLogo(biller.getBillerLogo())
                .convenienceFee(biller.getConvenienceFee())
                .consumerNumberLabel(biller.getConsumerNumberLabel())
                .consumerNumberRegex(biller.getConsumerNumberRegex())
                .isActive(biller.getIsActive() == 1)
                .supportsFetchBill(biller.getSupportsFetchBill() == 1)
                .minAmount(biller.getMinAmount())
                .maxAmount(biller.getMaxAmount())
                .build();
    }

    /**
     * Convert SavedBiller to DTO
     */
    private SavedBillerDTO convertSavedBillerToDTO(SavedBiller savedBiller) {
        Biller biller = billerRepository.findById(savedBiller.getBillerId())
                .orElseThrow(() -> new BusinessException("Biller not found"));

        return SavedBillerDTO.builder()
                .savedBillerId(savedBiller.getSavedBillerId())
                .billerId(savedBiller.getBillerId())
                .billerName(biller.getBillerName())
                .billerCategory(biller.getBillerCategory())
                .billerCode(biller.getBillerCode())
                .nickname(savedBiller.getNickname())
                .consumerNumber(savedBiller.getConsumerNumber())
                .isAutopayEnabled(savedBiller.getIsAutopayEnabled() == 1)
                .minAmount(biller.getMinAmount())
                .maxAmount(biller.getMaxAmount())
                .createdAt(savedBiller.getCreatedAt())
                .build();
    }

    /**
     * Convert BillPayment to DTO
     */
    private BillPaymentDTO convertBillPaymentToDTO(BillPayment payment) {
        Biller biller = billerRepository.findById(payment.getBillerId())
                .orElseThrow(() -> new BusinessException("Biller not found"));

        return BillPaymentDTO.builder()
                .paymentId(payment.getPaymentId())
                .billerId(payment.getBillerId())
                .billerName(biller.getBillerName())
                .billerCategory(biller.getBillerCategory())
                .consumerNumber(payment.getConsumerNumber())
                .amount(payment.getAmount())
                .paymentStatus(payment.getPaymentStatus())
                .transactionId(payment.getTransactionId())
                .billMonth(payment.getBillMonth())
                .billYear(payment.getBillYear())
                .dueDate(payment.getDueDate())
                .paidDate(payment.getPaidDate())
                .referenceNumber(payment.getReferenceNumber())
                .confirmationNumber(payment.getConfirmationNumber())
                .paymentMode(payment.getPaymentMode())
                .remarks(payment.getRemarks())
                .createdAt(payment.getCreatedAt())
                .build();
    }
}