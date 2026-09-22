package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.model.exceptions.ForbiddenOperationException;

import java.util.UUID;

final class ClinicalDataAuthorization {

    private ClinicalDataAuthorization() {
    }

    static UUID scope(final UUID requestedId,
                      final AuthenticatedActor actor,
                      final AuthenticatedActor.Role ownerRole) {
        requireActor(actor);
        if (actor.getRole() != ownerRole) {
            return requestedId;
        }
        if (requestedId != null && !requestedId.equals(actor.getRoleId())) {
            throw new ForbiddenOperationException("Clinical data belongs to another user");
        }
        return actor.getRoleId();
    }

    static void requireAccess(final UUID patientId,
                              final UUID medicId,
                              final AuthenticatedActor actor) {
        requireActor(actor);
        final boolean allowed = actor.getRole() == AuthenticatedActor.Role.PATIENT
                ? actor.getRoleId().equals(patientId)
                : actor.getRole() == AuthenticatedActor.Role.MEDIC
                && actor.getRoleId().equals(medicId);
        if (!allowed) {
            throw new ForbiddenOperationException("Clinical data belongs to another user");
        }
    }

    static void requireActor(final AuthenticatedActor actor) {
        if (actor == null || actor.getRoleId() == null || actor.getRole() == null) {
            throw new ForbiddenOperationException();
        }
    }
}
