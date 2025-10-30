package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Prescription;

import java.util.List;
import java.util.UUID;

public interface PrescriptionService {

    Prescription findById(UUID id);

    List<Prescription> findAll(UUID appointmentId, UUID patientId, Boolean isBought);

    PaginatedResult<Prescription> findAllPaginated(UUID appointmentId, UUID patientId, Boolean isBought, int page, int pageSize,
                                                   UUID medicId);

    Prescription create(final UUID patientId, UUID medicId, String description, String frequency, List<File> prescriptionFiles,
                               UUID appointmentId);

    Prescription createFromExistingFolder(final UUID patientId, UUID medicId, String description, String frequency,
                                          final UUID existingFolderId, UUID appointmentId);
    boolean isOwnedByPatientUsername(UUID prescriptionId, String username);

    boolean isOwnedByMedicUsername(UUID prescriptionId, String username);

    boolean isFileOwnedByPatientUsername(UUID fileId, String username);

    boolean isFileOwnedByMedicUsername(UUID fileId, String username);

    boolean hasPrescriptionBetweenMedicAndPatient(UUID patientId, String medicEmail);


    Prescription update(UUID id, String description, String frequency);
    void delete(UUID id);

}
