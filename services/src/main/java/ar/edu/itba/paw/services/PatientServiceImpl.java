package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.PatientDao;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.exceptions.*;
import ar.edu.itba.paw.model.exceptions.DataInconsistencyException;

import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

        @Transactional(readOnly = true)
        @Override
        public Patient findByUserId(final UUID userId) {
                return patientDao.findByUserId(userId);
        }

        @Transactional(readOnly = true)
        @Override
        public Patient findById(final UUID id) {
                return patientDao.findById(id);
        }

        @Transactional(readOnly = true)
        @Override
        public Patient findByEmail(String email) {
                return patientDao.findByEmail(email);
        }

        @Transactional(readOnly = true)
        @Override
        public List<Patient> findAll(final String affiliateNumber, final String idNumber, final String coverageName,
                        final String medicEmail) {
                return patientDao.findAll(null, affiliateNumber, idNumber, coverageName, medicEmail);
        }

        @Transactional(readOnly = true)
        @Override
        public PaginatedResult<Patient> findAllPaginated(final String affiliateNumber, final String idNumber,
                        final String coverageName, final String medicEmail, int page, int pageSize) {

                if (page < 1) {
                        page = 1;
                }
                if (pageSize < 1 || pageSize > 100) {
                        pageSize = 10;
                }

                return patientDao.findAllPaginated(null, affiliateNumber,
                                idNumber, coverageName, medicEmail, page, pageSize);
        }

        @Transactional
        @Override
        public Patient create(UUID userId, String coverageName, String coveragePlan, String affiliateNumber) {

                User user = userService.findById(userId);
                if (user == null) {
                        LOGGER.error("User with id {} does not exist", userId);
                        throw new UserNotFoundException(
                                        "User with id " + userId + " does not exist");
                }
                if (!patientDao.findAll(user.getId(), null, null, null, null).isEmpty()) {
                        LOGGER.error("Patient with user id {} already exists", userId);
                        throw new DuplicateEntityException(
                                        "Patient with user id " + userId
                                                        + " already exists");
                }

                // Trim affiliate number if not null
                String trimmedAffiliateNumber = affiliateNumber != null ? affiliateNumber.trim() : null;

                Patient patient = new Patient(user, coverageName, coveragePlan, trimmedAffiliateNumber);
                return patientDao.create(patient);
        }

        @Transactional
        @Override
        public Patient update(UUID id, String coverageName, String coveragePlan, String affiliateNumber) {
                Patient existingPatient = patientDao.findById(id);
                if (existingPatient == null) {
                        LOGGER.error("Patient with id {} does not exist", id);
                        throw new PatientNotFoundException("Patient with id " + id + " does not exist");
                }

                // Trim affiliate number if not null
                String trimmedAffiliateNumber = affiliateNumber != null ? affiliateNumber.trim() : null;

                existingPatient.setCoverageName(coverageName);
                existingPatient.setCoveragePlan(coveragePlan);
                existingPatient.setAffiliateNumber(trimmedAffiliateNumber);
                return patientDao.update(existingPatient);
        }

        @Transactional
        @Override
        public void delete(final UUID id) {
                patientDao.delete(id);
        }

        @Transactional
        @Override
        public Patient createOrUpdatePatient(String idNumber, String firstName, String lastName, LocalDate dateOfBirth,
                        String email, String mobile, String coverageName, String coveragePlan, String affiliateNumber,
                        String password, String locale) {

                /*
                 * If patient exists, update patient and user
                 * If patient does not exist,
                 * - Check if user with same ID number exists
                 * - If user exists, update user and create new patient, linking to existing
                 * user
                 * - If user does not exist, create both user and patient
                 */

                // Trim input strings if not null
                String trimmedIdNumber = idNumber != null ? idNumber.trim() : null;
                String trimmedEmail = email != null ? email.trim() : null;
                String trimmedMobile = mobile != null ? mobile.trim() : null;
                String trimmedAffiliateNumber = affiliateNumber != null ? affiliateNumber.trim() : null;

                // Busco el Patient por idNumber
                List<Patient> existingPatients = patientDao.findAll(null, null, trimmedIdNumber, null, null);
                Patient existingPatient = existingPatients.isEmpty() ? null : existingPatients.get(0);
                if (existingPatient != null) {
                        List<User> users = userService.findAll(null, existingPatient.getIdNumber(), null);
                        if (users.isEmpty()) {
                                LOGGER.error("User not found for existing patient with idNumber: {}",
                                                existingPatient.getIdNumber());
                                throw new UserNotFoundException("User not found for existing patient with idNumber: "
                                                + existingPatient.getIdNumber());
                        }
                        UUID userId = users.get(0).getId();
                        userService.update(userId, firstName, lastName, dateOfBirth, trimmedEmail, trimmedMobile,
                                        locale);

                        existingPatient.setCoverageName(coverageName);
                        existingPatient.setCoveragePlan(coveragePlan);
                        existingPatient.setAffiliateNumber(trimmedAffiliateNumber);
                        return patientDao.update(existingPatient);
                } else if (userService.findAll(null, trimmedIdNumber, null).isEmpty()) {
                        User newUser = userService.create(trimmedIdNumber, firstName, lastName, dateOfBirth,
                                        trimmedEmail, trimmedMobile, password, locale);
                        Patient newPatient = new Patient(newUser, coverageName, coveragePlan, trimmedAffiliateNumber);
                        return patientDao.create(newPatient);
                } else {
                        List<User> existingUsers = userService.findAll(null, trimmedIdNumber, null);
                        if (existingUsers.isEmpty()) {
                                LOGGER.error("User should exist but was not found with idNumber: {}", trimmedIdNumber);
                                throw new DataInconsistencyException(
                                                "User should exist but was not found with idNumber: "
                                                                + trimmedIdNumber);
                        }
                        User existingUser = existingUsers.get(0);
                        userService.update(existingUser.getId(), firstName, lastName, dateOfBirth, trimmedEmail,
                                        trimmedMobile, locale);
                        Patient newPatient = new Patient(existingUser, coverageName, coveragePlan,
                                        trimmedAffiliateNumber);
                        return patientDao.create(newPatient);
                }

        }

}
