package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.RequestPrescription;
import ar.edu.itba.paw.model.RequestPrescriptionStatus;

import java.util.Optional;
import java.util.UUID;

public interface RequestPrescriptionDao {

    Optional<RequestPrescription> findById(UUID id);

    Optional<RequestPrescription> findByIdForUpdate(UUID id);

    PaginatedResult<RequestPrescription> findAll(UUID patientId, UUID medicId, UUID oldPrescriptionId, RequestPrescriptionStatus status, int page, int pageSize);

    PaginatedResult<RequestPrescription> findApprovedAndRejectedPaginated(UUID patientId,
                                                                          UUID medicId,
                                                                          int page,
                                                                          int pageSize);
    RequestPrescription create(UUID oldPrescriptionId, UUID patientId, UUID medicId, String patientReason);

    int count(UUID patientId, UUID medicId, RequestPrescriptionStatus status);

    RequestPrescription approveRequest(UUID id, UUID newPrescriptionId, String doctorNotes);

    RequestPrescription rejectRequest(UUID id, String doctorNotes);

    boolean existsPendingForPrescription(UUID oldPrescriptionId, UUID patientId);

}
