package com.mose.oauthsystem.service;

import com.mose.oauthsystem.entity.RefreshToken;
import com.mose.oauthsystem.entity.User;
import com.mose.oauthsystem.reposirory.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class RefreshTokenService {

    private Long refreshTokenDurationMs;

    private final RefreshTokenRepository refreshTokenRepository;

    // Create new refresh token for user, called after successful login
    @Transactional
    public RefreshToken createRefreshToken(User user) {
        String tokenValue = UUID.randomUUID().toString();

        // calculate expiry date
        Instant expiryDate = Instant.now().plusMillis(refreshTokenDurationMs);
        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .expiryDate(expiryDate)
                .createdAt(Instant.now())
                .revoked(false)
                .build();

        RefreshToken savedRefreshToken = refreshTokenRepository.save(refreshToken);
        log.info("refresh token saved: {}", savedRefreshToken);
        return savedRefreshToken;
    }
}
