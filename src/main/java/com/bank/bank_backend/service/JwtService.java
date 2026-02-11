package com.bank.bank_backend.service;


import com.bank.bank_backend.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtTokenProvider jwtTokenProvider;

    public String generateToken(Long userId, String mobileNumber) {
        return jwtTokenProvider.generateToken(userId, mobileNumber);
    }

    public String generateRefreshToken(Long userId) {
        return jwtTokenProvider.generateRefreshToken(userId);
    }

    public Long getUserIdFromToken(String token) {
        return jwtTokenProvider.getUserIdFromToken(token);
    }

    public boolean validateToken(String token) {
        return jwtTokenProvider.validateToken(token);
    }
}