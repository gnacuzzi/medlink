package ar.edu.itba.paw.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class PasswordResetToken {
    private String token;
    private UUID userId;  // Agregado para facilitar operaciones JDBC
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private LocalDateTime usedAt;

    public PasswordResetToken(){

    }

    public PasswordResetToken(String token, User user,
                              LocalDateTime createdAt,
                              LocalDateTime expiresAt,
                              LocalDateTime usedAt) {
        this.token = token;
        this.userId = user != null ? user.getId() : null;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.usedAt = usedAt;
    }

    public String getToken() {
        return token;
    }


    public UUID getUserId() {
        return userId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public LocalDateTime getUsedAt() {
        return usedAt;
    }

    public void setToken(String token) {
        this.token = token;
    }


    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public void setUsedAt(LocalDateTime usedAt) {
        this.usedAt = usedAt;
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    public boolean isUsed() {
        return usedAt != null;
    }
}
