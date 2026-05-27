package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.RequestPrescription;
import ar.edu.itba.paw.model.RequestPrescriptionFilter;
import ar.edu.itba.paw.model.RequestPrescriptionStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RequestPrescriptionService {
    RequestPrescription requestRefill(UUID oldPrescriptionId, UUID patientId, String patientReason);

    PaginatedResult<RequestPrescription> findAll(RequestPrescriptionFilter filter);

    PaginatedResult<RequestPrescription> findAll(UUID patientId,
                                                 UUID medicId,
                                                 UUID oldPrescriptionId,
                                                 RequestPrescriptionStatus status,
                                                 int page,
                                                 int pageSize);

    PaginatedResult<RequestPrescription> findApprovedAndRejectedPaginated(UUID patientId,
                                                          UUID medicId,
                                                          int page,
                                                          int pageSize);
    Optional<RequestPrescription> findById(UUID id);

    RequestPrescription approve(UUID requestId,
                                String description,
                                String frequency,
                                String doctorNotes,
                                List<File> prescriptionFiles);

    void reject(UUID requestId, String doctorNotes);

    int countRequests(UUID patientId,
                      UUID medicId,
                      RequestPrescriptionStatus status);

    boolean hasPendingRequestForPrescription(UUID oldPrescriptionId, UUID patientId);

    boolean canMedicAccessByUsername(UUID requestId, String username);

    boolean canPatientAccessByUsername(UUID requestId, String username);

}
