package vn.iotstar.service;

import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iotstar.entity.UserInfo;
import vn.iotstar.repository.UserInfoRepository;

/**
 * Service class for user management operations.
 * Handles user creation, validation, and password encoding.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserInfoRepository repository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Add a new user to the system
     * @param userInfo the user information to add
     * @return success message
     * @throws IllegalArgumentException if user already exists or validation fails
     */
    public String addUser(UserInfo userInfo) {
        log.info("Attempting to add new user: {}", userInfo.getName());
        
        // Validate input
        if (userInfo == null) {
            throw new IllegalArgumentException("User information cannot be null");
        }
        
        if (userInfo.getName() == null || userInfo.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty");
        }
        
        if (userInfo.getPassword() == null || userInfo.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        
        if (userInfo.getRoles() == null || userInfo.getRoles().trim().isEmpty()) {
            throw new IllegalArgumentException("Roles cannot be null or empty");
        }
        
        // Check if user already exists
        if (repository.existsByName(userInfo.getName().trim())) {
            log.warn("User already exists: {}", userInfo.getName());
            throw new IllegalArgumentException("User with username '" + userInfo.getName() + "' already exists");
        }
        
        // Check if email already exists (if email is provided)
        if (userInfo.getEmail() != null && !userInfo.getEmail().trim().isEmpty()) {
            if (repository.existsByEmail(userInfo.getEmail().trim())) {
                log.warn("Email already exists: {}", userInfo.getEmail());
                throw new IllegalArgumentException("User with email '" + userInfo.getEmail() + "' already exists");
            }
        }
        
        try {
            // Encode password before saving
            userInfo.setPassword(passwordEncoder.encode(userInfo.getPassword()));
            
            // Trim and normalize data
            userInfo.setName(userInfo.getName().trim());
            if (userInfo.getEmail() != null) {
                userInfo.setEmail(userInfo.getEmail().trim());
            }
            userInfo.setRoles(userInfo.getRoles().trim());
            
            // Save user
            UserInfo savedUser = repository.save(userInfo);
            log.info("User successfully added with ID: {}", savedUser.getId());
            
            return "User '" + userInfo.getName() + "' has been successfully added!";
            
        } catch (Exception e) {
            log.error("Error adding user: {}", userInfo.getName(), e);
            throw new RuntimeException("Failed to add user: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get user by username
     * @param username the username to find
     * @return Optional containing the user if found
     */
    @Transactional(readOnly = true)
    public Optional<UserInfo> getUserByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return Optional.empty();
        }
        return repository.findByName(username.trim());
    }
    
    /**
     * Check if user exists by username
     * @param username the username to check
     * @return true if user exists, false otherwise
     */
    @Transactional(readOnly = true)
    public boolean userExists(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        return repository.existsByName(username.trim());
    }
}
