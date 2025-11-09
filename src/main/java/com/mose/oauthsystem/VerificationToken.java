package com.mose.oauthsystem;

import com.mose.oauthsystem.entity.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class VerificationToken {
    private String token;
    private Instant expirationTime;
    private User user;
    private Instant createdAt;
}
