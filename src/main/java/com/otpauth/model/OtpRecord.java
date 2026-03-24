package com.otpauth.model;

public class OtpRecord {
    private String email;
    private String otp;
    private Long expiresAt;
    private Integer attempts;
    
    public OtpRecord() {}
    
    public OtpRecord(String email, String otp, Long expiresAt, Integer attempts) {
        this.email = email;
        this.otp = otp;
        this.expiresAt = expiresAt;
        this.attempts = attempts;
    }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getOtp() { return otp; }
    public void setOtp(String otp) { this.otp = otp; }
    
    public Long getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Long expiresAt) { this.expiresAt = expiresAt; }
    
    public Integer getAttempts() { return attempts; }
    public void setAttempts(Integer attempts) { this.attempts = attempts; }
}
