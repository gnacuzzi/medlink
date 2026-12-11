package ar.edu.itba.paw.persistence.utils;

import javax.persistence.EntityManager;
import javax.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;

public final class RowLocks {

    private RowLocks() {
    }

    public static <T> Optional<T> findByIdForUpdate(final EntityManager em, final Class<T> type, final UUID id) {
        final String entityName = em.getMetamodel().entity(type).getName();
        final Optional<T> result = em.createQuery("SELECT e FROM " + entityName + " e WHERE e.id = :id", type)
                .setParameter("id", id)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList().stream().findFirst();
        // Authorization may have loaded the entity into the request's persistence context.
        result.ifPresent(entity -> em.refresh(entity, LockModeType.PESSIMISTIC_WRITE));
        return result;
    }
}
