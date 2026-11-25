package ar.edu.itba.paw.interfaces;

import java.time.LocalDateTime;
import java.util.function.Predicate;

import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.RequestPrescription;
import ar.edu.itba.paw.model.RequestPrescriptionFilter;
import ar.edu.itba.paw.model.RequestPrescriptionStatus;

import java.util.Optional;
import java.util.UUID;

public interface RequestPrescriptionService {
    RequestPrescription requestRefill(CreateRequestPrescriptionCommand command, AuthenticatedActor actor);

    RequestPrescription update(UpdateRequestPrescriptionCommand command, AuthenticatedActor actor, Predicate<LocalDateTime> versionMatches);

    PaginatedResult<RequestPrescription> findAll(RequestPrescriptionFilter filter);

    PaginatedResult<RequestPrescription> findAll(RequestPrescriptionFilter filter, AuthenticatedActor actor);

    PaginatedResult<RequestPrescription> findAll(UUID patientId,
                                                 UUID medicId,
                                                 UUID oldPrescriptionId,
                                                 RequestPrescriptionStatus status,
                                                 int page,
                                                 int pageSize);

    Optional<RequestPrescription> findById(UUID id);

    Optional<RequestPrescription> findById(UUID id, AuthenticatedActor actor);

    int countRequests(UUID patientId,
                      UUID medicId,
                      RequestPrescriptionStatus status);

    boolean hasPendingRequestForPrescription(UUID oldPrescriptionId, UUID patientId);

    boolean canMedicAccessByUsername(UUID requestId, String username);

    boolean canPatientAccessByUsername(UUID requestId, String username);

}
