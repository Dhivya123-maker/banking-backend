package com.bank.bank_backend.service;

import com.bank.bank_backend.exception.BusinessException;
import com.bank.bank_backend.model.entity.*;
import com.bank.bank_backend.model.entity.dto.*;
import com.bank.bank_backend.repository.*;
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
public class MoneyRequestService {

    private final MoneyRequestRepository moneyRequestRepository;
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final AccountService accountService;  // ← Change from TransactionService to AccountService

    /**
     * Create a new money request
     */
    @Transactional
    public ApiResponse<MoneyRequestDTO> createMoneyRequest(Long requesterId, CreateMoneyRequestRequest request) {
        log.info("Creating money request from user {} to mobile {}", requesterId, request.getRequesteeMobile());

        // Validate amount
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Amount must be greater than zero");
        }

        if (request.getAmount().compareTo(new BigDecimal("100000")) > 0) {
            throw new BusinessException("Maximum request amount is ₹1,00,000");
        }

        // Get requester
        User requester = userRepository.findById(requesterId)
                .orElseThrow(() -> new BusinessException("Requester not found"));

        // Get requestee by mobile number
        User requestee = userRepository.findByMobileNumber(request.getRequesteeMobile())
                .orElseThrow(() -> new BusinessException("User with mobile number " + request.getRequesteeMobile() + " not found"));

        // Cannot request money from yourself
        if (requesterId.equals(requestee.getUserId())) {
            throw new BusinessException("You cannot request money from yourself");
        }

        // Check if requestee has active account
        List<Account> requesteeAccounts = accountRepository.findByUserId(requestee.getUserId());

        if (requesteeAccounts.isEmpty()) {
            throw new BusinessException("Requestee does not have an active account");
        }

        Account requesteeAccount = requesteeAccounts.get(0);

        if (!"ACTIVE".equals(requesteeAccount.getAccountStatus())) {
            throw new BusinessException("Requestee's account is not active");
        }

        // Create money request
        MoneyRequest moneyRequest = new MoneyRequest();
        moneyRequest.setRequesterId(requesterId);
        moneyRequest.setRequesteeId(requestee.getUserId());
        moneyRequest.setAmount(request.getAmount());
        moneyRequest.setDescription(request.getDescription());
        moneyRequest.setStatus("PENDING");

        moneyRequest = moneyRequestRepository.save(moneyRequest);

        log.info("Money request created successfully: {}", moneyRequest.getRequestId());

        MoneyRequestDTO dto = buildMoneyRequestDTO(moneyRequest, "SENT");

        return ApiResponse.success(dto, "Money request sent successfully");
    }
    /**
     * Get all money requests for a user (sent and received)
     */
    public ApiResponse<List<MoneyRequestDTO>> getAllMoneyRequests(Long userId) {
        log.info("Getting all money requests for user: {}", userId);

        List<MoneyRequest> sentRequests = moneyRequestRepository.findByRequesterId(userId);
        List<MoneyRequest> receivedRequests = moneyRequestRepository.findByRequesteeId(userId);

        List<MoneyRequestDTO> allRequests = sentRequests.stream()
                .map(mr -> buildMoneyRequestDTO(mr, "SENT"))
                .collect(Collectors.toList());

        allRequests.addAll(receivedRequests.stream()
                .map(mr -> buildMoneyRequestDTO(mr, "RECEIVED"))
                .collect(Collectors.toList()));

        // Sort by created date descending
        allRequests.sort((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()));

        return ApiResponse.success(allRequests, "Money requests retrieved successfully");
    }

    /**
     * Get pending money requests received by user
     */
    public ApiResponse<List<MoneyRequestDTO>> getPendingRequests(Long userId) {
        log.info("Getting pending money requests for user: {}", userId);

        List<MoneyRequest> pendingRequests = moneyRequestRepository.findPendingRequestsByRequesteeId(userId);

        List<MoneyRequestDTO> dtos = pendingRequests.stream()
                .map(mr -> buildMoneyRequestDTO(mr, "RECEIVED"))
                .collect(Collectors.toList());

        return ApiResponse.success(dtos, "Pending requests retrieved successfully");
    }

    /**
     * Accept a money request and process payment
     */
    @Transactional
    public ApiResponse<MoneyRequestDTO> acceptMoneyRequest(Long requesteeId, Long requestId, String mpin) {
        log.info("User {} accepting money request {}", requesteeId, requestId);

        MoneyRequest moneyRequest = moneyRequestRepository.findById(requestId)
                .orElseThrow(() -> new BusinessException("Money request not found"));

        // Validate requestee
        if (!moneyRequest.getRequesteeId().equals(requesteeId)) {
            throw new BusinessException("You are not authorized to accept this request");
        }

        // Check if already processed
        if (!"PENDING".equals(moneyRequest.getStatus())) {
            throw new BusinessException("This request has already been processed");
        }

        // Check if expired
        if (LocalDateTime.now().isAfter(moneyRequest.getExpiresAt())) {
            moneyRequest.setStatus("EXPIRED");
            moneyRequestRepository.save(moneyRequest);
            throw new BusinessException("This request has expired");
        }

        // Get requester's mobile number
        User requester = userRepository.findById(moneyRequest.getRequesterId())
                .orElseThrow(() -> new BusinessException("Requester not found"));

        // Create SendMoneyRequest with mobile number
        SendMoneyRequest sendMoneyRequest = SendMoneyRequest.builder()
                .receiverMobile(requester.getMobileNumber())
                .amount(moneyRequest.getAmount())
                .description("Payment for: " + (moneyRequest.getDescription() != null ? moneyRequest.getDescription() : "Money request"))
                .mpin(mpin)
                .build();

        try {
            // Use AccountService directly
            ApiResponse<TransactionDTO> transactionResponse = accountService.sendMoney(requesteeId, sendMoneyRequest);

            if (transactionResponse.isSuccess() && transactionResponse.getData() != null) {
                // Update money request
                moneyRequest.setStatus("COMPLETED");
                moneyRequest.setTransactionId(transactionResponse.getData().getTransactionId());
                moneyRequestRepository.save(moneyRequest);

                log.info("Money request {} accepted and payment completed", requestId);

                MoneyRequestDTO dto = buildMoneyRequestDTO(moneyRequest, "RECEIVED");
                return ApiResponse.success(dto, "Money request accepted and payment completed");
            } else {
                throw new BusinessException("Failed to process payment");
            }
        } catch (Exception e) {
            log.error("Error processing payment for money request {}: {}", requestId, e.getMessage());
            throw new BusinessException("Failed to process payment: " + e.getMessage());
        }
    }
    /**
     * Reject a money request
     */
    @Transactional
    public ApiResponse<MoneyRequestDTO> rejectMoneyRequest(Long requesteeId, Long requestId) {
        log.info("User {} rejecting money request {}", requesteeId, requestId);

        MoneyRequest moneyRequest = moneyRequestRepository.findById(requestId)
                .orElseThrow(() -> new BusinessException("Money request not found"));

        // Validate requestee
        if (!moneyRequest.getRequesteeId().equals(requesteeId)) {
            throw new BusinessException("You are not authorized to reject this request");
        }

        // Check if already processed
        if (!"PENDING".equals(moneyRequest.getStatus())) {
            throw new BusinessException("This request has already been processed");
        }

        moneyRequest.setStatus("REJECTED");
        moneyRequestRepository.save(moneyRequest);

        log.info("Money request {} rejected", requestId);

        MoneyRequestDTO dto = buildMoneyRequestDTO(moneyRequest, "RECEIVED");
        return ApiResponse.success(dto, "Money request rejected");
    }

    /**
     * Cancel a money request (by requester)
     */
    @Transactional
    public ApiResponse<MoneyRequestDTO> cancelMoneyRequest(Long requesterId, Long requestId) {
        log.info("User {} cancelling money request {}", requesterId, requestId);

        MoneyRequest moneyRequest = moneyRequestRepository.findById(requestId)
                .orElseThrow(() -> new BusinessException("Money request not found"));

        // Validate requester
        if (!moneyRequest.getRequesterId().equals(requesterId)) {
            throw new BusinessException("You are not authorized to cancel this request");
        }

        // Can only cancel pending requests
        if (!"PENDING".equals(moneyRequest.getStatus())) {
            throw new BusinessException("Only pending requests can be cancelled");
        }

        moneyRequest.setStatus("CANCELLED");
        moneyRequestRepository.save(moneyRequest);

        log.info("Money request {} cancelled", requestId);

        MoneyRequestDTO dto = buildMoneyRequestDTO(moneyRequest, "SENT");
        return ApiResponse.success(dto, "Money request cancelled");
    }

    /**
     * Build MoneyRequestDTO from entity
     */
    private MoneyRequestDTO buildMoneyRequestDTO(MoneyRequest moneyRequest, String requestType) {
        User requester = userRepository.findById(moneyRequest.getRequesterId()).orElse(null);
        User requestee = userRepository.findById(moneyRequest.getRequesteeId()).orElse(null);

        return MoneyRequestDTO.builder()
                .requestId(moneyRequest.getRequestId())
                .requesterId(moneyRequest.getRequesterId())
                .requesterName(requester != null ? requester.getFullName() : "Unknown")
                .requesterMobile(requester != null ? requester.getMobileNumber() : "Unknown")
                .requesteeId(moneyRequest.getRequesteeId())
                .requesteeName(requestee != null ? requestee.getFullName() : "Unknown")
                .requesteeMobile(requestee != null ? requestee.getMobileNumber() : "Unknown")
                .amount(moneyRequest.getAmount())
                .description(moneyRequest.getDescription())
                .status(moneyRequest.getStatus())
                .transactionId(moneyRequest.getTransactionId())
                .createdAt(moneyRequest.getCreatedAt())
                .updatedAt(moneyRequest.getUpdatedAt())
                .expiresAt(moneyRequest.getExpiresAt())
                .requestType(requestType)
                .build();
    }
}