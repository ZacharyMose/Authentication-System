package com.mose.oauthsystem.reposirory;

import com.mose.oauthsystem.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
}
