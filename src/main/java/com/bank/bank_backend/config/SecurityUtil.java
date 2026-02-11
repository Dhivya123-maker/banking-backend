package com.bank.bank_backend.config;

import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;
import java.util.Random;

@Component
public class SecurityUtil {

    /**
     * Generate salt matching Oracle PKG_SECURITY.GENERATE_SALT
     * Returns timestamp + random numbers, hex-encoded, padded to 256 chars
     */
    public String generateSalt() {
        // Timestamp: YYYYMMDDHHmmssSSS
        String timestamp = String.format("%tY%<tm%<td%<tH%<tM%<tS%<tL", System.currentTimeMillis());

        // Random numbers (4 x 9-digit numbers)
        Random random = new Random();
        String randomPart = String.format("%09d%09d%09d%09d",
                random.nextInt(900000000) + 100000000,
                random.nextInt(900000000) + 100000000,
                random.nextInt(900000000) + 100000000,
                random.nextInt(900000000) + 100000000
        );

        // Combine and convert to hex
        String combined = timestamp + randomPart;
        String hex = stringToHex(combined);

        // Pad to 256 characters with '0'
        return padRight(hex, 256, '0');
    }

    /**
     * Hash MPIN matching Oracle PKG_SECURITY.HASH_MPIN
     * Simply hex-encodes MPIN+Salt, padded to 256 chars
     */
    public String hashMpin(String mpin, String salt) {
        // Combine MPIN and salt
        String combined = mpin + salt;

        // Convert to hex
        String hex = stringToHex(combined);

        // Ensure exactly 256 characters (truncate if longer, pad if shorter)
        if (hex.length() > 256) {
            hex = hex.substring(0, 256);
        } else if (hex.length() < 256) {
            hex = padRight(hex, 256, '0');
        }

        return hex;
    }

    /**
     * Verify MPIN by comparing hashed values
     */
    public boolean verifyMPIN(String inputMpin, String storedHash, String salt) {
        try {
            String hashedInput = hashMpin(inputMpin, salt);
            return hashedInput.equals(storedHash);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Convert string to HEX (matching Oracle RAWTOHEX(UTL_RAW.CAST_TO_RAW()))
     */
    private String stringToHex(String input) {
        byte[] bytes = input.getBytes(StandardCharsets.UTF_8);
        StringBuilder hex = new StringBuilder();
        for (byte b : bytes) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }

    /**
     * Pad string to right with character (matching Oracle RPAD)
     */
    private String padRight(String str, int length, char padChar) {
        if (str.length() >= length) {
            return str;
        }
        StringBuilder sb = new StringBuilder(str);
        while (sb.length() < length) {
            sb.append(padChar);
        }
        return sb.toString();
    }

    public String generateCustomerId() {
        return "CUST" + System.currentTimeMillis();
    }

    public String generateResetToken() {
        String timestamp = String.format("%tY%<tm%<td%<tH%<tM%<tS", System.currentTimeMillis());
        Random random = new Random();
        String randomPart = String.format("%09d%09d",
                random.nextInt(900000000) + 100000000,
                random.nextInt(900000000) + 100000000
        );
        String hex = stringToHex(timestamp + randomPart);
        return padRight(hex, 256, '0');
    }

    public String generateSessionId() {
        String timestamp = String.format("%tY%<tm%<td%<tH%<tM%<tS", System.currentTimeMillis());
        Random random = new Random();
        String hex = stringToHex(timestamp + String.format("%09d", random.nextInt(900000000) + 100000000));
        return hex;
    }

    public String generateOTP() {
        return String.format("%06d", 100000 + new Random().nextInt(900000));
    }
}