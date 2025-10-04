package vn.iotstar.restcontroller;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iotstar.entity.UserInfo;
import vn.iotstar.service.UserService;

/**
 * REST Controller for user management operations.
 * Provides endpoints for user registration and information retrieval.
 */
@Slf4j
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Validated
public class UserController {

    private final UserService userService;

    /**
     * Create a new user
     * POST http://localhost:8080/user/new
     * 
     * @param userInfo the user information to create
     * @return ResponseEntity containing success message or error
     */
    @PostMapping("/new")
    public ResponseEntity<Map<String, Object>> addUser(@RequestBody UserInfo userInfo) {
        log.info("Received request to create new user: {}", userInfo.getName());
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            String result = userService.addUser(userInfo);
            
            response.put("success", true);
            response.put("message", result);
            response.put("username", userInfo.getName());
            
            log.info("User created successfully: {}", userInfo.getName());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (IllegalArgumentException e) {
            log.warn("Validation error creating user: {}", e.getMessage());
            response.put("success", false);
            response.put("message", e.getMessage());
            response.put("error", "VALIDATION_ERROR");
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            
        } catch (Exception e) {
            log.error("Unexpected error creating user: {}", userInfo.getName(), e);
            response.put("success", false);
            response.put("message", "An unexpected error occurred while creating the user");
            response.put("error", "INTERNAL_ERROR");
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Get user information by username
     * GET http://localhost:8080/user/{username}
     * 
     * @param username the username to search for
     * @return ResponseEntity containing user information or error
     */
    @GetMapping("/{username}")
    public ResponseEntity<Map<String, Object>> getUser(@PathVariable String username) {
        log.info("Received request to get user: {}", username);
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<UserInfo> user = userService.getUserByUsername(username);
            
            if (user.isPresent()) {
                UserInfo userInfo = user.get();
                response.put("success", true);
                response.put("user", Map.of(
                    "id", userInfo.getId(),
                    "name", userInfo.getName(),
                    "email", userInfo.getEmail() != null ? userInfo.getEmail() : "",
                    "roles", userInfo.getRoles()
                ));
                
                log.info("User found: {}", username);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "User not found");
                response.put("error", "USER_NOT_FOUND");
                
                log.warn("User not found: {}", username);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
        } catch (Exception e) {
            log.error("Error retrieving user: {}", username, e);
            response.put("success", false);
            response.put("message", "An error occurred while retrieving the user");
            response.put("error", "INTERNAL_ERROR");
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Check if user exists
     * GET http://localhost:8080/user/exists/{username}
     * 
     * @param username the username to check
     * @return ResponseEntity containing existence status
     */
    @GetMapping("/exists/{username}")
    public ResponseEntity<Map<String, Object>> userExists(@PathVariable String username) {
        log.info("Received request to check if user exists: {}", username);
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean exists = userService.userExists(username);
            
            response.put("success", true);
            response.put("exists", exists);
            response.put("username", username);
            
            log.info("User existence check for {}: {}", username, exists);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error checking user existence: {}", username, e);
            response.put("success", false);
            response.put("message", "An error occurred while checking user existence");
            response.put("error", "INTERNAL_ERROR");
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
