package ar.edu.itba.paw.interfaces;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Transport-independent principal used to issue authentication tokens.
 */
public final class AuthenticationPrincipal {
    private final UUID userId;
    private final UUID resourceId;
    private final String username;
    private final String credentialVersion;
    private final List<String> authorities;

    public AuthenticationPrincipal(final UUID userId, final UUID resourceId,
                                   final String username,
                                   final String credentialVersion,
                                   final List<String> authorities) {
        this.userId = Objects.requireNonNull(userId, "userId");
        this.resourceId = Objects.requireNonNull(resourceId, "resourceId");
        this.username = Objects.requireNonNull(username, "username");
        this.credentialVersion = Objects.requireNonNull(credentialVersion, "credentialVersion");
        this.authorities = authorities == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(authorities));
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getResourceId() {
        return resourceId;
    }

    public String getUsername() {
        return username;
    }

    public String getCredentialVersion() {
        return credentialVersion;
    }

    public List<String> getAuthorities() {
        return authorities;
    }
}
