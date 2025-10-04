package vn.iotstar.config;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import lombok.*;
import lombok.extern.slf4j.Slf4j;
import vn.iotstar.entity.UserInfo;

/**
 * Custom UserDetails implementation for Spring Security.
 * Wraps UserInfo entity to provide Spring Security integration.
 */
@Slf4j
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserInfoUserDetails implements UserDetails {

    private static final long serialVersionUID = 1L;

    private String name;
    private String password;
    private List<GrantedAuthority> authorities;
    private final boolean accountNonExpired = true;
    private final boolean accountNonLocked = true;
    private final boolean credentialsNonExpired = true;
    private final boolean enabled = true;

    /**
     * Constructor that creates UserDetails from UserInfo entity
     * @param userInfo the UserInfo entity to wrap
     */
    public UserInfoUserDetails(UserInfo userInfo) {
        if (userInfo == null) {
            throw new IllegalArgumentException("UserInfo cannot be null");
        }
        
        this.name = userInfo.getName();
        this.password = userInfo.getPassword();
        this.authorities = parseAuthorities(userInfo.getRoles());
        
        log.debug("Created UserDetails for user: {} with authorities: {}", 
                  this.name, 
                  this.authorities.stream()
                      .map(GrantedAuthority::getAuthority)
                      .collect(Collectors.joining(", ")));
    }

    /**
     * Parse roles string into GrantedAuthority list
     * @param roles comma-separated roles string
     * @return List of GrantedAuthority objects
     */
    private List<GrantedAuthority> parseAuthorities(String roles) {
        if (roles == null || roles.trim().isEmpty()) {
            log.warn("No roles provided for user: {}", this.name);
            return Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"));
        }
        
        return Arrays.stream(roles.split(","))
                .map(String::trim)
                .filter(role -> !role.isEmpty())
                .map(role -> {
                    // Ensure role starts with ROLE_ prefix if not already present
                    if (!role.startsWith("ROLE_")) {
                        role = "ROLE_" + role;
                    }
                    return new SimpleGrantedAuthority(role);
                })
                .collect(Collectors.toList());
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities != null ? authorities : Collections.emptyList();
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return name;
    }

    @Override
    public boolean isAccountNonExpired() {
        return accountNonExpired;
    }

    @Override
    public boolean isAccountNonLocked() {
        return accountNonLocked;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return credentialsNonExpired;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
    
    /**
     * Check if user has a specific role
     * @param role the role to check (with or without ROLE_ prefix)
     * @return true if user has the role, false otherwise
     */
    public boolean hasRole(String role) {
        if (role == null || authorities == null) {
            return false;
        }
        
        String normalizedRole = role.startsWith("ROLE_") ? role : "ROLE_" + role;
        return authorities.stream()
                .anyMatch(authority -> authority.getAuthority().equals(normalizedRole));
    }
    
    /**
     * Get all roles as string array
     * @return array of role names
     */
    public String[] getRoleNames() {
        if (authorities == null) {
            return new String[0];
        }
        
        return authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .toArray(String[]::new);
    }
    
    @Override
    public String toString() {
        return "UserInfoUserDetails{" +
                "username='" + name + '\'' +
                ", authorities=" + (authorities != null ? 
                    authorities.stream()
                        .map(GrantedAuthority::getAuthority)
                        .collect(Collectors.joining(", ")) : "none") +
                ", enabled=" + enabled +
                '}';
    }
}
