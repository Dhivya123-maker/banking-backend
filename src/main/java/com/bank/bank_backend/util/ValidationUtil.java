package com.bank.bank_backend.util;


import java.util.regex.Pattern;

public class ValidationUtil {

    private static final Pattern MOBILE_PATTERN = Pattern.compile("^[6-9][0-9]{9}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Z|a-z]{2,}$"
    );
    private static final Pattern MPIN_PATTERN = Pattern.compile("^[0-9]{6}$");
    private static final Pattern PINCODE_PATTERN = Pattern.compile("^[0-9]{6}$");

    public static boolean isValidMobile(String mobile) {
        return mobile != null && MOBILE_PATTERN.matcher(mobile).matches();
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    public static boolean isValidMPIN(String mpin) {
        return mpin != null && MPIN_PATTERN.matcher(mpin).matches();
    }

    public static boolean isValidPincode(String pincode) {
        return pincode != null && PINCODE_PATTERN.matcher(pincode).matches();
    }
}