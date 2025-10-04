package vn.iotstar.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import lombok.extern.slf4j.Slf4j;
import vn.iotstar.repository.UserInfoRepository;
import vn.iotstar.service.UserInfoService;

/**
 * Security configuration for the application.
 * Configures authentication, authorization, and security policies.
 */
@Slf4j
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserInfoRepository repository;

    public SecurityConfig(UserInfoRepository repository) {
        this.repository = repository;
    }

    /**
     * UserDetailsService bean for user authentication
     * @return UserInfoService instance
     */
    @Bean
    public UserDetailsService userDetailsService() {
        log.debug("Creating UserDetailsService bean");
        return new UserInfoService(repository);
    }

    /**
     * Password encoder bean for password hashing
     * @return BCryptPasswordEncoder instance
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        log.debug("Creating PasswordEncoder bean");
        return new BCryptPasswordEncoder(12); // Increased strength for better security
    }

    /**
     * Authentication provider bean
     * @return DaoAuthenticationProvider instance
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        log.debug("Creating AuthenticationProvider bean");
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService());
        provider.setPasswordEncoder(passwordEncoder());
        provider.setHideUserNotFoundExceptions(false); // Don't hide user not found exceptions
        return provider;
    }

    /**
     * Security filter chain configuration
     * @param http HttpSecurity instance
     * @return SecurityFilterChain
     * @throws Exception if configuration fails
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        log.info("Configuring security filter chain");
        
        return http
                .csrf(csrf -> csrf.disable()) // Disable CSRF for API endpoints
                .authenticationProvider(authenticationProvider())
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints
                        .requestMatchers("/user/new").permitAll()
                        .requestMatchers("/public/**").permitAll()
                        
                        // Admin-only endpoints
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        
                        // User endpoints (require authentication)
                        .requestMatchers("/user/**").authenticated()
                        
                        // Default endpoint (require authentication)
                        .requestMatchers("/hello").authenticated()
                        
                        // All other requests require authentication
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/hello", true)
                        .failureUrl("/login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/public/hello")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .sessionManagement(session -> session
                        .maximumSessions(1)
                        .maxSessionsPreventsLogin(false)
                )
                .httpBasic(Customizer.withDefaults()) // Enable HTTP Basic Auth for API testing
                .build();
    }
}
