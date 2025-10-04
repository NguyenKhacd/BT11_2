package vn.iotstar.service;

import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iotstar.config.UserInfoUserDetails;
import vn.iotstar.entity.UserInfo;
import vn.iotstar.repository.UserInfoRepository;

/**
 * Service class for user authentication and authorization.
 * Implements Spring Security's UserDetailsService interface.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserInfoService implements UserDetailsService {

    private final UserInfoRepository repository;

    /**
     * Load user details by username for authentication
     * @param username the username to load
     * @return UserDetails object containing user information
     * @throws UsernameNotFoundException if user is not found
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("Loading user details for username: {}", username);
        
        if (username == null || username.trim().isEmpty()) {
            log.warn("Attempted to load user with null or empty username");
            throw new UsernameNotFoundException("Username cannot be null or empty");
        }
        
        try {
            Optional<UserInfo> userInfo = repository.findByName(username.trim());
            
            if (userInfo.isPresent()) {
                log.debug("User found: {}", username);
                return new UserInfoUserDetails(userInfo.get());
            } else {
                log.warn("User not found: {}", username);
                throw new UsernameNotFoundException("User not found: " + username);
            }
        } catch (Exception e) {
            log.error("Error loading user details for username: {}", username, e);
            throw new UsernameNotFoundException("Error loading user: " + username, e);
        }
    }
    
    /**
     * Check if user exists by username
     * @param username the username to check
     * @return true if user exists, false otherwise
     */
    public boolean userExists(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        return repository.existsByName(username.trim());
    }
    
    /**
     * Get user by username
     * @param username the username to find
     * @return Optional containing the user if found
     */
    public Optional<UserInfo> getUserByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return Optional.empty();
        }
        return repository.findByName(username.trim());
    }
}
