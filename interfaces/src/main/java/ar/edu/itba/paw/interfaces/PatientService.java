package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.dto.CreateFullPatientRequestDto;
import ar.edu.itba.paw.model.dto.CreatePatientRequestDto;
import ar.edu.itba.paw.model.dto.PatientDto;
import ar.edu.itba.paw.model.dto.UpdatePatientRequestDto;

import java.util.List;
import java.util.UUID;

public interface PatientService {
    PatientDto findById(UUID id);

    List<PatientDto> findAll(String affiliateNumber, String idNumber, String coverageName, String medicEmail);

    PatientDto create(CreatePatientRequestDto createPatientRequestDto);

    PatientDto update(UUID id, UpdatePatientRequestDto updatePatientRequestDto);

    void delete(UUID id);

    PatientDto createOrUpdatePatient(CreateFullPatientRequestDto createFullPatientRequestDto);
}
