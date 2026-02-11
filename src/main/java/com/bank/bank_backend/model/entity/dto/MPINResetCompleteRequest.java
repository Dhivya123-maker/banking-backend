package com.bank.bank_backend.model.entity.dto;


import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MPINResetCompleteRequest {

    @NotBlank(message = "Reset token is required")
    private String resetToken;

    @NotBlank(message = "OTP is required")
    @Pattern(regexp = "^[0-9]{6}$", message = "OTP must be 6 digits")
    private String otp;

    @NotBlank(message = "New MPIN is required")
    @Pattern(regexp = "^[0-9]{6}$", message = "MPIN must be 6 digits")
    private String newMpin;
}