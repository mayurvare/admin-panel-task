package com.otpauth.controller;

import com.otpauth.dto.ApiResponse;
import com.otpauth.dto.ApproveUserRequest;
import com.otpauth.dto.RejectUserRequest;
import com.otpauth.model.User;
import com.otpauth.security.JwtUtil;
import com.otpauth.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Super Admin Controller
 * Handles admin approval, role assignment, and user management
 * Only accessible by Super Admin
 * 
 * @author Mayur Vare
 */
@RestController
@RequestMapping("/api/super-admin")
public class SuperAdminController {
    
    private final UserService userService;
    private final JwtUtil jwtUtil;
    
    public SuperAdminController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }
    
    /**
     * Get all pending users awaiting approval
     */
    @GetMapping("/pending-users")
    public ResponseEntity<ApiResponse> getPendingUsers(Authentication authentication) {
        try {
            // Get current user from token
            String email = authentication.getName();
            User currentUser = userService.getUserByEmail(email);
            
            // Check if Super Admin
            if (!userService.isSuperAdmin(currentUser.getId())) {
                return ResponseEntity.status(403)
                        .body(ApiResponse.error("Access Denied. Only Super Admin can view pending users."));
            }
            
            List<User> pendingUsers = userService.getPendingUsers();
            
            return ResponseEntity.ok(ApiResponse.success(
                    "Pending users retrieved successfully",
                    pendingUsers
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to get pending users: " + e.getMessage()));
        }
    }
    
    /**
     * Approve user and assign role (ADMIN or JR_ADMIN)
     */
    @PostMapping("/approve-user")
    public ResponseEntity<ApiResponse> approveUser(
            @Valid @RequestBody ApproveUserRequest request,
            Authentication authentication) {
        try {
            // Get current user from token
            String email = authentication.getName();
            User currentUser = userService.getUserByEmail(email);
            
            // Check if Super Admin
            if (!userService.isSuperAdmin(currentUser.getId())) {
                return ResponseEntity.status(403)
                        .body(ApiResponse.error("Access Denied. Only Super Admin can approve users."));
            }
            
            // Approve user with assigned role
            User approvedUser = userService.approveUser(
                    request.getUserEmail(),
                    request.getRole(),
                    currentUser.getId()
            );
            
            return ResponseEntity.ok(ApiResponse.success(
                    "User approved successfully with role: " + request.getRole(),
                    approvedUser
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to approve user: " + e.getMessage()));
        }
    }
    
    /**
     * Reject user registration
     */
    @PostMapping("/reject-user")
    public ResponseEntity<ApiResponse> rejectUser(
            @Valid @RequestBody RejectUserRequest request,
            Authentication authentication) {
        try {
            // Get current user from token
            String email = authentication.getName();
            User currentUser = userService.getUserByEmail(email);
            
            // Check if Super Admin
            if (!userService.isSuperAdmin(currentUser.getId())) {
                return ResponseEntity.status(403)
                        .body(ApiResponse.error("Access Denied. Only Super Admin can reject users."));
            }
            
            User rejectedUser = userService.rejectUser(request.getUserEmail());
            
            return ResponseEntity.ok(ApiResponse.success(
                    "User rejected successfully",
                    rejectedUser
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to reject user: " + e.getMessage()));
        }
    }
    
    /**
     * Get all approved users
     */
    @GetMapping("/all-users")
    public ResponseEntity<ApiResponse> getAllUsers(Authentication authentication) {
        try {
            // Get current user from token
            String email = authentication.getName();
            User currentUser = userService.getUserByEmail(email);
            
            // Check if Super Admin
            if (!userService.isSuperAdmin(currentUser.getId())) {
                return ResponseEntity.status(403)
                        .body(ApiResponse.error("Access Denied. Only Super Admin can view all users."));
            }
            
            // List<User> allUsers = userService.getAllApprovedUsers();
            List<User> allUsers = userService.getAllUsers();

            return ResponseEntity.ok(ApiResponse.success(
                    "All users retrieved successfully",
                    allUsers
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to get users: " + e.getMessage()));
        }
    }
}
