package com.bank.bank_backend.service;


import com.bank.bank_backend.exception.BusinessException;
import com.bank.bank_backend.model.entity.dto.VideoKYCRequest;
import com.bank.bank_backend.model.entity.VideoKYC;
import com.bank.bank_backend.repository.VideoKYCRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.CallableStatement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class VideoKYCService {

    private final JdbcTemplate jdbcTemplate;
    private final VideoKYCRepository videoKYCRepository;

    /**
     * Create video KYC session
     */
    @Transactional
    public Map<String, Object> createSession(VideoKYCRequest request) {
        log.info("Creating video KYC session for user: {}", request.getUserId());

        Map<String, Object> result = jdbcTemplate.execute(
                con -> {
                    CallableStatement cs = con.prepareCall(
                            "{CALL PKG_VIDEO_KYC.CREATE_SESSION(?, ?, ?)}"
                    );
                    cs.setLong(1, request.getUserId());
                    cs.registerOutParameter(2, Types.VARCHAR); // p_session_id
                    cs.registerOutParameter(3, Types.VARCHAR); // p_result
                    return cs;
                },
                (CallableStatement cs) -> {
                    cs.execute();
                    Map<String, Object> resultMap = new HashMap<>();
                    resultMap.put("sessionId", cs.getString(2));
                    resultMap.put("result", cs.getString(3));
                    return resultMap;
                }
        );

        String resultStatus = (String) result.get("result");
        if (!resultStatus.equals("SUCCESS")) {
            throw new BusinessException(resultStatus);
        }

        String sessionId = (String) result.get("sessionId");

        Map<String, Object> response = new HashMap<>();
        response.put("sessionId", sessionId);
        response.put("message", "Video KYC session created successfully");

        log.info("Video KYC session created: {}", sessionId);
        return response;
    }

    /**
     * Schedule video KYC
     */
    @Transactional
    public Map<String, String> scheduleVideoKYC(String sessionId, LocalDateTime scheduledTime) {
        log.info("Scheduling video KYC for session: {}", sessionId);

        String result = jdbcTemplate.execute(
                con -> {
                    CallableStatement cs = con.prepareCall(
                            "{CALL PKG_VIDEO_KYC.SCHEDULE_VIDEO_KYC(?, ?, ?)}"
                    );
                    cs.setString(1, sessionId);
                    cs.setTimestamp(2, java.sql.Timestamp.valueOf(scheduledTime));
                    cs.registerOutParameter(3, Types.VARCHAR);
                    return cs;
                },
                (CallableStatement cs) -> {
                    cs.execute();
                    return cs.getString(3);
                }
        );

        if (!result.equals("SUCCESS")) {
            throw new BusinessException(result);
        }

        Map<String, String> response = new HashMap<>();
        response.put("message", "Video KYC scheduled successfully");

        log.info("Video KYC scheduled successfully");
        return response;
    }

    /**
     * Start video KYC
     */
    @Transactional
    public Map<String, String> startVideoKYC(String sessionId, String agentId, String agentName) {
        log.info("Starting video KYC session: {}", sessionId);

        String result = jdbcTemplate.execute(
                con -> {
                    CallableStatement cs = con.prepareCall(
                            "{CALL PKG_VIDEO_KYC.START_VIDEO_KYC(?, ?, ?, ?)}"
                    );
                    cs.setString(1, sessionId);
                    cs.setString(2, agentId);
                    cs.setString(3, agentName);
                    cs.registerOutParameter(4, Types.VARCHAR);
                    return cs;
                },
                (CallableStatement cs) -> {
                    cs.execute();
                    return cs.getString(4);
                }
        );

        if (!result.equals("SUCCESS")) {
            throw new BusinessException(result);
        }

        Map<String, String> response = new HashMap<>();
        response.put("message", "Video KYC started successfully");

        log.info("Video KYC started successfully");
        return response;
    }

    /**
     * Upload video
     */
    @Transactional
    public Map<String, String> uploadVideo(String sessionId, String videoUrl, Double duration) {
        log.info("Uploading video for session: {}", sessionId);

        String result = jdbcTemplate.execute(
                con -> {
                    CallableStatement cs = con.prepareCall(
                            "{CALL PKG_VIDEO_KYC.UPLOAD_VIDEO(?, ?, ?, ?)}"
                    );
                    cs.setString(1, sessionId);
                    cs.setString(2, videoUrl);
                    cs.setDouble(3, duration);
                    cs.registerOutParameter(4, Types.VARCHAR);
                    return cs;
                },
                (CallableStatement cs) -> {
                    cs.execute();
                    return cs.getString(4);
                }
        );

        if (!result.equals("SUCCESS")) {
            throw new BusinessException(result);
        }

        Map<String, String> response = new HashMap<>();
        response.put("message", "Video uploaded successfully");

        log.info("Video uploaded successfully");
        return response;
    }

    /**
     * Approve video KYC
     */
    @Transactional
    public Map<String, String> approveVideoKYC(String sessionId, String remarks) {
        log.info("Approving video KYC session: {}", sessionId);

        String result = jdbcTemplate.execute(
                con -> {
                    CallableStatement cs = con.prepareCall(
                            "{CALL PKG_VIDEO_KYC.APPROVE_VIDEO_KYC(?, ?, ?)}"
                    );
                    cs.setString(1, sessionId);
                    cs.setString(2, remarks);
                    cs.registerOutParameter(3, Types.VARCHAR);
                    return cs;
                },
                (CallableStatement cs) -> {
                    cs.execute();
                    return cs.getString(3);
                }
        );

        if (!result.equals("SUCCESS")) {
            throw new BusinessException(result);
        }

        Map<String, String> response = new HashMap<>();
        response.put("message", "Video KYC approved successfully");

        log.info("Video KYC approved successfully");
        return response;
    }

    /**
     * Get session details
     */
    public VideoKYC getSessionDetails(String sessionId) {
        return videoKYCRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new BusinessException("Video KYC session not found"));
    }

    /**
     * Get user video KYC history
     */
    public List<VideoKYC> getUserVideoKYC(Long userId) {
        return videoKYCRepository.findByUserId(userId);
    }
}