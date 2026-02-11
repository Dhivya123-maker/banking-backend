package com.bank.bank_backend.controller;


import com.bank.bank_backend.model.entity.dto.ApiResponse;
import com.bank.bank_backend.model.entity.dto.VideoKYCRequest;
import com.bank.bank_backend.model.entity.VideoKYC;
import com.bank.bank_backend.security.CurrentUser;
import com.bank.bank_backend.service.VideoKYCService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/video-kyc")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*", maxAge = 3600)
public class VideoKYCController {

    private final VideoKYCService videoKYCService;

    /**
     * Create video KYC session
     */
    @PostMapping("/create")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createSession(
            @Valid @RequestBody VideoKYCRequest request,
            @CurrentUser Long currentUserId) {
        log.info("Create video KYC session for user: {}", request.getUserId());

        if (!request.getUserId().equals(currentUserId)) {
            return ResponseEntity.status(403)
                    .body(ApiResponse.error("Access denied", "FORBIDDEN"));
        }

        Map<String, Object> result = videoKYCService.createSession(request);
        return ResponseEntity.ok(ApiResponse.success(result, "Session created successfully"));
    }

    /**
     * Schedule video KYC
     */
    @PostMapping("/sessions/{sessionId}/schedule")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, String>>> scheduleSession(
            @PathVariable String sessionId,
            @RequestBody Map<String, String> request) {
        log.info("Schedule video KYC session: {}", sessionId);

        LocalDateTime scheduledTime = LocalDateTime.parse(request.get("scheduledTime"));
        Map<String, String> result = videoKYCService.scheduleVideoKYC(sessionId, scheduledTime);
        return ResponseEntity.ok(ApiResponse.success(result, "Session scheduled"));
    }

    /**
     * Start video KYC
     */
    @PostMapping("/sessions/{sessionId}/start")
    public ResponseEntity<ApiResponse<Map<String, String>>> startSession(
            @PathVariable String sessionId,
            @RequestBody Map<String, String> request) {
        log.info("Start video KYC session: {}", sessionId);

        String agentId = request.get("agentId");
        String agentName = request.get("agentName");
        Map<String, String> result = videoKYCService.startVideoKYC(sessionId, agentId, agentName);
        return ResponseEntity.ok(ApiResponse.success(result, "Session started"));
    }

    /**
     * Upload video
     */
    @PostMapping("/sessions/{sessionId}/upload")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, String>>> uploadVideo(
            @PathVariable String sessionId,
            @RequestBody Map<String, Object> request) {
        log.info("Upload video for session: {}", sessionId);

        String videoUrl = (String) request.get("videoUrl");
        Double duration = ((Number) request.get("duration")).doubleValue();
        Map<String, String> result = videoKYCService.uploadVideo(sessionId, videoUrl, duration);
        return ResponseEntity.ok(ApiResponse.success(result, "Video uploaded"));
    }

    /**
     * Approve video KYC
     */
    @PostMapping("/sessions/{sessionId}/approve")
    public ResponseEntity<ApiResponse<Map<String, String>>> approveSession(
            @PathVariable String sessionId,
            @RequestBody Map<String, String> request) {
        log.info("Approve video KYC session: {}", sessionId);

        String remarks = request.get("remarks");
        Map<String, String> result = videoKYCService.approveVideoKYC(sessionId, remarks);
        return ResponseEntity.ok(ApiResponse.success(result, "Session approved"));
    }

    /**
     * Get session details
     */
    @GetMapping("/sessions/{sessionId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<VideoKYC>> getSessionDetails(@PathVariable String sessionId) {
        log.info("Get video KYC session: {}", sessionId);

        VideoKYC session = videoKYCService.getSessionDetails(sessionId);
        return ResponseEntity.ok(ApiResponse.success(session, "Session retrieved"));
    }

    /**
     * Get user video KYC history
     */
    @GetMapping("/users/{userId}/history")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<VideoKYC>>> getUserHistory(
            @PathVariable Long userId,
            @CurrentUser Long currentUserId) {
        log.info("Get video KYC history for user: {}", userId);

        if (!userId.equals(currentUserId)) {
            return ResponseEntity.status(403)
                    .body(ApiResponse.error("Access denied", "FORBIDDEN"));
        }

        List<VideoKYC> history = videoKYCService.getUserVideoKYC(userId);
        return ResponseEntity.ok(ApiResponse.success(history, "History retrieved"));
    }
}