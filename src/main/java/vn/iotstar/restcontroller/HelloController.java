package vn.iotstar.restcontroller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.extern.slf4j.Slf4j;

/**
 * REST Controller for greeting and authentication testing.
 * Provides endpoints to test authentication and authorization.
 */
@Slf4j
@RestController
public class HelloController {

    /**
     * Greeting endpoint that requires authentication
     * GET http://localhost:8080/hello
     * 
     * @param auth the authentication object containing user details
     * @return ResponseEntity containing greeting message and user information
     */
    @GetMapping("/hello")
    public ResponseEntity<Map<String, Object>> hello(Authentication auth) {
        log.info("Received request to /hello endpoint");
        
        Map<String, Object> response = new HashMap<>();
        
        if (auth != null && auth.isAuthenticated()) {
            String username = auth.getName();
            String authorities = auth.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .reduce((a, b) -> a + ", " + b)
                    .orElse("No authorities");
            
            response.put("message", "Hello, " + username + "!");
            response.put("username", username);
            response.put("authorities", authorities);
            response.put("authenticated", true);
            response.put("timestamp", LocalDateTime.now());
            
            log.info("Authenticated user accessed /hello: {}", username);
        } else {
            response.put("message", "Hello, Guest!");
            response.put("username", "Guest");
            response.put("authorities", "None");
            response.put("authenticated", false);
            response.put("timestamp", LocalDateTime.now());
            
            log.info("Unauthenticated user accessed /hello");
        }
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Public greeting endpoint that doesn't require authentication
     * GET http://localhost:8080/public/hello
     * 
     * @return ResponseEntity containing public greeting message
     */
    @GetMapping("/public/hello")
    public ResponseEntity<Map<String, Object>> publicHello() {
        log.info("Received request to /public/hello endpoint");
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Hello from public endpoint!");
        response.put("description", "This endpoint is accessible without authentication");
        response.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Admin-only greeting endpoint
     * GET http://localhost:8080/admin/hello
     * 
     * @param auth the authentication object containing user details
     * @return ResponseEntity containing admin greeting or access denied message
     */
    @GetMapping("/admin/hello")
    public ResponseEntity<Map<String, Object>> adminHello(Authentication auth) {
        log.info("Received request to /admin/hello endpoint");
        
        Map<String, Object> response = new HashMap<>();
        
        if (auth != null && auth.isAuthenticated()) {
            boolean isAdmin = auth.getAuthorities().stream()
                    .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
            
            if (isAdmin) {
                response.put("message", "Hello, Admin " + auth.getName() + "!");
                response.put("username", auth.getName());
                response.put("role", "ADMIN");
                response.put("timestamp", LocalDateTime.now());
                
                log.info("Admin user accessed /admin/hello: {}", auth.getName());
            } else {
                response.put("message", "Access denied. Admin privileges required.");
                response.put("username", auth.getName());
                response.put("error", "INSUFFICIENT_PRIVILEGES");
                response.put("timestamp", LocalDateTime.now());
                
                log.warn("Non-admin user attempted to access /admin/hello: {}", auth.getName());
                return ResponseEntity.status(403).body(response);
            }
        } else {
            response.put("message", "Authentication required for admin access");
            response.put("error", "AUTHENTICATION_REQUIRED");
            response.put("timestamp", LocalDateTime.now());
            
            log.warn("Unauthenticated user attempted to access /admin/hello");
            return ResponseEntity.status(401).body(response);
        }
        
        return ResponseEntity.ok(response);
    }
}
