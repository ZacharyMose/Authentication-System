package com.mose.oauthsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthRespone {
    private String accessToken;
    private String refreshToken;
    private String tokenType = "Bearer";
    private Long expiresIn; // Token expiration in seconds

    // User information
    private Long userId;
    private String username;
    private String email;
    private Set<String> roles;

    // 2FA information
    private Boolean twoFaEnabled;
    private Boolean twoFaRequired; // True if 2FA code is needed
}
