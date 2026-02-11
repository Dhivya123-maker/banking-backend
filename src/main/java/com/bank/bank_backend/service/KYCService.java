package com.bank.bank_backend.service;


import com.bank.bank_backend.exception.BusinessException;
import com.bank.bank_backend.model.entity.dto.KYCUploadRequest;
import com.bank.bank_backend.model.entity.dto.KYCUpdateRequest;
import com.bank.bank_backend.model.entity.KYCDocument;
import com.bank.bank_backend.repository.KYCRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class KYCService {

    private final JdbcTemplate jdbcTemplate;
    private final KYCRepository kycRepository;

    /**
     * Upload KYC document
     */
    @Transactional
    public Map<String, Object> uploadDocument(KYCUploadRequest request) {
        log.info("Uploading KYC document for user: {}, type: {}",
                request.getUserId(), request.getDocumentType());

        Map<String, Object> result = jdbcTemplate.execute(
                con -> {
                    CallableStatement cs = con.prepareCall(
                            "{CALL PKG_KYC.UPLOAD_DOCUMENT(?, ?, ?, ?, ?, ?, ?)}"
                    );
                    cs.setLong(1, request.getUserId());
                    cs.setString(2, request.getDocumentType());
                    cs.setString(3, request.getDocumentNumber());
                    cs.setString(4, request.getDocumentFrontImage());
                    cs.setString(5, request.getDocumentBackImage());
                    cs.registerOutParameter(6, Types.NUMERIC); // p_doc_id
                    cs.registerOutParameter(7, Types.VARCHAR); // p_result
                    return cs;
                },
                (CallableStatement cs) -> {
                    cs.execute();
                    Map<String, Object> resultMap = new HashMap<>();
                    resultMap.put("docId", cs.getLong(6));
                    resultMap.put("result", cs.getString(7));
                    return resultMap;
                }
        );

        String resultStatus = (String) result.get("result");
        if (!resultStatus.equals("SUCCESS")) {
            throw new BusinessException(resultStatus);
        }

        Long docId = (Long) result.get("docId");

        Map<String, Object> response = new HashMap<>();
        response.put("docId", docId);
        response.put("message", "Document uploaded successfully");

        log.info("Document uploaded successfully with ID: {}", docId);
        return response;
    }

    /**
     * Update document details (from OCR)
     */
    @Transactional
    public Map<String, String> updateDocumentDetails(KYCUpdateRequest request) {
        log.info("Updating document details for doc ID: {}", request.getDocId());

        String result = jdbcTemplate.execute(
                con -> {
                    CallableStatement cs = con.prepareCall(
                            "{CALL PKG_KYC.UPDATE_DOCUMENT_DETAILS(?, ?, ?, ?, ?, ?, ?, ?, ?)}"
                    );
                    cs.setLong(1, request.getDocId());
                    cs.setString(2, request.getDocumentName());
                    cs.setString(3, request.getDocumentFatherName());
                    cs.setDate(4, request.getDocumentDob() != null ?
                            java.sql.Date.valueOf(request.getDocumentDob()) : null);
                    cs.setString(5, request.getDocumentGender());
                    cs.setString(6, request.getDocumentAddress());
                    cs.setString(7, request.getOcrExtractedData());
                    cs.setDouble(8, request.getOcrConfidenceScore() != null ?
                            request.getOcrConfidenceScore() : 0.0);
                    cs.registerOutParameter(9, Types.VARCHAR);
                    return cs;
                },
                (CallableStatement cs) -> {
                    cs.execute();
                    return cs.getString(9);
                }
        );

        if (!result.equals("SUCCESS")) {
            throw new BusinessException(result);
        }

        Map<String, String> response = new HashMap<>();
        response.put("message", "Document details updated successfully");

        log.info("Document details updated successfully");
        return response;
    }

    /**
     * Get user documents
     */
    public List<KYCDocument> getUserDocuments(Long userId) {
        return kycRepository.findByUserId(userId);
    }

    /**
     * Get document by ID
     */
    public KYCDocument getDocumentById(Long docId) {
        return kycRepository.findById(docId)
                .orElseThrow(() -> new BusinessException("Document not found"));
    }

    /**
     * Verify document
     */
    @Transactional
    public Map<String, String> verifyDocument(Long docId, Double faceMatchScore,
                                              String livenessCheck, String verifiedBy) {
        log.info("Verifying document: {}", docId);

        String result = jdbcTemplate.execute(
                con -> {
                    CallableStatement cs = con.prepareCall(
                            "{CALL PKG_KYC.VERIFY_DOCUMENT(?, ?, ?, ?, ?)}"
                    );
                    cs.setLong(1, docId);
                    cs.setDouble(2, faceMatchScore);
                    cs.setString(3, livenessCheck);
                    cs.setString(4, verifiedBy);
                    cs.registerOutParameter(5, Types.VARCHAR);
                    return cs;
                },
                (CallableStatement cs) -> {
                    cs.execute();
                    return cs.getString(5);
                }
        );

        if (!result.equals("SUCCESS")) {
            throw new BusinessException(result);
        }

        Map<String, String> response = new HashMap<>();
        response.put("message", "Document verified successfully");

        log.info("Document verified successfully");
        return response;
    }

    /**
     * Complete KYC
     */
    @Transactional
    public Map<String, String> completeKYC(Long userId) {
        log.info("Completing KYC for user: {}", userId);

        String result = jdbcTemplate.execute(
                con -> {
                    CallableStatement cs = con.prepareCall(
                            "{CALL PKG_KYC.COMPLETE_KYC(?, ?)}"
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
        response.put("message", "KYC completed successfully. Your account is now active.");

        log.info("KYC completed successfully for user: {}", userId);
        return response;
    }
}