package com.mose.oauthsystem.reposirory;

import com.mose.oauthsystem.VerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {
}
