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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CardService {

    private final CardRepository cardRepository;
    private final CardTransactionRepository cardTransactionRepository;
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;

    /**
     * Get all cards for a user
     */
    public ApiResponse<List<CardDTO>> getAllCards(Long userId) {
        log.info("Getting all cards for user: {}", userId);

        List<Card> cards = cardRepository.findByUserId(userId);

        List<CardDTO> cardDTOs = cards.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ApiResponse.success(cardDTOs, "Cards retrieved successfully");
    }

    /**
     * Get active cards only
     */
    public ApiResponse<List<CardDTO>> getActiveCards(Long userId) {
        log.info("Getting active cards for user: {}", userId);

        List<Card> cards = cardRepository.findActiveCardsByUserId(userId);

        List<CardDTO> cardDTOs = cards.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ApiResponse.success(cardDTOs, "Active cards retrieved successfully");
    }

    /**
     * Get card by ID
     */
    public ApiResponse<CardDTO> getCardById(Long userId, Long cardId) {
        log.info("Getting card {} for user: {}", cardId, userId);

        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new BusinessException("Card not found"));

        // Verify ownership
        if (!card.getUserId().equals(userId)) {
            throw new BusinessException("Access denied");
        }

        CardDTO cardDTO = convertToDTO(card);

        return ApiResponse.success(cardDTO, "Card retrieved successfully");
    }

    /**
     * Add new card
     */
    @Transactional
    public ApiResponse<CardDTO> addCard(Long userId, AddCardRequest request) {
        log.info("Adding new card for user: {}", userId);

        // Validate user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("User not found"));

        // Get user's account
        List<Account> accounts = accountRepository.findByUserId(userId);
        if (accounts.isEmpty()) {
            throw new BusinessException("User does not have an account");
        }
        Account account = accounts.get(0);

        // Validate card number
        String cleanCardNumber = request.getCardNumber().replaceAll("[^0-9]", "");
        if (cleanCardNumber.length() != 16) {
            throw new BusinessException("Card number must be 16 digits");
        }

        // Format card number: 1234-5678-9012-3456
        String formattedCardNumber = formatCardNumber(cleanCardNumber);

        // Check if card already exists
        if (cardRepository.existsByCardNumber(formattedCardNumber)) {
            throw new BusinessException("Card already exists");
        }

        // Validate expiry date
        int expiryMonth = Integer.parseInt(request.getExpiryMonth());
        int expiryYear = Integer.parseInt(request.getExpiryYear());

        if (expiryMonth < 1 || expiryMonth > 12) {
            throw new BusinessException("Invalid expiry month");
        }

        LocalDate expiryDate = LocalDate.of(expiryYear, expiryMonth, 1).plusMonths(1).minusDays(1);

        if (expiryDate.isBefore(LocalDate.now())) {
            throw new BusinessException("Card has expired");
        }

        // Validate CVV
        if (request.getCvv() == null || !request.getCvv().matches("\\d{3}")) {
            throw new BusinessException("CVV must be 3 digits");
        }

        // Check if this is the first card (set as primary)
        long existingCards = cardRepository.countActiveCards(userId);
        boolean isPrimary = existingCards == 0;

        // Encrypt CVV (simple encryption - in production use proper encryption)
        String encryptedCvv = "ENCRYPTED_" + request.getCvv();

        // Create card
        Card card = new Card();
        card.setUserId(userId);
        card.setAccountId(account.getAccountId());
        card.setCardNumber(formattedCardNumber);
        card.setCardType(request.getCardType());
        card.setCardHolderName(request.getCardHolderName().toUpperCase());
        card.setExpiryDate(expiryDate);
        card.setCvvEncrypted(encryptedCvv);
        card.setCardStatus("ACTIVE");
        card.setIsPrimary(isPrimary ? 1 : 0);
        card.setDailyLimit(request.getDailyLimit() != null ? request.getDailyLimit() : new BigDecimal("50000"));
        card.setMonthlyLimit(request.getMonthlyLimit() != null ? request.getMonthlyLimit() : new BigDecimal("500000"));
        card.setAtmEnabled(1);
        card.setOnlineEnabled(1);
        card.setContactlessEnabled(1);
        card.setInternationalEnabled(0);

        card = cardRepository.save(card);

        log.info("Card added successfully: {}", card.getCardId());

        CardDTO cardDTO = convertToDTO(card);

        return ApiResponse.success(cardDTO, "Card added successfully");
    }

    /**
     * Block/Unblock card
     */
    @Transactional
    public ApiResponse<CardDTO> updateCardStatus(Long userId, Long cardId, String status) {
        log.info("Updating card {} status to {} for user: {}", cardId, status, userId);

        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new BusinessException("Card not found"));

        // Verify ownership
        if (!card.getUserId().equals(userId)) {
            throw new BusinessException("Access denied");
        }

        // Validate status
        if (!List.of("ACTIVE", "BLOCKED", "LOST", "STOLEN", "CLOSED").contains(status)) {
            throw new BusinessException("Invalid card status");
        }

        card.setCardStatus(status);
        cardRepository.save(card);

        log.info("Card status updated successfully");

        CardDTO cardDTO = convertToDTO(card);

        return ApiResponse.success(cardDTO, "Card status updated successfully");
    }

    /**
     * Set card as primary
     */
    @Transactional
    public ApiResponse<CardDTO> setPrimaryCard(Long userId, Long cardId) {
        log.info("Setting card {} as primary for user: {}", cardId, userId);

        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new BusinessException("Card not found"));

        // Verify ownership
        if (!card.getUserId().equals(userId)) {
            throw new BusinessException("Access denied");
        }

        // Card must be active
        if (!"ACTIVE".equals(card.getCardStatus())) {
            throw new BusinessException("Only active cards can be set as primary");
        }

        // Unset current primary card
        cardRepository.findPrimaryCard(userId).ifPresent(primaryCard -> {
            primaryCard.setIsPrimary(0);
            cardRepository.save(primaryCard);
        });

        // Set new primary
        card.setIsPrimary(1);
        cardRepository.save(card);

        log.info("Primary card updated successfully");

        CardDTO cardDTO = convertToDTO(card);

        return ApiResponse.success(cardDTO, "Primary card set successfully");
    }

    /**
     * Update card limits
     */
    @Transactional
    public ApiResponse<CardDTO> updateCardLimits(Long userId, Long cardId, UpdateCardLimitsRequest request) {
        log.info("Updating limits for card {} for user: {}", cardId, userId);

        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new BusinessException("Card not found"));

        // Verify ownership
        if (!card.getUserId().equals(userId)) {
            throw new BusinessException("Access denied");
        }

        // Validate limits
        if (request.getDailyLimit() != null) {
            if (request.getDailyLimit().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessException("Daily limit must be greater than zero");
            }
            if (request.getDailyLimit().compareTo(new BigDecimal("200000")) > 0) {
                throw new BusinessException("Daily limit cannot exceed ₹2,00,000");
            }
            card.setDailyLimit(request.getDailyLimit());
        }

        if (request.getMonthlyLimit() != null) {
            if (request.getMonthlyLimit().compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessException("Monthly limit must be greater than zero");
            }
            if (request.getMonthlyLimit().compareTo(new BigDecimal("2000000")) > 0) {
                throw new BusinessException("Monthly limit cannot exceed ₹20,00,000");
            }
            card.setMonthlyLimit(request.getMonthlyLimit());
        }

        cardRepository.save(card);

        log.info("Card limits updated successfully");

        CardDTO cardDTO = convertToDTO(card);

        return ApiResponse.success(cardDTO, "Card limits updated successfully");
    }

    /**
     * Update card settings (ATM, Online, etc.)
     */
    @Transactional
    public ApiResponse<CardDTO> updateCardSettings(Long userId, Long cardId, UpdateCardSettingsRequest request) {
        log.info("Updating settings for card {} for user: {}", cardId, userId);

        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new BusinessException("Card not found"));

        // Verify ownership
        if (!card.getUserId().equals(userId)) {
            throw new BusinessException("Access denied");
        }

        if (request.getAtmEnabled() != null) {
            card.setAtmEnabled(request.getAtmEnabled() ? 1 : 0);
        }

        if (request.getOnlineEnabled() != null) {
            card.setOnlineEnabled(request.getOnlineEnabled() ? 1 : 0);
        }

        if (request.getContactlessEnabled() != null) {
            card.setContactlessEnabled(request.getContactlessEnabled() ? 1 : 0);
        }

        if (request.getInternationalEnabled() != null) {
            card.setInternationalEnabled(request.getInternationalEnabled() ? 1 : 0);
        }

        cardRepository.save(card);

        log.info("Card settings updated successfully");

        CardDTO cardDTO = convertToDTO(card);

        return ApiResponse.success(cardDTO, "Card settings updated successfully");
    }

    /**
     * Get card transactions
     */
    public ApiResponse<List<CardTransactionDTO>> getCardTransactions(Long userId, Long cardId) {
        log.info("Getting transactions for card {} for user: {}", cardId, userId);

        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new BusinessException("Card not found"));

        // Verify ownership
        if (!card.getUserId().equals(userId)) {
            throw new BusinessException("Access denied");
        }

        List<CardTransaction> transactions = cardTransactionRepository.findByCardId(cardId);

        List<CardTransactionDTO> transactionDTOs = transactions.stream()
                .map(this::convertTransactionToDTO)
                .collect(Collectors.toList());

        return ApiResponse.success(transactionDTOs, "Transactions retrieved successfully");
    }

    /**
     * Convert Card to CardDTO
     */
    private CardDTO convertToDTO(Card card) {
        // Mask card number: **** **** **** 1234
        String maskedNumber = maskCardNumber(card.getCardNumber());

        // Format expiry date: MM/YY
        String expiryDateFormatted = card.getExpiryDate().format(DateTimeFormatter.ofPattern("MM/yy"));

        // Detect card brand
        String cardBrand = detectCardBrand(card.getCardNumber());

        return CardDTO.builder()
                .cardId(card.getCardId())
                .cardNumber(maskedNumber)
                .cardType(card.getCardType())
                .cardHolderName(card.getCardHolderName())
                .expiryDate(expiryDateFormatted)
                .cardStatus(card.getCardStatus())
                .isPrimary(card.getIsPrimary() == 1)
                .dailyLimit(card.getDailyLimit())
                .monthlyLimit(card.getMonthlyLimit())
                .atmEnabled(card.getAtmEnabled() == 1)
                .onlineEnabled(card.getOnlineEnabled() == 1)
                .contactlessEnabled(card.getContactlessEnabled() == 1)
                .internationalEnabled(card.getInternationalEnabled() == 1)
                .issuedDate(card.getIssuedDate())
                .lastUsedDate(card.getLastUsedDate())
                .cardBrand(cardBrand)
                .build();
    }

    /**
     * Convert CardTransaction to DTO
     */
    private CardTransactionDTO convertTransactionToDTO(CardTransaction transaction) {
        return CardTransactionDTO.builder()
                .cardTxnId(transaction.getCardTxnId())
                .cardId(transaction.getCardId())
                .merchantName(transaction.getMerchantName())
                .merchantCategory(transaction.getMerchantCategory())
                .transactionType(transaction.getTransactionType())
                .amount(transaction.getAmount())
                .currency(transaction.getCurrency())
                .transactionStatus(transaction.getTransactionStatus())
                .authorizationCode(transaction.getAuthorizationCode())
                .merchantCity(transaction.getMerchantCity())
                .merchantCountry(transaction.getMerchantCountry())
                .transactionMode(transaction.getTransactionMode())
                .createdAt(transaction.getCreatedAt())
                .build();
    }

    /**
     * Mask card number
     */
    private String maskCardNumber(String cardNumber) {
        String cleaned = cardNumber.replaceAll("[^0-9]", "");
        if (cleaned.length() == 16) {
            return "**** **** **** " + cleaned.substring(12);
        }
        return "**** **** **** ****";
    }

    /**
     * Format card number: 1234567890123456 -> 1234-5678-9012-3456
     */
    private String formatCardNumber(String cardNumber) {
        return cardNumber.replaceAll("(.{4})", "$1-").substring(0, 19);
    }

    /**
     * Detect card brand from card number
     */
    private String detectCardBrand(String cardNumber) {
        String firstDigit = cardNumber.substring(0, 1);
        String firstTwo = cardNumber.substring(0, 2);

        if (firstDigit.equals("4")) {
            return "VISA";
        } else if (firstTwo.matches("^5[1-5].*")) {
            return "MASTERCARD";
        } else if (firstTwo.equals("60") || firstTwo.equals("65") || firstTwo.equals("81") || firstTwo.equals("82")) {
            return "RUPAY";
        }

        return "UNKNOWN";
    }
}