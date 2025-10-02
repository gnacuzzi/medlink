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

    private static final Logger LOGGER = LoggerFactory.getLogger(MedicServiceImpl.class);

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
        User user = userDao.findByEmail(email);
        if (user == null) {
            return;
        }

        passwordResetTokenDao.deleteExpired(LocalDateTime.now());

        String token = UUID.randomUUID().toString();
        
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(24);
        
        passwordResetTokenDao.create(user.getId(), token, expiresAt);
        LOGGER.info("Created password reset token for user ID {} with token: {}...", user.getId(), token.length() > 8 ? token.substring(0, 8) : "invalid");
        
        String resetUrl = baseUrl + "/reset-password/?token=" + token;
        
        emailService.sendPasswordReset(email, resetUrl, user.getLocale());
    }

    @Transactional
    @Override
    public UUID validateToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            LOGGER.warn("Empty token provided for validation");
            return null;
        }
        
        PasswordResetToken resetToken = passwordResetTokenDao.findValidByToken(token, LocalDateTime.now());
        
        if (resetToken == null) {
            LOGGER.warn("No valid token found for provided token: {}...", token.length() > 8 ? token.substring(0, 8) : "invalid");
            return null;
        }
        
        return resetToken.getUserId();
    }

    @Transactional
    @Override
    public void confirmReset(String token, String rawNewPassword) {
        if (token == null || token.trim().isEmpty() || rawNewPassword == null || rawNewPassword.trim().isEmpty()) {
            LOGGER.warn("Empty token or password provided during password reset confirmation");
            throw new InvalidTokenException("Token and password cannot be empty");
        }

        LOGGER.info("Confirming password reset for token: {}...", token.length() > 8 ? token.substring(0, 8) : "invalid");
        
        UUID userId = validateToken(token);
        if (userId == null) {
            LOGGER.warn("Invalid or expired token provided during password reset confirmation: {}...", token.length() > 8 ? token.substring(0, 8) : "invalid");
            throw new InvalidTokenException("Invalid or expired token");
        }
        
        String hashedPassword = passwordEncoder.encode(rawNewPassword);
        
        userDao.updatePasswordHash(userId, hashedPassword);
        
        passwordResetTokenDao.markUsed(token, LocalDateTime.now());
    }
}
