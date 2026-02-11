package com.bank.bank_backend.model.entity.dto;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KYCUpdateRequest {

    private Long docId;
    private String documentName;
    private String documentFatherName;
    private LocalDate documentDob;
    private String documentGender;
    private String documentAddress;
    private String ocrExtractedData;
    private Double ocrConfidenceScore;
}