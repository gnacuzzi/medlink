package ar.edu.itba.paw.interfaces;

import java.util.Objects;
import java.util.UUID;

/**
 * Transport-independent identity used by application services for ownership checks.
 */
public final class AuthenticatedActor {

    public enum Role {
        MEDIC,
        PATIENT
    }

    private final UUID roleId;
    private final Role role;

    public AuthenticatedActor(final UUID roleId, final Role role) {
        this.roleId = Objects.requireNonNull(roleId, "roleId");
        this.role = Objects.requireNonNull(role, "role");
    }

    public UUID getRoleId() {
        return roleId;
    }

    public Role getRole() {
        return role;
    }
}
