package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.dto.CreateFullPatientRequestDto;
import ar.edu.itba.paw.model.dto.CreatePatientRequestDto;
import ar.edu.itba.paw.model.dto.PatientDto;
import ar.edu.itba.paw.model.dto.UpdatePatientRequestDto;

import java.util.List;
import java.util.UUID;

public interface PatientService {
    PatientDto findById(UUID id);

    PatientDto findByAffiliateNumber(String affiliateNumber);

    List<PatientDto> findAll(String affiliateNumber, String idNumber, String coverageName, String medicEmail);

    /*
     * Crea un paciente a partir de un usuario ya existente (solo los campos coverageName, coveragePlan y affiliateNumber)
     */
    PatientDto create(CreatePatientRequestDto createPatientRequestDto);

    /*
     * Actualiza un paciente existente (solo los campos coverageName, coveragePlan y affiliateNumber)
     */
    PatientDto update(UUID id, UpdatePatientRequestDto updatePatientRequestDto);
    // ASK: el id es de patient o de user?

    /*
     * Elimina un paciente existente, solo el paciente, no el usuario
     */
    void delete(UUID id);
    // ASK: Debería siquiera existir?

    /*
     * Crea o actualiza el paciente y el usuario asociado
     * Dependiendo de si ya existe usuario y/o paciente crea o actualiza ambos
     */
    PatientDto createOrUpdatePatient(CreateFullPatientRequestDto createFullPatientRequestDto);
}
