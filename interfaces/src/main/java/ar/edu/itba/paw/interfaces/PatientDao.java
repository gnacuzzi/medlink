package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.dto.PaginatedResult;

import java.util.List;
import java.util.UUID;

public interface PatientDao {
    Patient findById(UUID id);

    List<Patient> findAll(UUID userId, String affiliateNumber, String idNumber, String coverageName, String medicEmail);

    PaginatedResult<Patient> findAllPaginated(UUID userId, String affiliateNumber, String idNumber, String coverageName, String medicEmail, int page, int pageSize);

    Patient create(Patient patient);

    Patient update(Patient patient);

    void delete(UUID id);
}
