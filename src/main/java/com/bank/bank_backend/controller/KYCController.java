package com.bank.bank_backend.controller;

import com.bank.bank_backend.model.entity.dto.ApiResponse;
import com.bank.bank_backend.model.entity.dto.KYCUploadRequest;
import com.bank.bank_backend.model.entity.dto.KYCUpdateRequest;
import com.bank.bank_backend.model.entity.KYCDocument;
import com.bank.bank_backend.security.CurrentUser;
import com.bank.bank_backend.service.KYCService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/kyc")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*", maxAge = 3600)
public class KYCController {

    private final KYCService kycService;

    /**
     * Upload KYC document
     */
    @PostMapping("/upload")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> uploadDocument(
            @Valid @RequestBody KYCUploadRequest request,
            @CurrentUser Long currentUserId) {
        log.info("Upload KYC document for user: {}", request.getUserId());

        if (!request.getUserId().equals(currentUserId)) {
            return ResponseEntity.status(403)
                    .body(ApiResponse.error("Access denied", "FORBIDDEN"));
        }

        Map<String, Object> result = kycService.uploadDocument(request);
        return ResponseEntity.ok(ApiResponse.success(result, "Document uploaded successfully"));
    }

    /**
     * Update document details (OCR data)
     */
    @PutMapping("/documents/{docId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, String>>> updateDocument(
            @PathVariable Long docId,
            @Valid @RequestBody KYCUpdateRequest request) {
        log.info("Update document details: {}", docId);

        request.setDocId(docId);
        Map<String, String> result = kycService.updateDocumentDetails(request);
        return ResponseEntity.ok(ApiResponse.success(result, "Document updated successfully"));
    }

    /**
     * Get user documents
     */
    @GetMapping("/users/{userId}/documents")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<KYCDocument>>> getUserDocuments(
            @PathVariable Long userId,
            @CurrentUser Long currentUserId) {
        log.info("Get documents for user: {}", userId);

        if (!userId.equals(currentUserId)) {
            return ResponseEntity.status(403)
                    .body(ApiResponse.error("Access denied", "FORBIDDEN"));
        }

        List<KYCDocument> documents = kycService.getUserDocuments(userId);
        return ResponseEntity.ok(ApiResponse.success(documents, "Documents retrieved"));
    }

    /**
     * Get document by ID
     */
    @GetMapping("/documents/{docId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<KYCDocument>> getDocument(@PathVariable Long docId) {
        log.info("Get document: {}", docId);

        KYCDocument document = kycService.getDocumentById(docId);
        return ResponseEntity.ok(ApiResponse.success(document, "Document retrieved"));
    }

    /**
     * Complete KYC (after all documents verified)
     */
    @PostMapping("/users/{userId}/complete")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, String>>> completeKYC(
            @PathVariable Long userId,
            @CurrentUser Long currentUserId) {
        log.info("Complete KYC for user: {}", userId);

        if (!userId.equals(currentUserId)) {
            return ResponseEntity.status(403)
                    .body(ApiResponse.error("Access denied", "FORBIDDEN"));
        }

        Map<String, String> result = kycService.completeKYC(userId);
        return ResponseEntity.ok(ApiResponse.success(result, "KYC completed successfully"));
    }
}
