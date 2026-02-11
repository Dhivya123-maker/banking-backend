package com.bank.bank_backend.model.entity.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BiometricLoginRequest {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotBlank(message = "Biometric signature is required")
    private String biometricSignature;

    private String deviceId;
    private String deviceType;
    private String osType;
}