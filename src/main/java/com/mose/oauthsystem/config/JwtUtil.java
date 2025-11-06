package com.mose.oauthsystem.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;
import java.util.stream.Collectors;

@Component
@Slf4j
public class JwtUtil {
    private String secret;
    private Long expirationTime;

    /*
    Get signing key from secret
    Uses HMAC-SHA algorithim for signin
    * */
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /*
    Generate JWT authentication token from authentication object
    contains username and roles in the token
    * */
    public String generateToken(Authentication authentication) {
        UserDetailsImpl  userPrincipal = (UserDetailsImpl) authentication.getPrincipal();

        // Extract roles from authorities
        String roles = userPrincipal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(","));

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() +  expirationTime);

        return Jwts.builder()
                .subject(userPrincipal.getUsername())
                .claim("userId", userPrincipal.getId())
                .claim("email", userPrincipal.getEmail())
                .claim("roles", roles)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }

    /*
    Generate JWT token from username
    Used for oauth2 authentication
    * */

    public String generateTokenFromUsername(String username, Long id, String email, String roles) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() +  expirationTime);

        return Jwts.builder()
                .subject(username)
                .claim("userId", id)
                .claim("email", email)
                .claim("roles", roles)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }

    // Extract username from JWT
    public String getUsernameFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claims.getSubject();
    }

    // Extract user id from JWT
    public Long getUserIdFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claims.get("User id", Long.class);
    }

    /*
    Validate JWT token
    Check signature, expiration and structure
    * */

    public boolean validateToken(String token) {
        try{
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch(SignatureException e){
            log.error("Invalid JWT signature: {}", e.getMessage());
        } catch (MalformedJwtException e){
            log.error("Invalid JWT token: {}", e.getMessage());
        } catch(ExpiredJwtException e){
            log.error("Expired JWT token: {}", e.getMessage());
        } catch(UnsupportedJwtException e){
            log.error("Unsupported JWT token: {}", e.getMessage());
        } catch(IllegalArgumentException e){
            log.error("JWT claims string is empty: {}", e.getMessage());
        }
        return false;
    }

    // Get expiration time iseconds
    public Long getExpirationInSeconds() {
        return expirationTime/ 1000;
    }
}
