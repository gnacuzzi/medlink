package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Patient;

import java.util.List;
import java.util.UUID;

public interface PatientService {
    Patient findById(UUID id);

    Patient findByUserId(UUID userId);

    Patient findByAfiliateNumber(String afiliateNumber);

    List<Patient> findByCoverageName(String coverageName);

    List<Patient> findAll();

    Patient create(UUID userId, String coverageName, String coveragePlan, String afiliateNumber);

    Patient update(Patient patient);

    void delete(UUID id);
}
