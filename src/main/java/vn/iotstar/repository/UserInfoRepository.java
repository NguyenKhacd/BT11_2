package vn.iotstar.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.iotstar.entity.UserInfo;

/**
 * Repository interface for UserInfo entity operations.
 * Provides data access methods for user management.
 */
@Repository
public interface UserInfoRepository extends JpaRepository<UserInfo, Integer> {
    
    /**
     * Find user by username
     * @param username the username to search for
     * @return Optional containing the user if found
     */
    Optional<UserInfo> findByName(String username);
    
    /**
     * Find user by email
     * @param email the email to search for
     * @return Optional containing the user if found
     */
    Optional<UserInfo> findByEmail(String email);
    
    /**
     * Check if user exists by username
     * @param username the username to check
     * @return true if user exists, false otherwise
     */
    boolean existsByName(String username);
    
    /**
     * Check if user exists by email
     * @param email the email to check
     * @return true if user exists, false otherwise
     */
    boolean existsByEmail(String email);
    
    /**
     * Find users by role
     * @param role the role to search for
     * @return List of users with the specified role
     */
    @Query("SELECT u FROM UserInfo u WHERE u.roles LIKE %:role%")
    List<UserInfo> findByRole(@Param("role") String role);
    
    /**
     * Find all users ordered by name
     * @return List of all users ordered by name
     */
    List<UserInfo> findAllByOrderByNameAsc();
}
