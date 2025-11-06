package com.mose.oauthsystem.service;

/*EmailService - Handles sending emails
 * All email sending operations are asynchronous for better performance
 * Uses Spring's JavaMailSender to send emails via SMTP*/

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {
    private final JavaMailSender mailSender;

    private String fromEmail;
    private String frontendUrl;

    /*
    Send email verification
    Sent after user registration
    @param to - recipient email address
    @param token - verification token to include email
    * */

    @Async
    public void sendVerificationEmail(String to, String token){
        try{
            String verificationUrl = frontendUrl + "/verify-email?token=" + token;
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject("Email verification");
            message.setText(
                    "Thank you for registering!\n\n" +
                            "Please click the link below to verify your email address.\n"+
                            verificationUrl+ "\n\n"+
                            "This link will expire in 24 hours\n\n"+
                            "If you didn't create an account please ignore this email.\n"+
                            "Secure Auth system team"
            );

            mailSender.send(message);
            log.info("Email verification email sent to: {}" + to);
        } catch (Exception e){
            log.error("failed to send email verification email to: {}"+ to, e);
        }
    }

    /*
    Send password reset email
    Sent when user clicks reset password
    * */
    @Async
    public void sendResetPasswordEmail(String to, String token){
        try{
            String resetPasswordUrl = frontendUrl + "/reset-passowrd?token=" + token;

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject("Reset Password");
            message.setText(
                    "Hello,\n\n" +
                            "We received a request to reset your password.\n\n" +
                            "Click the link below to reset your password:\n" +
                            resetPasswordUrl + "\n\n" +
                            "This link will expire in 1 hour.\n\n" +
                            "If you didn't request a password reset, please ignore this email " +
                            "or contact support if you have concerns.\n\n" +
                            "Best regards,\n" +
                            "Secure Auth System Team"
            );

            mailSender.send(message);
            log.info("Reset Password email sent to: {}" + to);
        }  catch (Exception e){
            log.error("failed to send email reset password to: {}"+ to, e);
        }
    }

    @Async
    public void sendWelcomeEmail(String to, String username){
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject("Welcome to Secure Auth System!");
            message.setText(
                    "Hello " + username + ",\n\n" +
                            "Welcome to Secure Auth System!\n\n" +
                            "Your account has been successfully verified and you can now " +
                            "access all features.\n\n" +
                            "If you have any questions, feel free to contact our support team.\n\n" +
                            "Best regards,\n" +
                            "Secure Auth System Team"
            );

            mailSender.send(message);
            log.info("Welcome email sent to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send welcome email to: {}", to, e);
        }
    }

    @Async
    public void sendAccountLockedEmail(String to) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject("Account Locked - Security Alert");
            message.setText(
                    "Hello,\n\n" +
                            "Your account has been locked due to multiple failed login attempts.\n\n" +
                            "If this was you, please contact support to unlock your account.\n\n" +
                            "If this wasn't you, your account may be under attack. " +
                            "Please contact support immediately.\n\n" +
                            "Best regards,\n" +
                            "Secure Auth System Team"
            );

            mailSender.send(message);
            log.info("Account locked email sent to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send account locked email to: {}", to, e);
        }
    }

    @Async
    public void send2FAEnabledEmail(String to) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject("Two-Factor Authentication Enabled");
            message.setText(
                    "Hello,\n\n" +
                            "Two-Factor Authentication (2FA) has been successfully enabled on your account.\n\n" +
                            "Your account is now more secure. You'll need to provide a verification code " +
                            "from your authenticator app when logging in.\n\n" +
                            "If you didn't enable 2FA, please contact support immediately.\n\n" +
                            "Best regards,\n" +
                            "Secure Auth System Team"
            );

            mailSender.send(message);
            log.info("2FA enabled notification sent to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send 2FA enabled email to: {}", to, e);
        }
    }

    @Async
    public void sendPasswordChangedEmail(String to) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject("Password Changed Successfully");
            message.setText(
                    "Hello,\n\n" +
                            "Your password has been successfully changed.\n\n" +
                            "If you didn't make this change, please contact support immediately " +
                            "as your account may be compromised.\n\n" +
                            "Best regards,\n" +
                            "Secure Auth System Team"
            );

            mailSender.send(message);
            log.info("Password changed notification sent to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send password changed email to: {}", to, e);
        }
    }
}

