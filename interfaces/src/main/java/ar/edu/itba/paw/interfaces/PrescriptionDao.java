package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Prescription;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PrescriptionDao {

    Optional<Prescription> findById(UUID id);

    List<Prescription> findAll(UUID appointmentId, UUID patientId, Boolean isBought);

    PaginatedResult<Prescription> findAllPaginated(UUID appointmentId, UUID patientId, Boolean isBought, int page, int pageSize,
            UUID medicId);

    Prescription create(Prescription prescription, UUID prescriptionFolderId);

    UUID getPrescriptionFolderId(UUID prescriptionId);

    boolean isFileOwnedByPatientUsername(UUID prescriptionId, String username);

    boolean isFileOwnedByMedicUsername(UUID prescriptionId, String username);

    boolean hasPrescriptionBetweenMedicAndPatient(UUID patientId, String medicEmail);

    Prescription update(UUID id, Prescription prescription);

    void delete(UUID id);
}
