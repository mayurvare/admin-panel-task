package com.otpauth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for rejecting user registration
 * Used by Super Admin
 * 
 * @author Mayur Vare
 */
public class RejectUserRequest {
    @NotBlank(message = "User email is required")
    @Email(message = "Invalid email format")
    private String userEmail;
    
    private String reason;  // Optional rejection reason
    
    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }
    
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
