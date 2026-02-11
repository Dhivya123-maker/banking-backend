package com.bank.bank_backend.security;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class RateLimitFilter extends OncePerRequestFilter {

    // Store buckets per IP address
    private final Map<String, Bucket> cache = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String ip = getClientIP(request);
        String endpoint = request.getRequestURI();

        // Different limits for different endpoints
        Bucket bucket = resolveBucket(ip, endpoint);

        if (bucket.tryConsume(1)) {
            filterChain.doFilter(request, response);
        } else {
            log.warn("Rate limit exceeded for IP: {} on endpoint: {}", ip, endpoint);
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"success\":false,\"message\":\"Too many requests. Please try again later.\",\"errorCode\":\"RATE_LIMIT_EXCEEDED\"}"
            );
        }
    }

    private Bucket resolveBucket(String ip, String endpoint) {
        String key = ip + ":" + endpoint;
        return cache.computeIfAbsent(key, k -> createBucket(endpoint));
    }

    private Bucket createBucket(String endpoint) {
        Bandwidth limit;

        // Stricter limits for sensitive endpoints
        if (endpoint.contains("/auth/login") || endpoint.contains("/auth/verify-otp")) {
            // 5 attempts per minute for login/OTP
            limit = Bandwidth.classic(5, Refill.intervally(5, Duration.ofMinutes(1)));
        } else if (endpoint.contains("/auth/send-otp") || endpoint.contains("/auth/forgot-mpin")) {
            // 3 OTP requests per 5 minutes
            limit = Bandwidth.classic(3, Refill.intervally(3, Duration.ofMinutes(5)));
        } else {
            // 100 requests per minute for other endpoints
            limit = Bandwidth.classic(100, Refill.intervally(100, Duration.ofMinutes(1)));
        }

        return Bucket.builder()
                .addLimit(limit)
                .build();
    }

    private String getClientIP(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0];
    }
}