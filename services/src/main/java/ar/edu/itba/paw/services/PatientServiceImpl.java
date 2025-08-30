package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.PatientDao;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.PatientComplete;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.dto.CreateFullPatientRequestDto;
import ar.edu.itba.paw.model.dto.CreatePatientRequestDto;
import ar.edu.itba.paw.model.dto.CreateUserRequestDto;
import ar.edu.itba.paw.model.dto.PatientDto;
import ar.edu.itba.paw.model.dto.UpdatePatientRequestDto;
import ar.edu.itba.paw.model.dto.UpdateUserRequestDto;
import ar.edu.itba.paw.model.dto.UserDto;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class PatientServiceImpl implements PatientService {
    private final PatientDao patientDao;
    private final UserService userService;

    @Autowired
    public PatientServiceImpl(final PatientDao patientDao, final UserService userService) {
        this.patientDao = patientDao;
        this.userService = userService;
    }

    @Override
    public PatientDto findById(final UUID id) {
        PatientComplete patientComplete = patientDao.findById(id);
        return buildPatientDtoFromComplete(patientComplete);
    }

    @Override
    public List<PatientDto> findAll(final String affiliateNumber, final String idNumber, final String coverageName, final String medicEmail) {
        List<PatientComplete> patientCompleteList = patientDao.findAll(null, affiliateNumber, idNumber, coverageName, medicEmail);
        return patientCompleteList.stream()
                .map(this::buildPatientDtoFromComplete)
                .toList();
    }

    @Override
    public PatientDto create(CreatePatientRequestDto createPatientRequestDto) {

        User user = buildUserFromDto(userService.findById(createPatientRequestDto.getUserId()));
        if (user == null) {
            throw new IllegalArgumentException("User with id " + createPatientRequestDto.getUserId() + " does not exist");
        }
        if (!patientDao.findAll(user.getId(), null, null, null, null).isEmpty()) {
            throw new IllegalArgumentException("Patient with user id " + createPatientRequestDto.getUserId() + " already exists");
        }

        Patient patient = new Patient(user, createPatientRequestDto.getCoverageName(), createPatientRequestDto.getCoveragePlan(), createPatientRequestDto.getAffiliateNumber());
        PatientComplete patientComplete = patientDao.create(patient);
        return buildPatientDtoFromComplete(patientComplete);
    }

    @Override
    public PatientDto update(UUID id, UpdatePatientRequestDto updatePatientRequestDto) {
        PatientComplete existingPatient = patientDao.findById(id);
        if (existingPatient == null) {
            throw new IllegalArgumentException("Patient with id " + id + " does not exist");
        }
        Patient patientToUpdate = buildPatientFromComplete(existingPatient);
        patientToUpdate.setCoverageName(updatePatientRequestDto.getCoverageName());
        patientToUpdate.setCoveragePlan(updatePatientRequestDto.getCoveragePlan());
        patientToUpdate.setAffiliateNumber(updatePatientRequestDto.getAffiliateNumber());
        return buildPatientDtoFromComplete(patientDao.update(patientToUpdate));
    }

    @Override
    public void delete(final UUID id) {
        patientDao.delete(id);
    }

    // TODO: Move to a Mapper class if needed elsewhere
    private Patient buildPatientFromComplete(PatientComplete patientComplete) {
        if (patientComplete == null) return null;
        
        User user = new User(patientComplete.getIdNumber(), patientComplete.getFirstName(), 
                           patientComplete.getLastName(),patientComplete.getDateOfBirth(), patientComplete.getEmail(), 
                           patientComplete.getMobile(), patientComplete.getPasswordHash());
        
        Patient patient = new Patient(user, patientComplete.getCoverageName(), 
                                    patientComplete.getCoveragePlan(), patientComplete.getAffiliateNumber());
        patient.setId(patientComplete.getId());
        patient.setCreatedAt(patientComplete.getCreatedAt());
        patient.setUpdatedAt(patientComplete.getUpdatedAt());
        
        return patient;
    }

    // TODO: Move to a Mapper class if needed elsewhere
    private PatientDto buildPatientDtoFromComplete(PatientComplete patientComplete) {
        if (patientComplete == null) return null;

        return new PatientDto(patientComplete.getId(), patientComplete.getIdNumber(),
                patientComplete.getFirstName(), patientComplete.getLastName(),
                patientComplete.getDateOfBirth(), patientComplete.getEmail(),
                patientComplete.getMobile(), patientComplete.getCoverageName(),
                patientComplete.getCoveragePlan(), patientComplete.getAffiliateNumber());
    }

    // ASK: No sé qué hacer con la password, momentaneamente hay que hardcodearla/dejarla nula, no sé cómo implemento las cosas
    @Override
    public PatientDto createOrUpdatePatient(CreateFullPatientRequestDto patienteRequest) {
        
        /*
        * If patient exists, update patient and user
        * If patient does not exist,
        *  - Check if user with same ID number exists
        *     - If user exists, update user and create new patient, linking to existing user
        *     - If user does not exist, create both user and patient
        */
        // Busco el Patient por idNumber
        List<PatientComplete> existingPatients = patientDao.findAll(null, null, patienteRequest.getIdNumber(), null, null);
        PatientComplete existingPatient = existingPatients.isEmpty() ? null : existingPatients.get(0);
        if (existingPatient != null) {
            UpdateUserRequestDto updateUserRequestDto = new UpdateUserRequestDto(
                    patienteRequest.getFirstName(),
                    patienteRequest.getLastName(),
                    patienteRequest.getDateOfBirth(),
                    patienteRequest.getEmail(),
                    patienteRequest.getMobile(),
                    patienteRequest.getPassword()
            );
            List<UserDto> users = userService.findAll(null, existingPatient.getIdNumber());
            if (users.isEmpty()) {
                throw new IllegalStateException("User not found for existing patient with idNumber: " + existingPatient.getIdNumber());
            }
            UUID userId = users.get(0).getId();
            userService.update(userId, updateUserRequestDto);

            Patient patienteToUpdate = buildPatientFromComplete(existingPatient);
            patientDao.update(patienteToUpdate);
            return buildPatientDtoFromComplete(existingPatient);
        } else if(userService.findAll(null, patienteRequest.getIdNumber()).isEmpty()) {
            CreateUserRequestDto createUserRequestDto = new CreateUserRequestDto(
                    patienteRequest.getIdNumber(),
                    patienteRequest.getFirstName(),
                    patienteRequest.getLastName(),
                    patienteRequest.getDateOfBirth(),
                    patienteRequest.getEmail(),
                    patienteRequest.getMobile(),
                    patienteRequest.getPassword()
            );
            UserDto newUser = userService.create(createUserRequestDto);
            Patient newPatient = new Patient(buildUserFromDto(newUser), patienteRequest.getCoverageName(), patienteRequest.getCoveragePlan(), patienteRequest.getAffiliateNumber());
            PatientComplete createdPatient = patientDao.create(newPatient);
            return buildPatientDtoFromComplete(createdPatient);
        } else {
            List<UserDto> existingUsers = userService.findAll(null, patienteRequest.getIdNumber());
            if (existingUsers.isEmpty()) {
                throw new IllegalStateException("User should exist but was not found with idNumber: " + patienteRequest.getIdNumber());
            }
            UserDto existingUser = existingUsers.get(0);
            UpdateUserRequestDto updateUserRequestDto = new UpdateUserRequestDto(
                    patienteRequest.getFirstName(),
                    patienteRequest.getLastName(),
                    patienteRequest.getDateOfBirth(),
                    patienteRequest.getEmail(),
                    patienteRequest.getMobile(),
                    patienteRequest.getPassword()
            );
            userService.update(existingUser.getId(), updateUserRequestDto);
            Patient newPatient = new Patient(buildUserFromDto(existingUser), patienteRequest.getCoverageName(), patienteRequest.getCoveragePlan(), patienteRequest.getAffiliateNumber());
            PatientComplete createdPatient = patientDao.create(newPatient);
            return buildPatientDtoFromComplete(createdPatient);
        }

    }

    // TODO: cuando mueva los mappers, usarlos de ahí
    private User buildUserFromDto(UserDto userDto) {
        if (userDto == null) return null;
        User user = new User(userDto.getIdNumber(), userDto.getFirstName(), userDto.getLastName(), userDto.getDateOfBirth(), userDto.getEmail(), userDto.getMobile(), null);
        user.setId(userDto.getId());
        return user;
    }

}
