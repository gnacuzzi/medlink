package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.PaginatedResult;

import java.util.List;
import java.util.UUID;

public interface PatientDao {
    Patient findByUserId(UUID userId);

    Patient findById(UUID id);

    Patient findByEmail(String email);

    Patient findByUserId(UUID userId);

    List<Patient> findAll(UUID userId, String affiliateNumber, String idNumber, String coverageName, String medicEmail);

    PaginatedResult<Patient> findAllPaginated(UUID userId, String affiliateNumber, String idNumber, String coverageName,
            String medicEmail, int page, int pageSize);

    Patient create(Patient patient);

    Patient update(Patient patient);

    void delete(UUID id);
}
