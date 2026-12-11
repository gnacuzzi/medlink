package ar.edu.itba.paw.interfaces;

import java.util.function.Predicate;

import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.PatientFilter;
import ar.edu.itba.paw.model.PatientStats;
import ar.edu.itba.paw.model.PaginatedResult;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface PatientService {

        Optional<Patient> findByUserId(UUID userId);

        Optional<Patient> findById(UUID id);

        Optional<Patient> findByEmail(String email);

        /**
         * The actor role ID may be absent when authentication provides only a username.
         */
        boolean canViewSensitiveData(UUID patientId, AuthenticatedActor.Role role, UUID actorRoleId, String username);

        Optional<Patient> findByAffiliateNumber(String affiliateNumber);

        PaginatedResult<Patient> findAll(PatientFilter filter);

        PaginatedResult<Patient> findAll(String name, String affiliateNumber, String idNumber, String coverageName,
                        int page, int pageSize);

        Patient update(UUID id, String coverageName, String coveragePlan, String affiliateNumber);

        boolean isAffiliateNumberInUse(String affiliateNumber, UUID excludePatientId);

        Patient createOrUpdatePatient(String idNumber, String firstName, String lastName, LocalDate dateOfBirth,
                        String email, String mobile, String coverageName, String coveragePlan, String affiliateNumber,
                        String password, String locale);

        Patient create(CreatePatientCommand command);

        Patient update(UpdatePatientCommand command, AuthenticatedActor actor, Predicate<Patient> versionMatches);

        PatientStats getStats(UUID patientId);
}
