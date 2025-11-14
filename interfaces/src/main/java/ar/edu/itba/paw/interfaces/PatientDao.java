package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.PaginatedResult;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PatientDao {
    Optional<Patient> findByUserId(UUID userId);

    Optional<Patient> findById(UUID id);

    Optional<Patient> findByEmail(String email);

    List<Patient> findAll(UUID userId, String affiliateNumber, String idNumber, String coverageName);

    PaginatedResult<Patient> findAllPaginated(UUID userId, String affiliateNumber, String idNumber, String coverageName,
            int page, int pageSize);

    Patient create(Patient patient);

    Patient update(Patient patient);

    void delete(UUID id);
}
