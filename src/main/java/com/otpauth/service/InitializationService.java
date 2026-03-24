package com.otpauth.service;

import com.otpauth.model.User;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Initialization Service
 * Creates Super Admin on application startup if not exists
 * 
 * @author Mayur Vare
 */
@Service
public class InitializationService {
    
    private final UserService userService;
    
    @Value("${super.admin.email:superadmin@example.com}")
    private String superAdminEmail;
    
    @Value("${super.admin.name:Super Admin}")
    private String superAdminName;
    
    public InitializationService(UserService userService) {
        this.userService = userService;
    }
    
    /**
     * Initialize Super Admin on application startup
     * Runs automatically when application starts
     */
    @PostConstruct
    public void initializeSuperAdmin() {
        try {
            User superAdmin = userService.createSuperAdmin(superAdminEmail, superAdminName);
            System.out.println(" Super Admin initialized: " + superAdmin.getEmail());
            System.out.println(" Super Admin Email: " + superAdminEmail);
            System.out.println(" Use OTP login to access Super Admin account");
        } catch (Exception e) {
            System.err.println(" Failed to initialize Super Admin: " + e.getMessage());
        }
    }
}
