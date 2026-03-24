package com.otpauth.model;

/**
 * User Status Enum
 * Defines approval status of admin users
 * 
 * @author Mayur Vare
 */
public enum UserStatus {
    PENDING,        // Awaiting Super Admin approval
    APPROVED,       // Approved by Super Admin, can login
    REJECTED,       // Rejected by Super Admin
    SUSPENDED       // Temporarily suspended
}
