package com.mose.oauthsystem.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The actual refresh token string (UUID)
     * This is what the client sends to get a new access token
     */
    @Column(nullable = false, unique = true)
    private String token;

    /**
     * User who owns this refresh token
     * One user can have multiple refresh tokens (different devices/browsers)
     * ManyToOne: Many refresh tokens can belong to one user
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * Token expiration time
     * After this time, the refresh token is no longer valid
     * User must login again to get a new refresh token
     */
    @Column(nullable = false)
    private Instant expiryDate;

    /**
     * Flag to revoke token (e.g., when user logs out)
     * Revoked tokens cannot be used even if not expired
     * Useful for:
     * - User-initiated logout
     * - Admin revoking user sessions
     * - Security incidents
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean revoked = false;

    /**
     * Timestamp when token was created
     * Useful for auditing and tracking token age
     */
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    /**
     * Check if the refresh token has expired
     * Compares current time with expiry date
     *
     * @return true if token is expired, false otherwise
     */
    public boolean isExpired() {
        return Instant.now().isAfter(this.expiryDate);
    }

    /**
     * Check if the refresh token is valid
     * A token is valid if it's not expired and not revoked
     *
     * @return true if token is valid, false otherwise
     */
    public boolean isValid() {
        return !isExpired() && !revoked;
    }
}
