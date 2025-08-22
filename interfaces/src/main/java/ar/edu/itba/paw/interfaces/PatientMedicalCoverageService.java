package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.PatientMedicalCoverage;

import java.util.List;
import java.util.UUID;

public interface PatientMedicalCoverageService {
    PatientMedicalCoverage findById(UUID id);

    PatientMedicalCoverage findByAfiliateNumber(String afiliateNumber);

    List<PatientMedicalCoverage> findAll();

    PatientMedicalCoverage create(String name, String plan, String afiliateNumber);

    PatientMedicalCoverage update(PatientMedicalCoverage coverage);

    void delete(UUID id);
}
