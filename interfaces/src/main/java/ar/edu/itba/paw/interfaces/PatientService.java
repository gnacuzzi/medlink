package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.PaginatedResult;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PatientService {

        Optional<Patient> findByUserId(UUID userId);

        Optional<Patient> findById(UUID id);

        List<Patient> findAll(String affiliateNumber, String idNumber, String coverageName);

        Optional<Patient> findByEmail(String email);

        PaginatedResult<Patient> findAllPaginated(String affiliateNumber, String idNumber, String coverageName,
                        int page, int pageSize);

        Patient create(UUID userId, String coverageName, String coveragePlan, String affiliateNumber);

        Patient update(UUID id, String coverageName, String coveragePlan, String affiliateNumber);

        void delete(UUID id);

        Patient createOrUpdatePatient(String idNumber, String firstName, String lastName, LocalDate dateOfBirth,
                        String email, String mobile, String coverageName, String coveragePlan, String affiliateNumber,
                        String password, String locale);
}
