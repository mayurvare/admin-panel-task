package com.otpauth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * OTP Authentication Application
 * 
 * Main entry point for the Spring Boot application.
 * This application provides password-less authentication using OTP via email.
 * 
 * @author Mayur Vare
 * @version 1.0.0
 * @since 2024-03-21
 */
@SpringBootApplication
public class OtpAuthenticationApplication {
    public static void main(String[] args) {
        SpringApplication.run(OtpAuthenticationApplication.class, args);
    }
}
