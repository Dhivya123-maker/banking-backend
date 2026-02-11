package com.bank.bank_backend.service;

import com.bank.bank_backend.exception.BusinessException;
import com.bank.bank_backend.model.entity.dto.OTPRequest;
import com.bank.bank_backend.model.entity.dto.OTPVerifyRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Types;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class OTPService {

    private final JdbcTemplate jdbcTemplate;
    private final SMSService smsService;

    /**
     * Generate OTP
     */
    @Transactional
    public Map<String, String> generateOTP(OTPRequest request, String ipAddress) {
        log.info("Generating OTP for mobile: {}, type: {}", request.getMobileNumber(), request.getOtpType());

        String otp = jdbcTemplate.execute((Connection con) -> {
            String sql = "BEGIN ? := PKG_OTP.GENERATE_OTP(?, ?, ?, ?); END;";
            CallableStatement cs = con.prepareCall(sql);

            cs.registerOutParameter(1, Types.VARCHAR);
            cs.setString(2, request.getMobileNumber());
            cs.setNull(3, Types.VARCHAR);
            cs.setString(4, request.getOtpType());
            cs.setString(5, ipAddress);

            cs.execute();
            return cs.getString(1);
        });

        if (otp == null) {
            throw new BusinessException("Failed to generate OTP");
        }

        log.info("OTP generated from database: {}", otp);

        // Send OTP via SMS
        sendOTP(request.getMobileNumber(), otp);

        Map<String, String> result = new HashMap<>();
        result.put("message", "OTP sent successfully");
        result.put("expiresIn", "10 minutes");
//        result.put("otp", otp);

        log.info("OTP generated and sent successfully");
        return result;
    }

    /**
     * Verify OTP
     */
    @Transactional
    public boolean verifyOTP(com.bank.bank_backend.model.entity.dto.OTPVerifyRequest request) {
        log.info("========== OTP VERIFICATION START ==========");
        log.info("Mobile: {}", request.getMobileNumber());
        log.info("OTP: {}", request.getOtp());
        log.info("Type: {}", request.getOtpType());

        Integer result = jdbcTemplate.execute((Connection con) -> {
            String sql = "BEGIN ? := PKG_OTP.VERIFY_OTP(?, ?, ?, ?); END;";
            CallableStatement cs = con.prepareCall(sql);

            cs.registerOutParameter(1, Types.NUMERIC);
            cs.setString(2, request.getMobileNumber());
            cs.setNull(3, Types.VARCHAR);
            cs.setString(4, request.getOtp());
            cs.setString(5, request.getOtpType());

            log.info("Executing SQL: {}", sql);
            log.info("Parameters: mobile={}, email=NULL, otp={}, type={}",
                    request.getMobileNumber(), request.getOtp(), request.getOtpType());

            cs.execute();

            int resultValue = cs.getInt(1);
            log.info("Database returned: {}", resultValue);

            return resultValue;
        });

        boolean isValid = (result != null && result == 1);
        log.info("Final verification result: {}", isValid);
        log.info("========== OTP VERIFICATION END ==========");

        return isValid;
    }

    /**
     * Resend OTP
     */
    @Transactional
    public Map<String, String> resendOTP(OTPRequest request) {
        log.info("Resending OTP for mobile: {}", request.getMobileNumber());

        Map<String, String> result = jdbcTemplate.execute((Connection con) -> {
            String sql = "BEGIN PKG_OTP.RESEND_OTP(?, ?, ?, ?, ?); END;";
            CallableStatement cs = con.prepareCall(sql);

            cs.setString(1, request.getMobileNumber());
            cs.setNull(2, Types.VARCHAR);
            cs.setString(3, request.getOtpType());
            cs.registerOutParameter(4, Types.VARCHAR);
            cs.registerOutParameter(5, Types.VARCHAR);

            cs.execute();

            Map<String, String> resultMap = new HashMap<>();
            resultMap.put("otp", cs.getString(4));
            resultMap.put("result", cs.getString(5));
            return resultMap;
        });

        String resultStatus = result.get("result");
        if (!resultStatus.equals("SUCCESS")) {
            throw new BusinessException(resultStatus);
        }

        String otp = result.get("otp");
        log.info("New OTP for {}: {}", request.getMobileNumber(), otp);

        // Send OTP via SMS
        sendOTP(request.getMobileNumber(), otp);

        Map<String, String> response = new HashMap<>();
        response.put("message", "OTP resent successfully");
//        response.put("otp", otp);

        log.info("OTP resent successfully");
        return response;
    }

    /**
     * Send OTP via SMS - PUBLIC METHOD
     * This is called by AuthService and internally
     */
    public void sendOTP(String mobileNumber, String otp) {
        log.info("Attempting to send OTP via SMS to: {}", mobileNumber);
        try {
            smsService.sendOTP(mobileNumber, otp);
            log.info("SMS sent successfully");
        } catch (Exception e) {
            log.warn("SMS sending failed (expected in dev without Twilio config): {}", e.getMessage());
            log.info("OTP for {}: {}", mobileNumber, otp);
        }
    }

}