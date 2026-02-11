package com.bank.bank_backend.model.entity.dto;


import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VideoKYCRequest {

    @NotNull(message = "User ID is required")
    private Long userId;
}
