package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.dto.PatientRow;

import java.util.List;
import java.util.UUID;

public interface PatientDao {
    PatientRow findById(UUID id);

    PatientRow findByUserId(UUID userId);

    PatientRow findByAfiliateNumber(String afiliateNumber);

    List<PatientRow> findByCoverageName(String coverageName);

    List<PatientRow> findAll();

    PatientRow create(UUID userId, String coverageName, String coveragePlan, String afiliateNumber);

    PatientRow update(PatientRow patientRow);

    void delete(UUID id);
}
