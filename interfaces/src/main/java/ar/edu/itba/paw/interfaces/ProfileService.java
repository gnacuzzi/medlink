package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public interface ProfileService {

        Patient updatePatientProfile(UUID patientId, UUID userId, String firstName, String lastName,
                        LocalDate dateOfBirth, String email, String mobile, String locale,
                        String coverageName, String coveragePlan, String affiliateNumber);

        Medic updateMedicProfile(UUID medicId, UUID userId, String firstName, String lastName,
                        LocalDate dateOfBirth, String email, String mobile, String locale,
                        String licenseNumber, String specialty, String address, String city,
                        String postalCode, String country, LocalTime appointmentDuration);

        Medic updateOfficeInfo(UUID medicId, String address, String city, String postalCode, String country);

        Medic updateAppointmentDuration(UUID medicId, LocalTime appointmentDuration);
}
