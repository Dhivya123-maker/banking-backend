package com.bank.bank_backend.model.entity.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KYCUploadRequest {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotBlank(message = "Document type is required")
    private String documentType;

    @NotBlank(message = "Document number is required")
    private String documentNumber;

    @NotBlank(message = "Front image is required")
    private String documentFrontImage; // Base64 encoded

    private String documentBackImage; // Base64 encoded (optional for some docs)
}
