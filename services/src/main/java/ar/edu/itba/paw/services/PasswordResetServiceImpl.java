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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class PasswordResetServiceImpl implements PasswordResetService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PasswordResetServiceImpl.class);

    private final PasswordResetTokenDao passwordResetTokenDao;
    private final UserDao userDao;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    private final ApplicationUrlBuilder applicationUrls;

    @Autowired
    public PasswordResetServiceImpl(PasswordResetTokenDao passwordResetTokenDao,
            UserDao userDao,
            EmailService emailService,
            PasswordEncoder passwordEncoder,
            ApplicationUrlBuilder applicationUrls) {
        this.passwordResetTokenDao = passwordResetTokenDao;
        this.userDao = userDao;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
        this.applicationUrls = applicationUrls;
    }

    @Transactional
    @Override
    public void requestReset(String email) {
        // Serialize link creation and password resets for this account.
        Optional<User> userOpt = userDao.findByEmail(email)
                .flatMap(user -> userDao.findByIdForUpdate(user.getId()))
                .filter(user -> user.getEmail().equalsIgnoreCase(email.trim()));
        if (!userOpt.isPresent()) {
            // La respuesta HTTP es deliberadamente idéntica para emails registrados y desconocidos.
            return;
        }
        User user = userOpt.get();

        passwordResetTokenDao.deleteExpired(LocalDateTime.now());

        String token = UUID.randomUUID().toString();
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(24);

        passwordResetTokenDao.create(user.getId(), token, expiresAt);
        String resetUrl = applicationUrls.passwordReset(token);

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
        final User user = userDao.findByIdForUpdate(userId)
                .orElseThrow(InvalidTokenException::new);

        String hashedPassword = passwordEncoder.encode(rawNewPassword);
        final LocalDateTime resetAt = LocalDateTime.now();
        if (!passwordResetTokenDao.markUsedIfValid(token, resetAt)) {
            throw new InvalidTokenException();
        }
        userDao.updatePasswordHash(userId, hashedPassword);
        passwordResetTokenDao.invalidateUnused(userId, resetAt);
        LOGGER.info("Password reset completed for user {}", userId);
        return user.getEmail();
    }
}
