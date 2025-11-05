package com.mose.oauthsystem.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.management.relation.Role;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/* User Entity - Represents a user in the system
This is the core entity that stores user authentication and profile information
* */
@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(columnNames = "email"),
        @UniqueConstraint(columnNames = "username")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 100)
    private String email;

    @Column(nullable = false, length = 50, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(name = "first_name", length = 50)
    private String firstName;

    @Column(name = "last_name", length = 50)
    private String lastName;

    /*
    Email verification flag
    True when the user has verified email using verification token
    * */
    @Column(name = "email_verified", nullable = false)
    @Builder.Default
    private boolean emailVerified;

    /*
    Account enabled flag
    Can be set false to disable account without deletion
    * */
    @Column(nullable = false)
    @Builder.Default
    private boolean enabled = true;

    /*
    Authentication provider
    Tracks how the user registered(LOCAL, GOOGLE, GITHUBB)
    * */
    @Enumerated(EnumType.STRING)
    @Column(name = "auth_provider",nullable = false)
    @Builder.Default
    private AuthProvider authProvider = AuthProvider.LOCAL;

    /*
    Oauth2 user ID
    Stores user id provided by oauth2 provider(Google/Github)
    * */
    @Column(name = "provider_user_id")
    private String providerUserId;

    /*
    User roles(ADMIN, USER)
    Many-to-many relationship with
    * */

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    @Builder.Default
    private Set<Role> roles = new HashSet<>();

    /**
     * 2FA (Two-Factor Authentication) fields
     */
    @Column(name = "two_fa_enabled", nullable = false)
    @Builder.Default
    private Boolean twoFaEnabled = false;

    /**
     * TOTP secret key for Google Authenticator
     * This is the secret that generates time-based one-time passwords
     */
    @Column(name = "two_fa_secret")
    private String twoFaSecret;

    /**
     * Account locking mechanism for security
     */
    @Column(name = "account_locked", nullable = false)
    @Builder.Default
    private Boolean accountLocked = false;

    @Column(name = "failed_login_attempts")
    @Builder.Default
    private Integer failedLoginAttempts = 0;

    @Column(name = "lock_time")
    private LocalDateTime lockTime;

    /**
     * Timestamps for auditing
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    /**
     * Helper method to add a role to the user
     */
    public void addRole(Role role) {
        this.roles.add(role);
    }

    /**
     * Helper method to check if user has a specific role
     */
    public boolean hasRole(String roleName) {
        return roles.stream()
                .anyMatch(role -> role.getRoleName().equals(roleName));
    }
}
enum AuthProvider{
        LOCAL,
        GOOGLE,
        GITHUB
    }
