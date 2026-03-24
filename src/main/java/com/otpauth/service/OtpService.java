package com.otpauth.service;

import com.google.cloud.firestore.Firestore;
import com.otpauth.model.OtpRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.concurrent.ExecutionException;

@Service
public class OtpService {
    
    private final Firestore firestore;
    private final EmailService emailService;
    
    public OtpService(Firestore firestore, EmailService emailService) {
        this.firestore = firestore;
        this.emailService = emailService;
    }
    
    @Value("${otp.expiration.minutes}")
    private Integer otpExpirationMinutes;
    
    @Value("${otp.length}")
    private Integer otpLength;
    
    private static final String OTP_COLLECTION = "otps";
    private static final SecureRandom random = new SecureRandom();
    
    public void generateAndSendOtp(String email) throws ExecutionException, InterruptedException {
        String otp = generateOtp();
        Long expiresAt = System.currentTimeMillis() + (otpExpirationMinutes * 60 * 1000);
        
        OtpRecord otpRecord = new OtpRecord(email, otp, expiresAt, 0);
        
        firestore.collection(OTP_COLLECTION)
                .document(email)
                .set(otpRecord)
                .get();
        
        emailService.sendOtpEmail(email, otp);
    }
    
    public boolean verifyOtp(String email, String otp) throws ExecutionException, InterruptedException {
        var docRef = firestore.collection(OTP_COLLECTION).document(email);
        var docSnapshot = docRef.get().get();
        
        if (!docSnapshot.exists()) {
            System.out.println("OTP record not found for: " + email);
            return false;
        }
        
        OtpRecord otpRecord = docSnapshot.toObject(OtpRecord.class);
        
        if (otpRecord == null || System.currentTimeMillis() > otpRecord.getExpiresAt()) {
            System.out.println("OTP expired for: " + email);
            docRef.delete();
            return false;
        }
        
        if (otpRecord.getAttempts() >= 3) {
            System.out.println("Max attempts reached for: " + email);
            docRef.delete();
            return false;
        }
        
        System.out.println("Comparing OTP - Stored: '" + otpRecord.getOtp() + "' vs Provided: '" + otp + "'");
        
        if (!otpRecord.getOtp().equals(otp)) {
            otpRecord.setAttempts(otpRecord.getAttempts() + 1);
            docRef.set(otpRecord).get();
            System.out.println("OTP mismatch. Attempts: " + otpRecord.getAttempts());
            return false;
        }
        
        System.out.println("OTP verified successfully for: " + email);
        docRef.delete();
        return true;
    }
    
    private String generateOtp() {
        StringBuilder otp = new StringBuilder();
        for (int i = 0; i < otpLength; i++) {
            otp.append(random.nextInt(10));
        }
        return otp.toString();
    }
}
