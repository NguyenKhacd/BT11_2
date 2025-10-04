package vn.iotstar.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity class representing user information in the system.
 * Contains user credentials and role information for authentication and authorization.
 */
@Entity
@Table(name = "user_info")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * Username for login authentication
     */
    @Column(nullable = false, unique = true, length = 100)
    private String name;

    /**
     * User email address
     */
    @Column(length = 150)
    private String email;

    /**
     * Encrypted password for authentication
     */
    @Column(nullable = false, length = 200)
    private String password;

    /**
     * Comma-separated roles for authorization
     * Example: "ROLE_ADMIN,ROLE_USER"
     */
    @Column(nullable = false, length = 200)
    private String roles;
}
