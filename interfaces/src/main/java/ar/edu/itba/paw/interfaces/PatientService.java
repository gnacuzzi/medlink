package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.dto.CreateFullPatientRequestDto;
import ar.edu.itba.paw.model.dto.CreatePatientRequestDto;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.dto.PaginatedResult;
import ar.edu.itba.paw.model.dto.UpdatePatientRequestDto;

import java.util.List;
import java.util.UUID;

public interface PatientService {
    Patient findById(UUID id);

    List<Patient> findAll(String affiliateNumber, String idNumber, String coverageName, String medicEmail);

    PaginatedResult<Patient> findAllPaginated(String affiliateNumber, String idNumber, String coverageName, String medicEmail, int page, int pageSize);

    Patient create(CreatePatientRequestDto createPatientRequestDto);

    Patient update(UUID id, UpdatePatientRequestDto updatePatientRequestDto);

    void delete(UUID id);

    Patient createOrUpdatePatient(CreateFullPatientRequestDto createFullPatientRequestDto);
}
