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
import java.util.Optional;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Service
public class PasswordResetServiceImpl implements PasswordResetService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PasswordResetServiceImpl.class);

    private final PasswordResetTokenDao passwordResetTokenDao;
    private final UserDao userDao;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    private final String baseUrl;

    @Autowired
    public PasswordResetServiceImpl(PasswordResetTokenDao passwordResetTokenDao,
            UserDao userDao,
            EmailService emailService,
            PasswordEncoder passwordEncoder,
            @Value("${app.base.url}") String baseUrl) {
        this.passwordResetTokenDao = passwordResetTokenDao;
        this.userDao = userDao;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
        this.baseUrl = baseUrl;
    }

    @Transactional
    @Override
    public void requestReset(String email) {
        Optional<User> userOpt = userDao.findByEmail(email);
        if (!userOpt.isPresent()) {
            // La respuesta HTTP es deliberadamente idéntica para emails registrados y desconocidos.
            return;
        }
        User user = userOpt.get();

        passwordResetTokenDao.deleteExpired(LocalDateTime.now());

        String token = UUID.randomUUID().toString();
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(24);

        passwordResetTokenDao.create(user.getId(), token, expiresAt);
        String resetUrl = baseUrl + "/reset-password?token="
                + URLEncoder.encode(token, StandardCharsets.UTF_8);

        emailService.sendPasswordReset(email, resetUrl, user.getLocale());
        LOGGER.info("Password reset email queued for user {}", user.getId());
    }

    @Transactional
    @Override
    public String confirmReset(String token, String rawNewPassword) {
        if (token == null || token.trim().isEmpty() || rawNewPassword == null || rawNewPassword.trim().isEmpty()) {
            throw new InvalidTokenException();
        }

        final PasswordResetToken resetToken = passwordResetTokenDao
                .findValidByToken(token, LocalDateTime.now())
                .orElseThrow(InvalidTokenException::new);
        final UUID userId = resetToken.getUserId();
        final User user = userDao.findById(userId)
                .orElseThrow(InvalidTokenException::new);

        String hashedPassword = passwordEncoder.encode(rawNewPassword);
        userDao.updatePasswordHash(userId, hashedPassword);
        passwordResetTokenDao.markUsed(token, LocalDateTime.now());
        LOGGER.info("Password reset completed for user {}", userId);
        return user.getEmail();
    }
}
