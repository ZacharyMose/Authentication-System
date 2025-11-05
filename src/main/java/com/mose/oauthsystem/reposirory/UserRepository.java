package com.mose.oauthsystem.reposirory;

import com.mose.oauthsystem.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.security.AuthProvider;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    // Find by username
    Optional<User> findByUsername(String username);

    //Find by email, useful during login
    Optional<User> findByEmail(String email);

    /*
    Find by email or username (flexible search)
    * */
    @Query("SELECT u FROM User u WHERE u.email = :identifier OR u.username = :identifier")
    Optional<User> findByEmailOrUsername(String identifier);

    // Check    if email already exists for validation
    boolean existsByEmail(String email);

    // Check if username exists for validation
    boolean existsByUsername(String username);

    /*
    Find user by oauth2 provider and provider user id
    Used for oauth2 authentication
    * */
    Optional<User> findByAuthProviderAndProviderUserId(AuthProvider authProvider, String providerUserId);

    // update user's last login time
    @Modifying
    @Query("UPDATE User u SET u.lastLogin=CURRENT_TIMESTAMP where u.id = :id")
    void updateLastLogin(Long id);

}
