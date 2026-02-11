package com.bank.bank_backend.model.entity.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginRequest {

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^[6-9][0-9]{9}$", message = "Mobile number must start with 6-9 and be 10 digits")
    private String mobileNumber;

    @NotBlank(message = "MPIN is required")
    @Pattern(regexp = "^[0-9]{6}$", message = "MPIN must be 6 digits")
    private String mpin;

    private String deviceId;
    private String deviceType;
    private String osType;
}
