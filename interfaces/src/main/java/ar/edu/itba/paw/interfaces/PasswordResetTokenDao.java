package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.PasswordResetToken;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface PasswordResetTokenDao {
    void create(UUID userId, String token, LocalDateTime expiresAt);
    Optional<PasswordResetToken> findValidByToken(String token, LocalDateTime now);
    boolean markUsedIfValid(String token, LocalDateTime usedAt);
    void invalidateUnused(UUID userId, LocalDateTime usedAt);
    void deleteExpired(LocalDateTime now);
}
