package com.otpauth.model;

/**
 * User Role Enum
 * Defines different admin roles in the system
 * 
 * @author Mayur Vare
 */
public enum UserRole {
    SUPER_ADMIN,    // Full access, can approve and assign roles
    ADMIN,          // Standard admin access
    JR_ADMIN,       // Junior admin with limited access
    PENDING         // Default role for new registrations
}
