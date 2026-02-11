package com.bank.bank_backend.util;


public class Constants {

    // OTP Types
    public static final String OTP_TYPE_REGISTRATION = "REGISTRATION";
    public static final String OTP_TYPE_LOGIN = "LOGIN";
    public static final String OTP_TYPE_FORGOT_MPIN = "FORGOT_MPIN";
    public static final String OTP_TYPE_TRANSACTION = "TRANSACTION";
    public static final String OTP_TYPE_KYC = "KYC_VERIFICATION";

    // Account Status
    public static final String ACCOUNT_STATUS_PENDING = "PENDING";
    public static final String ACCOUNT_STATUS_ACTIVE = "ACTIVE";
    public static final String ACCOUNT_STATUS_BLOCKED = "BLOCKED";
    public static final String ACCOUNT_STATUS_SUSPENDED = "SUSPENDED";

    // KYC Status
    public static final String KYC_STATUS_NOT_STARTED = "NOT_STARTED";
    public static final String KYC_STATUS_IN_PROGRESS = "IN_PROGRESS";
    public static final String KYC_STATUS_COMPLETED = "COMPLETED";
    public static final String KYC_STATUS_REJECTED = "REJECTED";

    // Document Types
    public static final String DOC_TYPE_AADHAR = "AADHAR";
    public static final String DOC_TYPE_PAN = "PAN";
    public static final String DOC_TYPE_PASSPORT = "PASSPORT";
    public static final String DOC_TYPE_DRIVING_LICENSE = "DRIVING_LICENSE";

    // Verification Status
    public static final String VERIFICATION_PENDING = "PENDING";
    public static final String VERIFICATION_IN_PROGRESS = "IN_PROGRESS";
    public static final String VERIFICATION_VERIFIED = "VERIFIED";
    public static final String VERIFICATION_REJECTED = "REJECTED";

    // Account Types
    public static final String ACCOUNT_TYPE_SAVINGS = "SAVINGS";
    public static final String ACCOUNT_TYPE_CURRENT = "CURRENT";
    public static final String ACCOUNT_TYPE_SALARY = "SALARY";
}