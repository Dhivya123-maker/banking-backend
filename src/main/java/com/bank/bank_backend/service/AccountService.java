package com.bank.bank_backend.service;

import com.bank.bank_backend.exception.BusinessException;
import com.bank.bank_backend.model.entity.Account;
import com.bank.bank_backend.model.entity.Transaction;
import com.bank.bank_backend.model.entity.User;
import com.bank.bank_backend.model.entity.dto.*;
import com.bank.bank_backend.repository.AccountRepository;
import com.bank.bank_backend.repository.TransactionRepository;
import com.bank.bank_backend.repository.UserRepository;
import com.bank.bank_backend.config.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final SecurityUtil securityUtil;
    private final PdfService pdfService;

    /**
     * Get account details for logged-in user
     */
    public ApiResponse<AccountDTO> getMyAccount(Long userId) {
        log.info("Getting account for user: {}", userId);

        List<Account> accounts = accountRepository.findByUserId(userId);

        if (accounts.isEmpty()) {
            throw new BusinessException("No account found for user");
        }

        Account account = accounts.get(0); // Get primary account

        AccountDTO accountDTO = AccountDTO.builder()
                .accountId(account.getAccountId())
                .accountNumber(account.getAccountNumber())
                .accountType(account.getAccountType())
                .balance(account.getBalance())
                .availableBalance(account.getAvailableBalance())
                .currency(account.getCurrency())
                .accountStatus(account.getAccountStatus())
                .ifscCode(account.getIfscCode())
                .branchName(account.getBranchName())
                .build();

        return ApiResponse.success(accountDTO, "Account details retrieved successfully");
    }

    /**
     * Get recent transactions
     */
    public ApiResponse<List<TransactionDTO>> getRecentTransactions(Long userId) {
        log.info("Getting recent transactions for user: {}", userId);

        List<Account> accounts = accountRepository.findByUserId(userId);

        if (accounts.isEmpty()) {
            throw new BusinessException("No account found for user");
        }

        Account account = accounts.get(0);
        List<Transaction> transactions = transactionRepository.findRecentByAccountId(account.getAccountId(), 10);

        List<TransactionDTO> transactionDTOs = transactions.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ApiResponse.success(transactionDTOs, "Transactions retrieved successfully");
    }

    /**
     * Send money to another account
     */
    @Transactional
    public ApiResponse<TransactionDTO> sendMoney(Long userId, SendMoneyRequest request) {
        log.info("Processing money transfer from user: {}", userId);

        // Verify user's MPIN
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("User not found"));

        String inputHash = securityUtil.hashMpin(request.getMpin(), user.getMpinSalt());
        if (!inputHash.equals(user.getMpinHash())) {
            throw new BusinessException("Invalid MPIN");
        }

        // Get sender's account
        List<Account> senderAccounts = accountRepository.findByUserId(userId);
        if (senderAccounts.isEmpty()) {
            throw new BusinessException("Sender account not found");
        }
        Account fromAccount = senderAccounts.get(0);

        // Get receiver's account
        Account toAccount;

        // Check if receiverMobile is provided (for money request feature)
        if (request.getReceiverMobile() != null && !request.getReceiverMobile().isEmpty()) {
            User receiver = userRepository.findByMobileNumber(request.getReceiverMobile())
                    .orElseThrow(() -> new BusinessException("Receiver not found"));

            List<Account> receiverAccounts = accountRepository.findByUserId(receiver.getUserId());
            if (receiverAccounts.isEmpty()) {
                throw new BusinessException("Receiver account not found");
            }
            toAccount = receiverAccounts.get(0);
        }
        // Otherwise use account number
        else if (request.getToAccountNumber() != null && !request.getToAccountNumber().isEmpty()) {
            toAccount = accountRepository.findByAccountNumber(request.getToAccountNumber())
                    .orElseThrow(() -> new BusinessException("Receiver account not found"));
        }
        else {
            throw new BusinessException("Either account number or mobile number is required");
        }

        // Validate
        if (fromAccount.getAccountId().equals(toAccount.getAccountId())) {
            throw new BusinessException("Cannot transfer to same account");
        }

        if (fromAccount.getBalance().compareTo(request.getAmount()) < 0) {
            throw new BusinessException("Insufficient balance");
        }

        if (!"ACTIVE".equals(fromAccount.getAccountStatus())) {
            throw new BusinessException("Sender account is not active");
        }

        if (!"ACTIVE".equals(toAccount.getAccountStatus())) {
            throw new BusinessException("Receiver account is not active");
        }

        BigDecimal senderBalanceBefore = fromAccount.getBalance();
        BigDecimal receiverBalanceBefore = toAccount.getBalance();

        // Deduct from sender
        fromAccount.setBalance(fromAccount.getBalance().subtract(request.getAmount()));
        fromAccount.setAvailableBalance(fromAccount.getAvailableBalance().subtract(request.getAmount()));
        fromAccount.setLastTransaction(LocalDateTime.now());
        accountRepository.save(fromAccount);

        // Add to receiver
        toAccount.setBalance(toAccount.getBalance().add(request.getAmount()));
        toAccount.setAvailableBalance(toAccount.getAvailableBalance().add(request.getAmount()));
        toAccount.setLastTransaction(LocalDateTime.now());
        accountRepository.save(toAccount);

        // Create transaction records
        String baseReference = "TXN" + System.currentTimeMillis();
        String senderRefNumber = baseReference + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String receiverRefNumber = baseReference + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // Debit transaction for sender
        Transaction debitTxn = Transaction.builder()
                .accountId(fromAccount.getAccountId())
                .transactionType("TRANSFER_OUT")
                .amount(request.getAmount())
                .balanceBefore(senderBalanceBefore)
                .balanceAfter(fromAccount.getBalance())
                .referenceNumber(senderRefNumber)
                .beneficiaryAccount(toAccount.getAccountNumber())
                .beneficiaryName("Transfer")
                .description(request.getDescription())
                .status("SUCCESS")
                .channel("WEB")
                .completedAt(LocalDateTime.now())
                .build();

        transactionRepository.save(debitTxn);

        // Credit transaction for receiver
        Transaction creditTxn = Transaction.builder()
                .accountId(toAccount.getAccountId())
                .transactionType("TRANSFER_IN")
                .amount(request.getAmount())
                .balanceBefore(receiverBalanceBefore)
                .balanceAfter(toAccount.getBalance())
                .referenceNumber(receiverRefNumber)
                .beneficiaryAccount(fromAccount.getAccountNumber())
                .beneficiaryName("Transfer")
                .description(request.getDescription())
                .status("SUCCESS")
                .channel("WEB")
                .completedAt(LocalDateTime.now())
                .build();

        transactionRepository.save(creditTxn);

        TransactionDTO responseDTO = convertToDTO(debitTxn);

        log.info("Money transfer successful. Sender ref: {}, Receiver ref: {}", senderRefNumber, receiverRefNumber);

        return ApiResponse.success(responseDTO, "Money transferred successfully");
    }

    /**
     * Convert Transaction entity to DTO
     */
    private TransactionDTO convertToDTO(Transaction transaction) {
        return TransactionDTO.builder()
                .transactionId(transaction.getTransactionId())
                .transactionRef(transaction.getReferenceNumber())
                .transactionType(transaction.getTransactionType())
                .amount(transaction.getAmount())
                .description(transaction.getDescription())
                .status(transaction.getStatus())
                .createdAt(transaction.getCreatedAt())
                .fromAccountNumber(null) // Will be filled from accountId if needed
                .toAccountNumber(transaction.getBeneficiaryAccount())
                .build();
    }


    /**
     * Get all transactions with optional filters
     */
    public ApiResponse<List<TransactionDTO>> getAllTransactions(Long userId, String type, String status,
                                                                LocalDate startDate, LocalDate endDate) {
        log.info("Getting all transactions for user: {} with filters", userId);

        List<Account> accounts = accountRepository.findByUserId(userId);
        if (accounts.isEmpty()) {
            throw new BusinessException("No account found for user");
        }

        Account account = accounts.get(0);
        List<Transaction> transactions = transactionRepository.findByAccountId(account.getAccountId());

        // Apply filters
        if (type != null && !type.isEmpty()) {
            transactions = transactions.stream()
                    .filter(t -> t.getTransactionType().equals(type))
                    .collect(Collectors.toList());
        }

        if (status != null && !status.isEmpty()) {
            transactions = transactions.stream()
                    .filter(t -> t.getStatus().equals(status))
                    .collect(Collectors.toList());
        }

        if (startDate != null) {
            transactions = transactions.stream()
                    .filter(t -> t.getCreatedAt().toLocalDate().isAfter(startDate.minusDays(1)))
                    .collect(Collectors.toList());
        }

        if (endDate != null) {
            transactions = transactions.stream()
                    .filter(t -> t.getCreatedAt().toLocalDate().isBefore(endDate.plusDays(1)))
                    .collect(Collectors.toList());
        }

        // Sort by date descending
        transactions.sort((t1, t2) -> t2.getCreatedAt().compareTo(t1.getCreatedAt()));

        List<TransactionDTO> transactionDTOs = transactions.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ApiResponse.success(transactionDTOs, "Transactions retrieved successfully");
    }


    /**
     * Generate PDF statement
     */
    public byte[] generateStatement(Long userId, LocalDate startDate, LocalDate endDate) {
        log.info("Generating statement for user: {} from {} to {}", userId, startDate, endDate);

        // Get user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("User not found"));

        // Get account
        List<Account> accounts = accountRepository.findByUserId(userId);
        if (accounts.isEmpty()) {
            throw new BusinessException("No account found for user");
        }
        Account account = accounts.get(0);

        // Get transactions for date range
        List<Transaction> allTransactions = transactionRepository.findByAccountId(account.getAccountId());

        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59, 59);

        List<Transaction> filteredTransactions = allTransactions.stream()
                .filter(t -> t.getCreatedAt().isAfter(start) && t.getCreatedAt().isBefore(end))
                .sorted((t1, t2) -> t2.getCreatedAt().compareTo(t1.getCreatedAt()))
                .collect(Collectors.toList());

        return pdfService.generateStatement(account, user, filteredTransactions, start, end);
    }
}