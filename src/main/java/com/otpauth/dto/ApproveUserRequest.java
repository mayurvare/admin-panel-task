package com.otpauth.dto;

import com.otpauth.model.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for approving users and assigning roles
 * Used by Super Admin
 * 
 * @author Mayur Vare
 */
public class ApproveUserRequest {
    @NotBlank(message = "User email is required")
    @Email(message = "Invalid email format")
    private String userEmail;
    
    @NotNull(message = "Role is required")
    private UserRole role;  // ADMIN or JR_ADMIN
    
    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }
    
    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }
}
