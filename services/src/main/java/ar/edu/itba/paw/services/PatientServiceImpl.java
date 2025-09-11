package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.PatientDao;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.dto.CreateFullPatientRequestDto;
import ar.edu.itba.paw.model.dto.CreatePatientRequestDto;
import ar.edu.itba.paw.model.dto.CreateUserRequestDto;
import ar.edu.itba.paw.model.dto.PaginatedResult;
import ar.edu.itba.paw.model.dto.PatientDto;
import ar.edu.itba.paw.model.dto.UpdatePatientRequestDto;
import ar.edu.itba.paw.model.dto.UpdateUserRequestDto;
import ar.edu.itba.paw.model.dto.UserDto;
import ar.edu.itba.paw.model.exceptions.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class PatientServiceImpl implements PatientService {

        private static final Logger LOGGER = LoggerFactory.getLogger(PatientServiceImpl.class);
        private final PatientDao patientDao;
        private final UserService userService;

        @Autowired
        public PatientServiceImpl(final PatientDao patientDao, final UserService userService) {
                this.patientDao = patientDao;
                this.userService = userService;
        }

        @Override
        public PatientDto findById(final UUID id) {
                Patient patient = patientDao.findById(id);
                if (patient == null) {
                        return null;
                }
                return MapperService.buildPatientDto(patient);
        }

        @Override
        public List<PatientDto> findAll(final String affiliateNumber, final String idNumber, final String coverageName,
                        final String medicEmail) {
                List<Patient> patientList = patientDao.findAll(null, affiliateNumber, idNumber, coverageName,
                                medicEmail);
                return patientList.stream()
                                .map(MapperService::buildPatientDto)
                                .toList();
        }

        @Override
        public PaginatedResult<PatientDto> findAllPaginated(final String affiliateNumber, final String idNumber, 
                        final String coverageName, final String medicEmail, int page, int pageSize) {
                
                if (page < 1) {
                        page = 1;
                }
                if (pageSize < 1 || pageSize > 100) {
                        pageSize = 10;
                }
                
                PaginatedResult<Patient> paginatedPatients = patientDao.findAllPaginated(null, affiliateNumber, 
                                idNumber, coverageName, medicEmail, page, pageSize);
                
                List<PatientDto> patientDtos = paginatedPatients.getItems().stream()
                                .map(MapperService::buildPatientDto)
                                .toList();
                
                return new PaginatedResult<>(patientDtos, paginatedPatients.getTotalItems(), 
                                paginatedPatients.getPageSize(), paginatedPatients.getCurrentPage(), 
                                paginatedPatients.getTotalPages());
        }

        @Override
        public PatientDto create(CreatePatientRequestDto createPatientRequestDto) {

                User user = MapperService.buildUserFromDto(userService.findById(createPatientRequestDto.getUserId()));
                if (user == null) {
                        LOGGER.error("User with id {} does not exist", createPatientRequestDto.getUserId());
                        throw new UserNotFoundException(
                                        "User with id " + createPatientRequestDto.getUserId() + " does not exist");
                }
                if (!patientDao.findAll(user.getId(), null, null, null, null).isEmpty()) {
                        LOGGER.error("Patient with user id {} already exists", createPatientRequestDto.getUserId());
                        throw new DuplicateEntityException(
                                        "Patient with user id " + createPatientRequestDto.getUserId()
                                                        + " already exists");
                }

                Patient patient = new Patient(user, createPatientRequestDto.getCoverageName(),
                                createPatientRequestDto.getCoveragePlan(),
                                createPatientRequestDto.getAffiliateNumber());
                Patient createdPatient = patientDao.create(patient);
                return MapperService.buildPatientDto(createdPatient);
        }

        @Override
        public PatientDto update(UUID id, UpdatePatientRequestDto updatePatientRequestDto) {
                Patient existingPatient = patientDao.findById(id);
                if (existingPatient == null) {
                        LOGGER.error("Patient with id {} does not exist", id);
                        throw new PatientNotFoundException("Patient with id " + id + " does not exist");
                }
                existingPatient.setCoverageName(updatePatientRequestDto.getCoverageName());
                existingPatient.setCoveragePlan(updatePatientRequestDto.getCoveragePlan());
                existingPatient.setAffiliateNumber(updatePatientRequestDto.getAffiliateNumber());
                return MapperService.buildPatientDto(patientDao.update(existingPatient));
        }

        @Override
        public void delete(final UUID id) {
                patientDao.delete(id);
        }

        @Override
        public PatientDto createOrUpdatePatient(CreateFullPatientRequestDto patienteRequest) {

                /*
                 * If patient exists, update patient and user
                 * If patient does not exist,
                 * - Check if user with same ID number exists
                 * - If user exists, update user and create new patient, linking to existing
                 * user
                 * - If user does not exist, create both user and patient
                 */
                // Busco el Patient por idNumber
                List<Patient> existingPatients = patientDao.findAll(null, null, patienteRequest.getIdNumber(), null,
                                null);
                Patient existingPatient = existingPatients.isEmpty() ? null : existingPatients.get(0);
                if (existingPatient != null) {
                        UpdateUserRequestDto updateUserRequestDto = new UpdateUserRequestDto(
                                        patienteRequest.getFirstName(),
                                        patienteRequest.getLastName(),
                                        patienteRequest.getDateOfBirth(),
                                        patienteRequest.getEmail(),
                                        patienteRequest.getMobile());
                        List<UserDto> users = userService.findAll(null, existingPatient.getUser().getIdNumber(), null);
                        if (users.isEmpty()) {
                                LOGGER.error("User not found for existing patient with idNumber: {}",
                                                existingPatient.getUser().getIdNumber());
                                throw new UserNotFoundException("User not found for existing patient with idNumber: "
                                                + existingPatient.getUser().getIdNumber());
                        }
                        UUID userId = users.get(0).getId();
                        userService.update(userId, updateUserRequestDto);

                        existingPatient.setCoverageName(patienteRequest.getCoverageName());
                        existingPatient.setCoveragePlan(patienteRequest.getCoveragePlan());
                        existingPatient.setAffiliateNumber(patienteRequest.getAffiliateNumber());
                        Patient updatedPatient = patientDao.update(existingPatient);
                        return MapperService.buildPatientDto(updatedPatient);
                } else if (userService.findAll(null, patienteRequest.getIdNumber(), null).isEmpty()) {
                        CreateUserRequestDto createUserRequestDto = new CreateUserRequestDto(
                                        patienteRequest.getIdNumber(),
                                        patienteRequest.getFirstName(),
                                        patienteRequest.getLastName(),
                                        patienteRequest.getDateOfBirth(),
                                        patienteRequest.getEmail(),
                                        patienteRequest.getMobile());
                        UserDto newUser = userService.create(createUserRequestDto);
                        Patient newPatient = new Patient(MapperService.buildUserFromDto(newUser),
                                        patienteRequest.getCoverageName(),
                                        patienteRequest.getCoveragePlan(), patienteRequest.getAffiliateNumber());
                        Patient createdPatient = patientDao.create(newPatient);
                        return MapperService.buildPatientDto(createdPatient);
                } else {
                        List<UserDto> existingUsers = userService.findAll(null, patienteRequest.getIdNumber(), null);
                        if (existingUsers.isEmpty()) {
                                LOGGER.error("User should exist but was not found with idNumber: {}",
                                                patienteRequest.getIdNumber());
                                throw new IllegalStateException(
                                                "User should exist but was not found with idNumber: "
                                                                + patienteRequest.getIdNumber());
                        }
                        UserDto existingUser = existingUsers.get(0);
                        UpdateUserRequestDto updateUserRequestDto = new UpdateUserRequestDto(
                                        patienteRequest.getFirstName(),
                                        patienteRequest.getLastName(),
                                        patienteRequest.getDateOfBirth(),
                                        patienteRequest.getEmail(),
                                        patienteRequest.getMobile());
                        userService.update(existingUser.getId(), updateUserRequestDto);
                        Patient newPatient = new Patient(MapperService.buildUserFromDto(existingUser),
                                        patienteRequest.getCoverageName(), patienteRequest.getCoveragePlan(),
                                        patienteRequest.getAffiliateNumber());
                        Patient createdPatient = patientDao.create(newPatient);
                        return MapperService.buildPatientDto(createdPatient);
                }

        }

}
