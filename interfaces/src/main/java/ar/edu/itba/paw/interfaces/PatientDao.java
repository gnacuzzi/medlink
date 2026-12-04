package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.PatientStats;
import ar.edu.itba.paw.model.PaginatedResult;

import java.util.Optional;
import java.util.UUID;

public interface PatientDao {
    Optional<Patient> findByUserId(UUID userId);

    Optional<Patient> findById(UUID id);

    Optional<Patient> findByIdForUpdate(UUID id);

    void refreshAfterUpdate(Patient patient);

    Optional<Patient> findDetailById(UUID id);

    Optional<Patient> findByEmail(String email);

    Optional<Patient> findByAffiliateNumber(String affiliateNumber);

    PaginatedResult<Patient> findAll(UUID userId, String name, String affiliateNumber, String idNumber, String coverageName,
            int page, int pageSize);

    Patient create(UUID userId, String coverageName, String coveragePlan, String affiliateNumber);

    Patient update(UUID id, String coverageName, String coveragePlan, String affiliateNumber);

    boolean isAffiliateNumberTaken(String affiliateNumber, UUID excludePatientId);

    Optional<PatientStats> getStats(UUID patientId);
}
