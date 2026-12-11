package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Prescription;
import ar.edu.itba.paw.model.PrescriptionFilter;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PrescriptionService {

    Optional<Prescription> findById(UUID id);

    Optional<Prescription> findById(UUID id, AuthenticatedActor actor);

    PaginatedResult<Prescription> findAll(PrescriptionFilter filter);

    PaginatedResult<Prescription> findAll(PrescriptionFilter filter, AuthenticatedActor actor);

    PaginatedResult<Prescription> findAll(UUID appointmentId, UUID patientId, Boolean isBought, int page, int pageSize,
                                                   UUID medicId);

    Prescription create(final UUID patientId, UUID medicId, String description, String frequency, List<File> prescriptionFiles,
                               UUID appointmentId);

    Prescription create(CreatePrescriptionCommand command, AuthenticatedActor actor);

    boolean isOwnedByPatientUsername(UUID prescriptionId, String username);

    boolean isOwnedByMedicUsername(UUID prescriptionId, String username);

    boolean isFileOwnedByPatientUsername(UUID fileId, String username);

    boolean isFileOwnedByMedicUsername(UUID fileId, String username);

    boolean hasPrescriptionBetweenMedicAndPatient(UUID patientId, String medicEmail);
}
