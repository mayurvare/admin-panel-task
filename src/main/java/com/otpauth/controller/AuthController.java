package com.otpauth.controller;

import com.otpauth.dto.*;
import com.otpauth.model.User;
import com.otpauth.model.UserStatus;
import com.otpauth.security.JwtUtil;
import com.otpauth.service.OtpService;
import com.otpauth.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication Controller with Role-based Access
 * Handles registration, OTP verification, and login with approval check
 * 
 * @author Mayur Vare
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    private final OtpService otpService;
    private final UserService userService;
    private final JwtUtil jwtUtil;
    
    public AuthController(OtpService otpService, UserService userService, JwtUtil jwtUtil) {
        this.otpService = otpService;
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }
    
    /**
     * Register new admin user
     * Status will be PENDING, awaiting Super Admin approval
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@Valid @RequestBody RegisterRequest request) {
        try {
            User existingUser = userService.getUserByEmail(request.getEmail());
            if (existingUser != null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Email already registered"));
            }
            
            // Create user with PENDING status
            User user = userService.createUser(
                    request.getEmail(),
                    request.getName(),
                    request.getPhone()
            );
            
            // Send OTP for email verification
            otpService.generateAndSendOtp(request.getEmail());
            
            return ResponseEntity.ok(ApiResponse.success(
                    "Registration successful. OTP sent to your email. Your account is pending Super Admin approval.",
                    user
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Registration failed: " + e.getMessage()));
        }
    }
    
    /**
     * Send OTP to existing user
     */
    @PostMapping("/send-otp")
    public ResponseEntity<ApiResponse> sendOtp(@Valid @RequestBody SendOtpRequest request) {
        try {
            User user = userService.getUserByEmail(request.getEmail());
            if (user == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("User not found. Please register first."));
            }
            
            otpService.generateAndSendOtp(request.getEmail());
            
            return ResponseEntity.ok(ApiResponse.success("OTP sent to your email"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to send OTP: " + e.getMessage()));
        }
    }
    
    /**
     * Verify OTP and login
     * Checks if user is approved before allowing login
     */
    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        try {
            boolean isValid = otpService.verifyOtp(request.getEmail(), request.getOtp());
            
            if (!isValid) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Invalid or expired OTP"));
            }
            
            User user = userService.getUserByEmail(request.getEmail());
            if (user == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("User not found"));
            }
            
            // Check if user can login (approved status)
            if (!userService.canLogin(user)) {
                // Check specific status
                if (user.getStatus() == UserStatus.PENDING) {
                    return ResponseEntity.status(403)
                            .body(ApiResponse.error("Access Denied. Your account is awaiting Super Admin approval."));
                } else if (user.getStatus() == UserStatus.REJECTED) {
                    return ResponseEntity.status(403)
                            .body(ApiResponse.error("Access Denied. Your account has been rejected. Contact Super Admin."));
                } else if (user.getStatus() == UserStatus.SUSPENDED) {
                    return ResponseEntity.status(403)
                            .body(ApiResponse.error("Access Denied. Your account has been suspended. Contact Super Admin."));
                } else {
                    return ResponseEntity.status(403)
                            .body(ApiResponse.error("Access Denied. Contact Super Admin."));
                }
            }
            
            // Generate JWT token with role
            String token = jwtUtil.generateToken(user.getEmail(), user.getId(), user.getRole().name());
            AuthResponse authResponse = new AuthResponse(token, user);
            
            return ResponseEntity.ok(ApiResponse.success(
                    "Login successful",
                    authResponse
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Verification failed: " + e.getMessage()));
        }
    }
}
