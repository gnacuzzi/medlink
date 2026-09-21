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
    private final UUID resourceId;
    private final String username;
    private final List<String> authorities;

    public AuthenticationPrincipal(final UUID resourceId,
                                   final String username,
                                   final List<String> authorities) {
        this.resourceId = Objects.requireNonNull(resourceId, "resourceId");
        this.username = Objects.requireNonNull(username, "username");
        this.authorities = authorities == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(authorities));
    }

    public UUID getResourceId() {
        return resourceId;
    }

    public String getUsername() {
        return username;
    }

    public List<String> getAuthorities() {
        return authorities;
    }
}
