package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.ProfileService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileServiceImpl implements ProfileService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProfileServiceImpl.class);

    private final UserService userService;
    private final PatientService patientService;
    private final MedicService medicService;

    @Autowired
    public ProfileServiceImpl(final UserService userService, final PatientService patientService,
            final MedicService medicService) {
        this.userService = userService;
        this.patientService = patientService;
        this.medicService = medicService;
    }

    @Transactional
    @Override
    public Patient updatePatientProfile(UUID patientId, UUID userId, String firstName, String lastName,
            LocalDate dateOfBirth, String email, String mobile, String locale,
            String coverageName, String coveragePlan, String affiliateNumber) {

        LOGGER.info("Updating patient profile - patientId: {}, userId: {}", patientId, userId);

        userService.update(userId, firstName, lastName, dateOfBirth, email, mobile, locale);
        LOGGER.debug("User data updated for userId: {}", userId);

        Patient updatedPatient = patientService.update(patientId, coverageName, coveragePlan, affiliateNumber);
        LOGGER.info("Patient profile updated successfully - patientId: {}", patientId);

        return updatedPatient;
    }

    @Transactional
    @Override
    public Medic updateMedicProfile(UUID medicId, UUID userId, String firstName, String lastName,
            LocalDate dateOfBirth, String email, String mobile, String locale,
            String licenseNumber, String specialty, String address, String city,
            String postalCode, String country, LocalTime appointmentDuration) {

        LOGGER.info("Updating medic profile - medicId: {}, userId: {}", medicId, userId);

        userService.update(userId, firstName, lastName, dateOfBirth, email, mobile, locale);
        LOGGER.debug("User data updated for userId: {}", userId);

        Medic updatedMedic = medicService.update(medicId, licenseNumber, specialty, address, city, postalCode, country);
        LOGGER.debug("Medic data updated for medicId: {}", medicId);

        if (appointmentDuration != null) {
            updatedMedic = medicService.updateAppointmentDuration(medicId, appointmentDuration);
            LOGGER.debug("Appointment duration updated for medicId: {}", medicId);
        }

        LOGGER.info("Medic profile updated successfully - medicId: {}", medicId);

        return updatedMedic;
    }

    @Transactional
    @Override
    public Medic updateOfficeInfo(UUID medicId, String address, String city, String postalCode, String country) {
        LOGGER.info("Updating office info - medicId: {}", medicId);

        Medic updatedMedic = medicService.update(medicId, null, null, address, city, postalCode, country);
        LOGGER.info("Office info updated successfully - medicId: {}", medicId);

        return updatedMedic;
    }

    @Transactional
    @Override
    public Medic updateAppointmentDuration(UUID medicId, LocalTime appointmentDuration) {
        LOGGER.info("Updating appointment duration - medicId: {}, duration: {}", medicId, appointmentDuration);

        Medic updatedMedic = medicService.updateAppointmentDuration(medicId, appointmentDuration);
        LOGGER.info("Appointment duration updated successfully - medicId: {}", medicId);

        return updatedMedic;
    }
}
