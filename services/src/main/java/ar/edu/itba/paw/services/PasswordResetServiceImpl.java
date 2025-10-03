package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.PasswordResetService;
import ar.edu.itba.paw.interfaces.PasswordResetTokenDao;
import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.model.PasswordResetToken;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.exceptions.InvalidTokenException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PasswordResetServiceImpl implements PasswordResetService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PasswordResetServiceImpl.class);

    private final PasswordResetTokenDao passwordResetTokenDao;
    private final UserDao userDao;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.baseUrl:http://localhost:8080}")
    private String baseUrl;

    @Autowired
    public PasswordResetServiceImpl(PasswordResetTokenDao passwordResetTokenDao,
                                    UserDao userDao,
                                    EmailService emailService,
                                    PasswordEncoder passwordEncoder) {
        this.passwordResetTokenDao = passwordResetTokenDao;
        this.userDao = userDao;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    @Override
    public void requestReset(String email) {
        LOGGER.info("Password reset requested for email: {}", email);
        User user = userDao.findByEmail(email);
        if (user == null) {
            LOGGER.warn("Password reset requested for non-existent email: {}", email);
            return;
        }
        LOGGER.info("Found user with ID: {} for password reset request", user.getId());

        passwordResetTokenDao.deleteExpired(LocalDateTime.now());
        LOGGER.info("Cleaned up expired password reset tokens");

        String token = UUID.randomUUID().toString();
        
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(24);
        
        passwordResetTokenDao.create(user.getId(), token, expiresAt);
        LOGGER.info("Created password reset token for user ID {} with token: {}...", user.getId(), token.length() > 8 ? token.substring(0, 8) : "invalid");
        
        String resetUrl = baseUrl + "/reset-password/?token=" + token;
        LOGGER.info("Sending password reset email to: {} with reset URL", email);

        emailService.sendPasswordReset(email, resetUrl, user.getLocale());
        LOGGER.info("Successfully processed password reset request for email: {}", email);
    }

    @Transactional
    @Override
    public UUID validateToken(String token) {
        LOGGER.info("Validating password reset token: {}...", token != null && token.length() > 8 ? token.substring(0, 8) : "invalid");
        if (token == null || token.trim().isEmpty()) {
            LOGGER.warn("Empty token provided for validation");
            return null;
        }
        
        PasswordResetToken resetToken = passwordResetTokenDao.findValidByToken(token, LocalDateTime.now());
        
        if (resetToken == null) {
            LOGGER.warn("No valid token found for provided token: {}...", token.length() > 8 ? token.substring(0, 8) : "invalid");
            return null;
        }
        
        LOGGER.info("Successfully validated token for user ID: {}", resetToken.getUserId());
        return resetToken.getUserId();
    }

    @Transactional
    @Override
    public void confirmReset(String token, String rawNewPassword) {
        LOGGER.info("Confirming password reset for token: {}...", token != null && token.length() > 8 ? token.substring(0, 8) : "invalid");
        if (token == null || token.trim().isEmpty() || rawNewPassword == null || rawNewPassword.trim().isEmpty()) {
            LOGGER.error("Empty token or password provided during password reset confirmation");
            throw new InvalidTokenException("Token and password cannot be empty");
        }

        LOGGER.info("Confirming password reset for token: {}...", token.length() > 8 ? token.substring(0, 8) : "invalid");
        
        UUID userId = validateToken(token);
        if (userId == null) {
            LOGGER.error("Invalid or expired token provided during password reset confirmation: {}...", token.length() > 8 ? token.substring(0, 8) : "invalid");
            throw new InvalidTokenException("Invalid or expired token");
        }
        
        LOGGER.info("Encoding new password for user: {}", userId);
        String hashedPassword = passwordEncoder.encode(rawNewPassword);
        
        LOGGER.info("Updating password hash for user: {}", userId);
        userDao.updatePasswordHash(userId, hashedPassword);
        
        LOGGER.info("Marking token as used for user: {}", userId);
        passwordResetTokenDao.markUsed(token, LocalDateTime.now());

        LOGGER.info("Successfully completed password reset for user: {}", userId);
    }
}
