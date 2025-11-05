package com.mose.oauthsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TwoFactorAuthResponse {
    private String secret; // Base32 encoded secret
    private String qrCodeUrl; // URL for QR code image
    private String manualEntryKey; // For manual entry in Google Authenticator
}
