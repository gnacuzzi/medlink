package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.model.exceptions.ForbiddenOperationException;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Single adapter from Spring Security's principal to application identities.
 */
public final class ApiSecurityContext {

    private ApiSecurityContext() {
    }

    public static PawUserDetails principal() {
        final PawUserDetails principal = principalOrNull();
        if (principal == null) {
            throw new InvalidParameterException("Authenticated user not available");
        }
        return principal;
    }

    public static PawUserDetails principalOrNull() {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof PawUserDetails)) {
            return null;
        }
        return (PawUserDetails) authentication.getPrincipal();
    }

    public static AuthenticatedActor actor() {
        final PawUserDetails principal = principal();
        return actor(principal);
    }

    public static AuthenticatedActor actorOrForbidden() {
        final PawUserDetails principal = principalOrNull();
        if (principal == null) {
            throw new ForbiddenOperationException();
        }
        return actor(principal);
    }

    private static AuthenticatedActor actor(final PawUserDetails principal) {
        if (principal.isMedic()) {
            return new AuthenticatedActor(principal.getRoleId(), AuthenticatedActor.Role.MEDIC);
        }
        if (principal.isPatient()) {
            return new AuthenticatedActor(principal.getRoleId(), AuthenticatedActor.Role.PATIENT);
        }
        throw new ForbiddenOperationException();
    }

    public static AuthenticatedActor medicActor() {
        final AuthenticatedActor actor = actor();
        if (actor.getRole() != AuthenticatedActor.Role.MEDIC) {
            throw new ForbiddenOperationException();
        }
        return actor;
    }

    public static AuthenticatedActor patientActor() {
        final AuthenticatedActor actor = actor();
        if (actor.getRole() != AuthenticatedActor.Role.PATIENT) {
            throw new ForbiddenOperationException();
        }
        return actor;
    }
}
