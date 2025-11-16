package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.exceptions.MedicNotFoundException;
import ar.edu.itba.paw.model.exceptions.PatientNotFoundException;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class ProfileServiceImplTest {

        // Test constants
        private static final String ID_NUMBER = "DNI1234567";
        private static final String FIRST_NAME = "Juan";
        private static final String LAST_NAME = "Pérez";
        private static final LocalDate DATE_OF_BIRTH = LocalDate.of(1990, 1, 1);
        private static final String EMAIL = "juan@example.com";
        private static final String MOBILE = "+54-11-5555-0000";
        private static final String PWD_HASH = "$2a$10$hashDeEjemplo";
        private static final String COVERAGE_NAME = "OSDE";
        private static final String COVERAGE_PLAN = "Plan 210";
        private static final String AFFILIATE_NUMBER = "12345678";
        private static final String LICENSE_NUMBER = "MP123456";
        private static final String SPECIALTY = "Cardiología";
        private static final String ADDRESS = "Av. Corrientes 1234";
        private static final String CITY = "Buenos Aires";
        private static final String POSTAL_CODE = "1043";
        private static final String COUNTRY = "Argentina";
        private static final LocalTime APPOINTMENT_DURATION = LocalTime.of(0, 30);

        @InjectMocks
        private ProfileServiceImpl profileService;

        @Mock
        private UserService userServiceMock;

        @Mock
        private PatientService patientServiceMock;

        @Mock
        private MedicService medicServiceMock;

        @Test
        public void testUpdatePatientProfileSuccess() {
                // 1. Precondiciones
                UUID patientId = UUID.randomUUID();
                UUID userId = UUID.randomUUID();
                String newEmail = "newemail@example.com";
                String newMobile = "+54-11-9999-9999";
                String newCoverageName = "Swiss Medical";
                String newCoveragePlan = "Plan SMG1";
                String newAffiliateNumber = "87654321";
                String locale = "es";

                User updatedUser = new User(ID_NUMBER, FIRST_NAME, LAST_NAME, DATE_OF_BIRTH, newEmail, newMobile,
                                PWD_HASH,
                                locale);
                updatedUser.setId(userId);

                Patient updatedPatient = new Patient(updatedUser, newCoverageName, newCoveragePlan, newAffiliateNumber);
                updatedPatient.setId(patientId);

                when(patientServiceMock.update(eq(patientId), eq(newCoverageName), eq(newCoveragePlan),
                                eq(newAffiliateNumber)))
                                .thenReturn(updatedPatient);

                // 2. Ejercitar la class under test
                Patient result = profileService.updatePatientProfile(
                                patientId, userId, FIRST_NAME, LAST_NAME, DATE_OF_BIRTH,
                                newEmail, newMobile, locale, newCoverageName, newCoveragePlan, newAffiliateNumber);

                // 3. Postcondiciones
                verify(userServiceMock).update(eq(userId), eq(FIRST_NAME), eq(LAST_NAME), eq(DATE_OF_BIRTH),
                                eq(newEmail), eq(newMobile), eq(locale));
                verify(patientServiceMock).update(eq(patientId), eq(newCoverageName), eq(newCoveragePlan),
                                eq(newAffiliateNumber));
                assertNotNull(result);
                assertEquals(patientId, result.getId());
                assertEquals(newCoverageName, result.getCoverageName());
                assertEquals(newCoveragePlan, result.getCoveragePlan());
                assertEquals(newAffiliateNumber, result.getAffiliateNumber());
                // Verify User data was updated
                assertNotNull(result.getUser());
                assertEquals(newEmail, result.getEmail());
                assertEquals(newMobile, result.getMobile());
                assertEquals(locale, result.getUser().getLocale());
        }

        @Test
        public void testUpdatePatientProfilePatientNotFound() {
                // 1. Precondiciones
                UUID patientId = UUID.randomUUID();
                UUID userId = UUID.randomUUID();

                when(patientServiceMock.update(eq(patientId), eq(COVERAGE_NAME), eq(COVERAGE_PLAN),
                                eq(AFFILIATE_NUMBER)))
                                .thenThrow(new PatientNotFoundException(
                                                "Patient with id " + patientId + " does not exist"));

                // 2. Ejercitar la class under test y 3. Postcondiciones
                try {
                        profileService.updatePatientProfile(
                                        patientId, userId, FIRST_NAME, LAST_NAME, DATE_OF_BIRTH,
                                        EMAIL, MOBILE, "en", COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER);
                        fail("Should have thrown PatientNotFoundException");
                } catch (PatientNotFoundException e) {
                        assertEquals("Patient with id " + patientId + " does not exist", e.getMessage());
                }

                // Verify userService was still called (transaction might have started)
                verify(userServiceMock).update(eq(userId), eq(FIRST_NAME), eq(LAST_NAME), eq(DATE_OF_BIRTH),
                                eq(EMAIL), eq(MOBILE), eq("en"));
        }

        @Test
        public void testUpdateMedicProfileSuccess() {
                // 1. Precondiciones
                UUID medicId = UUID.randomUUID();
                UUID userId = UUID.randomUUID();
                String newEmail = "newemail@example.com";
                String newMobile = "+54-11-9999-9999";
                String newLicense = "MP999888";
                String newSpecialty = "Neurología";
                String locale = "es";

                User updatedUser = new User(ID_NUMBER, FIRST_NAME, LAST_NAME, DATE_OF_BIRTH, newEmail, newMobile,
                                PWD_HASH,
                                locale);
                updatedUser.setId(userId);

                Medic updatedMedic = new Medic(updatedUser, newLicense, newSpecialty);
                updatedMedic.setId(medicId);
                updatedMedic.setAddress(ADDRESS);
                updatedMedic.setCity(CITY);
                updatedMedic.setPostalCode(POSTAL_CODE);
                updatedMedic.setCountry(COUNTRY);

                Medic medicWithDuration = new Medic(updatedUser, newLicense, newSpecialty);
                medicWithDuration.setId(medicId);
                medicWithDuration.setAddress(ADDRESS);
                medicWithDuration.setCity(CITY);
                medicWithDuration.setPostalCode(POSTAL_CODE);
                medicWithDuration.setCountry(COUNTRY);
                medicWithDuration.setAppointmentDuration(APPOINTMENT_DURATION);

                when(medicServiceMock.update(eq(medicId), eq(newLicense), eq(newSpecialty), eq(ADDRESS), eq(CITY),
                                eq(POSTAL_CODE), eq(COUNTRY))).thenReturn(updatedMedic);
                when(medicServiceMock.updateAppointmentDuration(eq(medicId), eq(APPOINTMENT_DURATION)))
                                .thenReturn(medicWithDuration);

                // 2. Ejercitar la class under test
                Medic result = profileService.updateMedicProfile(
                                medicId, userId, FIRST_NAME, LAST_NAME, DATE_OF_BIRTH,
                                newEmail, newMobile, locale, newLicense, newSpecialty,
                                ADDRESS, CITY, POSTAL_CODE, COUNTRY, APPOINTMENT_DURATION);

                // 3. Postcondiciones
                verify(userServiceMock).update(eq(userId), eq(FIRST_NAME), eq(LAST_NAME), eq(DATE_OF_BIRTH),
                                eq(newEmail), eq(newMobile), eq(locale));
                verify(medicServiceMock).update(eq(medicId), eq(newLicense), eq(newSpecialty), eq(ADDRESS), eq(CITY),
                                eq(POSTAL_CODE), eq(COUNTRY));
                verify(medicServiceMock).updateAppointmentDuration(eq(medicId), eq(APPOINTMENT_DURATION));
                assertNotNull(result);
                assertEquals(medicId, result.getId());
                assertEquals(newLicense, result.getLicenseNumber());
                assertEquals(newSpecialty, result.getSpecialty());
                assertEquals(APPOINTMENT_DURATION, result.getAppointmentDuration());
                // Verify User data was updated
                assertNotNull(result.getUser());
                assertEquals(newEmail, result.getEmail());
                assertEquals(newMobile, result.getMobile());
                assertEquals(locale, result.getUser().getLocale());
        }

        @Test
        public void testUpdateMedicProfileWithoutAppointmentDuration() {
                // 1. Precondiciones
                UUID medicId = UUID.randomUUID();
                UUID userId = UUID.randomUUID();
                String newEmail = "newemail@example.com";
                String newMobile = "+54-11-9999-9999";
                String newLicense = "MP999888";
                String newSpecialty = "Neurología";
                String locale = "es";

                User updatedUser = new User(ID_NUMBER, FIRST_NAME, LAST_NAME, DATE_OF_BIRTH, newEmail, newMobile,
                                PWD_HASH,
                                locale);
                updatedUser.setId(userId);

                Medic updatedMedic = new Medic(updatedUser, newLicense, newSpecialty);
                updatedMedic.setId(medicId);
                updatedMedic.setAddress(ADDRESS);
                updatedMedic.setCity(CITY);
                updatedMedic.setPostalCode(POSTAL_CODE);
                updatedMedic.setCountry(COUNTRY);

                when(medicServiceMock.update(eq(medicId), eq(newLicense), eq(newSpecialty), eq(ADDRESS), eq(CITY),
                                eq(POSTAL_CODE), eq(COUNTRY))).thenReturn(updatedMedic);

                // 2. Ejercitar la class under test
                Medic result = profileService.updateMedicProfile(
                                medicId, userId, FIRST_NAME, LAST_NAME, DATE_OF_BIRTH,
                                newEmail, newMobile, locale, newLicense, newSpecialty,
                                ADDRESS, CITY, POSTAL_CODE, COUNTRY, null);

                // 3. Postcondiciones
                verify(userServiceMock).update(eq(userId), eq(FIRST_NAME), eq(LAST_NAME), eq(DATE_OF_BIRTH),
                                eq(newEmail), eq(newMobile), eq(locale));
                verify(medicServiceMock).update(eq(medicId), eq(newLicense), eq(newSpecialty), eq(ADDRESS), eq(CITY),
                                eq(POSTAL_CODE), eq(COUNTRY));
                verify(medicServiceMock, never()).updateAppointmentDuration(any(), any());
                assertNotNull(result);
                assertEquals(medicId, result.getId());
                // Verify User data was updated
                assertNotNull(result.getUser());
                assertEquals(newEmail, result.getEmail());
                assertEquals(newMobile, result.getMobile());
                assertEquals(locale, result.getUser().getLocale());
        }

        @Test
        public void testUpdateMedicProfileMedicNotFound() {
                // 1. Precondiciones
                UUID medicId = UUID.randomUUID();
                UUID userId = UUID.randomUUID();

                when(medicServiceMock.update(eq(medicId), eq(LICENSE_NUMBER), eq(SPECIALTY), eq(ADDRESS), eq(CITY),
                                eq(POSTAL_CODE), eq(COUNTRY)))
                                .thenThrow(new MedicNotFoundException("Medic with id " + medicId + " does not exist"));

                // 2. Ejercitar la class under test y 3. Postcondiciones
                try {
                        profileService.updateMedicProfile(
                                        medicId, userId, FIRST_NAME, LAST_NAME, DATE_OF_BIRTH,
                                        EMAIL, MOBILE, "en", LICENSE_NUMBER, SPECIALTY,
                                        ADDRESS, CITY, POSTAL_CODE, COUNTRY, null);
                        fail("Should have thrown MedicNotFoundException");
                } catch (MedicNotFoundException e) {
                        assertEquals("Medic with id " + medicId + " does not exist", e.getMessage());
                }

                // Verify userService was still called (transaction might have started)
                verify(userServiceMock).update(eq(userId), eq(FIRST_NAME), eq(LAST_NAME), eq(DATE_OF_BIRTH),
                                eq(EMAIL), eq(MOBILE), eq("en"));
        }

        @Test
        public void testUpdateOfficeInfoSuccess() {
                // 1. Precondiciones
                UUID medicId = UUID.randomUUID();
                String newAddress = "Av. Santa Fe 5678";
                String newCity = "Córdoba";
                String newPostalCode = "5000";
                String newCountry = "Argentina";

                User user = new User(ID_NUMBER, FIRST_NAME, LAST_NAME, DATE_OF_BIRTH, EMAIL, MOBILE, PWD_HASH, "es");
                user.setId(UUID.randomUUID());

                Medic updatedMedic = new Medic(user, LICENSE_NUMBER, SPECIALTY);
                updatedMedic.setId(medicId);
                updatedMedic.setAddress(newAddress);
                updatedMedic.setCity(newCity);
                updatedMedic.setPostalCode(newPostalCode);
                updatedMedic.setCountry(newCountry);

                when(medicServiceMock.update(eq(medicId), eq(null), eq(null), eq(newAddress), eq(newCity),
                                eq(newPostalCode), eq(newCountry))).thenReturn(updatedMedic);

                // 2. Ejercitar la class under test
                Medic result = profileService.updateOfficeInfo(medicId, newAddress, newCity, newPostalCode, newCountry);

                // 3. Postcondiciones
                verify(medicServiceMock).update(eq(medicId), eq(null), eq(null), eq(newAddress), eq(newCity),
                                eq(newPostalCode), eq(newCountry));
                assertNotNull(result);
                assertEquals(medicId, result.getId());
                assertEquals(newAddress, result.getAddress());
                assertEquals(newCity, result.getCity());
                assertEquals(newPostalCode, result.getPostalCode());
                assertEquals(newCountry, result.getCountry());
        }

        @Test
        public void testUpdateOfficeInfoMedicNotFound() {
                // 1. Precondiciones
                UUID medicId = UUID.randomUUID();

                when(medicServiceMock.update(eq(medicId), eq(null), eq(null), eq(ADDRESS), eq(CITY),
                                eq(POSTAL_CODE), eq(COUNTRY)))
                                .thenThrow(new MedicNotFoundException("Medic with id " + medicId + " does not exist"));

                // 2. Ejercitar la class under test y 3. Postcondiciones
                try {
                        profileService.updateOfficeInfo(medicId, ADDRESS, CITY, POSTAL_CODE, COUNTRY);
                        fail("Should have thrown MedicNotFoundException");
                } catch (MedicNotFoundException e) {
                        assertEquals("Medic with id " + medicId + " does not exist", e.getMessage());
                }

                verify(medicServiceMock).update(eq(medicId), eq(null), eq(null), eq(ADDRESS), eq(CITY),
                                eq(POSTAL_CODE), eq(COUNTRY));
        }

        @Test
        public void testUpdateAppointmentDurationSuccess() {
                // 1. Precondiciones
                UUID medicId = UUID.randomUUID();
                LocalTime newDuration = LocalTime.of(0, 45);

                User user = new User(ID_NUMBER, FIRST_NAME, LAST_NAME, DATE_OF_BIRTH, EMAIL, MOBILE, PWD_HASH, "es");
                user.setId(UUID.randomUUID());

                Medic updatedMedic = new Medic(user, LICENSE_NUMBER, SPECIALTY);
                updatedMedic.setId(medicId);
                updatedMedic.setAppointmentDuration(newDuration);

                when(medicServiceMock.updateAppointmentDuration(eq(medicId), eq(newDuration)))
                                .thenReturn(updatedMedic);

                // 2. Ejercitar la class under test
                Medic result = profileService.updateAppointmentDuration(medicId, newDuration);

                // 3. Postcondiciones
                verify(medicServiceMock).updateAppointmentDuration(eq(medicId), eq(newDuration));
                assertNotNull(result);
                assertEquals(medicId, result.getId());
                assertEquals(newDuration, result.getAppointmentDuration());
        }

        @Test
        public void testUpdateAppointmentDurationMedicNotFound() {
                // 1. Precondiciones
                UUID medicId = UUID.randomUUID();

                when(medicServiceMock.updateAppointmentDuration(eq(medicId), eq(APPOINTMENT_DURATION)))
                                .thenThrow(new MedicNotFoundException("Medic with id " + medicId + " does not exist"));

                // 2. Ejercitar la class under test y 3. Postcondiciones
                try {
                        profileService.updateAppointmentDuration(medicId, APPOINTMENT_DURATION);
                        fail("Should have thrown MedicNotFoundException");
                } catch (MedicNotFoundException e) {
                        assertEquals("Medic with id " + medicId + " does not exist", e.getMessage());
                }

                verify(medicServiceMock).updateAppointmentDuration(eq(medicId), eq(APPOINTMENT_DURATION));
        }

}
