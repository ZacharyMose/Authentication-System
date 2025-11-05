package com.mose.oauthsystem.dto.request;

import jakarta.validation.constraints.NotBlank;

public class LoginRequest {
    @NotBlank(message = "Email or username is required")
    private String identifier; // Can be email or username

    @NotBlank(message = "Password required")
    private String password;

    //Optional 6 digit 2FA code from authenticator
    private String twoFactorCode;

}
