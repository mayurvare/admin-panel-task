package com.otpauth.service;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.otpauth.model.User;
import com.otpauth.model.UserRole;
import com.otpauth.model.UserStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.Arrays;


/**
 * User Service with Role Management
 * Handles user CRUD and admin approval workflow
 * 
 * @author Mayur Vare
 */
@Service
public class UserService {
    
    private final Firestore firestore;
    private static final String USER_COLLECTION = "users";
    
    public UserService(Firestore firestore) {
        this.firestore = firestore;
    }
    
    /**
     * Create new user with PENDING status
     * Default role is PENDING, awaiting Super Admin approval
     */
    public User createUser(String email, String name, String phone) throws ExecutionException, InterruptedException {
        User user = new User();
        user.setId(UUID.randomUUID().toString());
        user.setEmail(email);
        user.setName(name);
        user.setPhone(phone);
        user.setRole(UserRole.PENDING);           // Default role
        user.setStatus(UserStatus.PENDING);       // Awaiting approval
        user.setCreatedAt(System.currentTimeMillis());
        user.setVerified(true);
        user.setApprovedAt(null);
        user.setApprovedBy(null);
        
        firestore.collection(USER_COLLECTION)
                .document(user.getId())
                .set(user)
                .get();
        
        return user;
    }
    
    /**
     * Create Super Admin (predefined)
     * Should be called only once during setup
     */
    public User createSuperAdmin(String email, String name) throws ExecutionException, InterruptedException {
        // Check if Super Admin already exists
        User existing = getUserByEmail(email);
        if (existing != null) {
            return existing;
        }
        
        User superAdmin = new User();
        superAdmin.setId(UUID.randomUUID().toString());
        superAdmin.setEmail(email);
        superAdmin.setName(name);
        superAdmin.setPhone(null);
        superAdmin.setRole(UserRole.SUPER_ADMIN);
        superAdmin.setStatus(UserStatus.APPROVED);
        superAdmin.setCreatedAt(System.currentTimeMillis());
        superAdmin.setApprovedAt(System.currentTimeMillis());
        superAdmin.setApprovedBy("SYSTEM");
        superAdmin.setVerified(true);
        
        firestore.collection(USER_COLLECTION)
                .document(superAdmin.getId())
                .set(superAdmin)
                .get();
        
        return superAdmin;
    }
    
    /**
     * Approve user and assign role
     * Only Super Admin can call this
     */
    public User approveUser(String userEmail, UserRole role, String approvedByUserId) 
            throws ExecutionException, InterruptedException {
        User user = getUserByEmail(userEmail);
        if (user == null) {
            throw new RuntimeException("User not found");
        }
        
        if (user.getStatus() != UserStatus.PENDING) {
            throw new RuntimeException("User is not in pending status");
        }
        
        // Update user with approved role
        user.setRole(role);
        user.setStatus(UserStatus.APPROVED);
        user.setApprovedAt(System.currentTimeMillis());
        user.setApprovedBy(approvedByUserId);
        
        firestore.collection(USER_COLLECTION)
                .document(user.getId())
                .set(user)
                .get();
        
        return user;
    }
    
    /**
     * Reject user registration
     * Only Super Admin can call this
     */
    public User rejectUser(String userEmail) throws ExecutionException, InterruptedException {
        User user = getUserByEmail(userEmail);
        if (user == null) {
            throw new RuntimeException("User not found");
        }
        
        user.setStatus(UserStatus.REJECTED);
        
        firestore.collection(USER_COLLECTION)
                .document(user.getId())
                .set(user)
                .get();
        
        return user;
    }
    
    /**
     * Get all pending users (awaiting approval)
     * Only Super Admin can call this
     */
    public List<User> getPendingUsers() throws ExecutionException, InterruptedException {
        var querySnapshot = firestore.collection(USER_COLLECTION)
                .whereEqualTo("status", UserStatus.PENDING.name())
                .get()
                .get();
        
        List<User> pendingUsers = new ArrayList<>();
        for (QueryDocumentSnapshot document : querySnapshot.getDocuments()) {
            pendingUsers.add(document.toObject(User.class));
        }
        
        return pendingUsers;
    }
    
    /**
     * Get all approved users
     */
    // public List<User> getAllApprovedUsers() throws ExecutionException, InterruptedException {
    //     var querySnapshot = firestore.collection(USER_COLLECTION)
    //             .whereEqualTo("status", UserStatus.APPROVED.name())
    //             .get()
    //             .get();

    public List<User> getAllUsers() throws ExecutionException, InterruptedException {
    var querySnapshot = firestore.collection(USER_COLLECTION)
            .whereIn("status", Arrays.asList(UserStatus.APPROVED.name(), UserStatus.REJECTED.name()))
            .get()
            .get();
    // ...
        
        List<User> approvedUsers = new ArrayList<>();
        for (QueryDocumentSnapshot document : querySnapshot.getDocuments()) {
            approvedUsers.add(document.toObject(User.class));
        }
        
        return approvedUsers;
    }
    
    /**
     * Get user by email
     */
    public User getUserByEmail(String email) throws ExecutionException, InterruptedException {
        var querySnapshot = firestore.collection(USER_COLLECTION)
                .whereEqualTo("email", email)
                .limit(1)
                .get()
                .get();
        
        if (querySnapshot.isEmpty()) {
            return null;
        }
        
        return querySnapshot.getDocuments().get(0).toObject(User.class);
    }
    
    /**
     * Get user by ID
     */
    public User getUserById(String userId) throws ExecutionException, InterruptedException {
        var docSnapshot = firestore.collection(USER_COLLECTION)
                .document(userId)
                .get()
                .get();
        
        if (!docSnapshot.exists()) {
            return null;
        }
        
        return docSnapshot.toObject(User.class);
    }
    
    /**
     * Check if user is Super Admin
     */
    public boolean isSuperAdmin(String userId) throws ExecutionException, InterruptedException {
        User user = getUserById(userId);
        return user != null && user.getRole() == UserRole.SUPER_ADMIN;
    }
    
    /**
     * Check if user can login (approved status)
     */
    public boolean canLogin(User user) {
        return user != null && 
               user.getStatus() == UserStatus.APPROVED &&
               (user.getRole() == UserRole.SUPER_ADMIN || 
                user.getRole() == UserRole.ADMIN || 
                user.getRole() == UserRole.JR_ADMIN);
    }
}
