package com.bank.bank_backend.model.entity;


import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "KYC_DOCUMENTS")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KYCDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "DOC_ID")
    private Long docId;

    @Column(name = "USER_ID", nullable = false)
    private Long userId;

    @Column(name = "DOCUMENT_TYPE", nullable = false, length = 50)
    private String documentType;

    @Column(name = "DOCUMENT_NUMBER", nullable = false, length = 50)
    private String documentNumber;

    @Column(name = "DOCUMENT_NAME", length = 100)
    private String documentName;

    @Column(name = "DOCUMENT_FATHER_NAME", length = 100)
    private String documentFatherName;

    @Column(name = "DOCUMENT_DOB")
    private LocalDate documentDob;

    @Column(name = "DOCUMENT_GENDER", length = 1)
    private String documentGender;

    @Column(name = "DOCUMENT_ADDRESS")
    @Lob
    private String documentAddress;

    @Column(name = "DOCUMENT_FRONT_IMAGE")
    @Lob
    private String documentFrontImage;

    @Column(name = "DOCUMENT_BACK_IMAGE")
    @Lob
    private String documentBackImage;

    @Column(name = "DOCUMENT_FRONT_PATH", length = 500)
    private String documentFrontPath;

    @Column(name = "DOCUMENT_BACK_PATH", length = 500)
    private String documentBackPath;

    @Column(name = "OCR_EXTRACTED_DATA")
    @Lob
    private String ocrExtractedData;

    @Column(name = "OCR_CONFIDENCE_SCORE", precision = 5, scale = 2)
    private BigDecimal ocrConfidenceScore;

    @Column(name = "FACE_IMAGE")
    @Lob
    private String faceImage;

    @Column(name = "FACE_MATCH_SCORE", precision = 5, scale = 2)
    private BigDecimal faceMatchScore;

    @Column(name = "LIVENESS_CHECK", length = 1)
    private String livenessCheck = "P";

    @Column(name = "VERIFICATION_STATUS", length = 20)
    private String verificationStatus = "PENDING";

    @Column(name = "VERIFIED_BY", length = 50)
    private String verifiedBy;

    @Column(name = "VERIFIED_AT")
    private LocalDateTime verifiedAt;

    @Column(name = "REJECTION_REASON", length = 500)
    private String rejectionReason;

    @Column(name = "UPLOADED_AT")
    private LocalDateTime uploadedAt;

    @Column(name = "UPDATED_AT")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        uploadedAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
