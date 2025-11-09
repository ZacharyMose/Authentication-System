package com.mose.oauthsystem.service;

import com.mose.oauthsystem.AuthProvider;
import com.mose.oauthsystem.VerificationToken;
import com.mose.oauthsystem.config.JwtUtil;
import com.mose.oauthsystem.config.UserDetailsImpl;
import com.mose.oauthsystem.dto.request.LoginRequest;
import com.mose.oauthsystem.dto.request.RegisterRequest;
import com.mose.oauthsystem.dto.response.AuthRespone;
import com.mose.oauthsystem.dto.response.MessageResponse;
import com.mose.oauthsystem.entity.Role;
import com.mose.oauthsystem.entity.User;
import com.mose.oauthsystem.exception.AuthException;
import com.mose.oauthsystem.reposirory.RoleRepository;
import com.mose.oauthsystem.reposirory.UserRepository;
import com.mose.oauthsystem.reposirory.VerificationTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {
    private final EmailService emailService;
    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final VerificationTokenRepository verificationTokenRepository;
    private final RoleRepository roleRepository;
    private final JwtUtil jwtUtil;
    private final RefreshTokenService refreshTokenService;

    private Long emailVerificationExpiration;

    // Create user account and send verification email

    @Transactional
    public MessageResponse registerUser(RegisterRequest registerRequest){
        if(userRepository.existsByEmail(registerRequest.getEmail())){
            throw new AuthException("Error: Email is already in use");
        }

        if(userRepository.existsByUsername(registerRequest.getUsername())){
            throw new AuthException("Error: Username is already in use");
        }

        // Get default role
        Role userRole = roleRepository.findByName(Role.ROLE_USER)
                .orElseThrow(() -> new AuthException("Error: Role is not found"));

        // Create new user
        User user = User.builder()
                .username(registerRequest.getUsername())
                .email(registerRequest.getEmail())
                .password(registerRequest.getPassword())
                .firstName(registerRequest.getFirstName())
                .lastName(registerRequest.getLastName())
                .authProvider(AuthProvider.LOCAL)
                .enabled(false)
                .emailVerified(false)
                .build();
        user.addRole(userRole);
        User savedUser = userRepository.save(user);
        String token = generateVerificationToken(savedUser);
        emailService.sendVerificationEmail(savedUser.getEmail(), token);
        log.info("User registered successfully {}", savedUser.getEmail());
        return new MessageResponse("User Registered successfully. Please check your email to verify your account");
    }

    private String generateVerificationToken(User user){
        String token = UUID.randomUUID().toString();
        VerificationToken verificationToken = VerificationToken.builder()
                .token(token)
                .user(user)
                .expirationTime(Instant.now().plusMillis(emailVerificationExpiration))
                .createdAt(Instant.now())
                .build();
        verificationTokenRepository.save(verificationToken);
        return token;
    }

    @Transactional
    public AuthRespone loginUser(LoginRequest loginRequest){
        Authentication authentication;
        try{
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getIdentifier()
                            ,loginRequest.getPassword()
                    )
            );
        } catch (BadCredentialsException e){
            handleFailedLogin(loginRequest.getIdentifier());
            throw new AuthException("Bad credentials");
        }

        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserDetailsImpl userDetails = (UserDetailsImpl)  authentication.getPrincipal();

        // Get user from the Database
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new AuthException("User not found"));

        // Check if the account is locked
        if(user.getAccountLocked()){
            throw new AuthException("User is locked. Please contact support.");
        }

        //Check if email is verified
        if(!user.isEmailVerified()){
            throw new AuthException("User is not verified");
        }

        // Check 2FA
        if (user.getTwoFaEnabled()){
            if(loginRequest.getTwoFactorCode() == null || loginRequest.getTwoFactorCode().isEmpty()){
                // 2FA required ut not provided
                return AuthRespone.builder()
                        .twoFaEnabled(true)
                        .twoFaRequired(true)
                        .userId(user.getId())
                        .build();
            }
        }

        // reset failed login attempts on successfull login
        resetFailedLoginAttempts(user);

        // update last login
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        // Generate tokens
        String jwt = jwtUtil.generateToken(authentication);
        String refreshToken = refreshTokenService.createRefreshToken(user).getToken();

        // extract roles
        Set<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        return AuthRespone.builder()
                .accessToken(jwt)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtUtil.getExpirationInSeconds())
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .roles(roles)
                .twoFaEnabled(user.getTwoFaEnabled())
                .twoFaRequired(false)
                .build();
    }

    private void handleFailedLogin(String identifier){
        userRepository.findByUsername(identifier).ifPresent(user ->{
            int attempts = user.getFailedLoginAttempts() + 1;
            user.setFailedLoginAttempts(attempts);

            // Lock account after 5 failed attempts
            if (attempts > 5) {
                user.setAccountLocked(true);
                user.setLockTime(LocalDateTime.now());
                log.warn("Account locked due to failed login attempts");
            }
            userRepository.save(user);
        });
    }

    private void resetFailedLoginAttempts(User user){
        if(user.getFailedLoginAttempts() > 0){
            user.setFailedLoginAttempts(0);
            user.setAccountLocked(false);
            user.setLockTime(null);
            userRepository.save(user);
        }
    }
}
