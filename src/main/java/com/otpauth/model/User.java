package com.otpauth.model;

/**
 * User Model with Role and Status
 * Represents admin users in the system
 * 
 * @author Mayur Vare
 */
public class User {
    private String id;
    private String email;
    private String name;
    private String phone;
    private UserRole role;          // SUPER_ADMIN, ADMIN, JR_ADMIN, PENDING
    private UserStatus status;      // PENDING, APPROVED, REJECTED, SUSPENDED
    private Long createdAt;
    private Long approvedAt;
    private String approvedBy;      // Super Admin ID who approved
    private Boolean verified;
    
    public User() {}
    
    public User(String id, String email, String name, String phone, UserRole role, 
                UserStatus status, Long createdAt, Long approvedAt, String approvedBy, Boolean verified) {
        this.id = id;
        this.email = email;
        this.name = name;
        this.phone = phone;
        this.role = role;
        this.status = status;
        this.createdAt = createdAt;
        this.approvedAt = approvedAt;
        this.approvedBy = approvedBy;
        this.verified = verified;
    }
    
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }
    
    public UserStatus getStatus() { return status; }
    public void setStatus(UserStatus status) { this.status = status; }
    
    public Long getCreatedAt() { return createdAt; }
    public void setCreatedAt(Long createdAt) { this.createdAt = createdAt; }
    
    public Long getApprovedAt() { return approvedAt; }
    public void setApprovedAt(Long approvedAt) { this.approvedAt = approvedAt; }
    
    public String getApprovedBy() { return approvedBy; }
    public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }
    
    public Boolean getVerified() { return verified; }
    public void setVerified(Boolean verified) { this.verified = verified; }
}
