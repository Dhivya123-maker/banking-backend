package com.bank.bank_backend.service;


import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SMSService {

    @Value("${twilio.account-sid}")
    private String accountSid;

    @Value("${twilio.auth-token}")
    private String authToken;

    @Value("${twilio.phone-number}")
    private String fromPhoneNumber;

    private boolean initialized = false;

    private void initialize() {
        if (!initialized) {
            Twilio.init(accountSid, authToken);
            initialized = true;
        }
    }

    /**
     * Send OTP via SMS
     */
    public void sendOTP(String mobileNumber, String otp) {
        try {
            initialize();

            String messageBody = String.format(
                    "Your OTP for Bank App is: %s. Valid for 10 minutes. Do not share with anyone.",
                    otp
            );

            Message message = Message.creator(
                    new PhoneNumber("+91" + mobileNumber),
                    new PhoneNumber(fromPhoneNumber),
                    messageBody
            ).create();

            log.info("SMS sent successfully. SID: {}", message.getSid());

        } catch (Exception e) {
            log.error("Failed to send SMS: {}", e.getMessage());
            // In development, just log the OTP
            log.info("OTP for {}: {}", mobileNumber, otp);
        }
    }

    /**
     * Send custom SMS
     */
    public void sendSMS(String mobileNumber, String messageBody) {
        try {
            initialize();

            Message message = Message.creator(
                    new PhoneNumber("+91" + mobileNumber),
                    new PhoneNumber(fromPhoneNumber),
                    messageBody
            ).create();

            log.info("SMS sent successfully. SID: {}", message.getSid());

        } catch (Exception e) {
            log.error("Failed to send SMS: {}", e.getMessage());
        }
    }
}