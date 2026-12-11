package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.PatientDao;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.CreatePatientCommand;
import ar.edu.itba.paw.interfaces.UpdatePatientCommand;

import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.PatientStats;
import ar.edu.itba.paw.model.User;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import ar.edu.itba.paw.model.exceptions.PatientNotFoundException;
import ar.edu.itba.paw.model.exceptions.UserNotFoundException;
import ar.edu.itba.paw.model.exceptions.ConflictException;
import ar.edu.itba.paw.model.exceptions.ForbiddenOperationException;

@RunWith(MockitoJUnitRunner.class)
public class PatientServiceImplTest {
    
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
    
    @InjectMocks
    private PatientServiceImpl patientService;

    @Mock
    private PatientDao patientDaoMock;
    
    @Mock
    private UserService userServiceMock;

    @Mock
    private EmailService emailServiceMock;

    @Mock
    private AppointmentService appointmentService;

    @Mock
    private ExamService examService;

    @Test
    public void sensitiveDataIsVisibleOnlyToTheSamePatient() {
        final UUID patientId = UUID.randomUUID();
        final Patient patient = mock(Patient.class);
        when(patient.getId()).thenReturn(patientId);
        when(patientDaoMock.findByEmail(EMAIL)).thenReturn(Optional.of(patient));

        assertTrue(patientService.canViewSensitiveData(patientId, AuthenticatedActor.Role.PATIENT, patientId, EMAIL));
        assertFalse(patientService.canViewSensitiveData(UUID.randomUUID(), AuthenticatedActor.Role.PATIENT, patientId, EMAIL));
        assertTrue(patientService.canViewSensitiveData(patientId, AuthenticatedActor.Role.PATIENT, null, EMAIL));
        assertFalse(patientService.canViewSensitiveData(patientId, null, null, EMAIL));
    }

    @Test
    public void eitherClinicalRelationshipGrantsTheMedicAccessToSensitiveData() {
        final UUID patientId = UUID.randomUUID();
        final String medicEmail = "medic@example.com";

        assertFalse(patientService.canViewSensitiveData(patientId, AuthenticatedActor.Role.MEDIC, null, medicEmail));

        when(examService.hasExamWithMedic(patientId, medicEmail)).thenReturn(true);
        assertTrue(patientService.canViewSensitiveData(patientId, AuthenticatedActor.Role.MEDIC, null, medicEmail));

        final UUID patientWithAppointment = UUID.randomUUID();
        when(appointmentService.hasAppointmentWithMedic(patientWithAppointment, medicEmail)).thenReturn(true);
        assertTrue(patientService.canViewSensitiveData(
                patientWithAppointment, AuthenticatedActor.Role.MEDIC, null, medicEmail));
    }

    @Test
    public void testCreatePatientFromCommandSuccess() {
        // 1. Precondiciones
        User user = patientUser();
        Map<UUID, Patient> patients = storeCreatedPatients(user);
        CreatePatientCommand command = new CreatePatientCommand(ID_NUMBER, FIRST_NAME, LAST_NAME, DATE_OF_BIRTH,
                EMAIL, MOBILE, COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER, "password", "es");

        // 2. Ejercitar la clase bajo prueba
        Patient result = patientService.create(command);

        // 3. Postcondiciones
        assertEquals(1, patients.size());
        assertNotNull(result);
        Patient stored = patients.get(result.getId());
        assertNotNull(stored);
        assertEquals(user.getId(), stored.getUser().getId());
        assertCoverage(stored, COVERAGE_NAME);
        assertPatientDetails(result, FIRST_NAME, COVERAGE_NAME);
    }

    @Test
    public void testCreatePatientFromCommandRejectsDuplicateAffiliateNumber() {
        // 1. Precondiciones
        Map<UUID, Patient> patients = storeCreatedPatients(patientUser());
        when(patientDaoMock.isAffiliateNumberTaken(AFFILIATE_NUMBER, null)).thenReturn(true);
        CreatePatientCommand command = new CreatePatientCommand(ID_NUMBER, FIRST_NAME, LAST_NAME, DATE_OF_BIRTH,
                EMAIL, MOBILE, COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER, "password", "es");

        // 2. Ejercitar la clase bajo prueba
        ConflictException exception = assertThrows(ConflictException.class, () -> patientService.create(command));

        // 3. Postcondiciones
        assertEquals("One or more unique fields already exist", exception.getMessage());
        assertEquals("affiliateNumber", exception.getField());
        assertEquals("alreadyExists", exception.getFieldErrors().get("affiliateNumber"));
        assertTrue(patients.isEmpty());
    }

    @Test
    public void testCreatePatientFromCommandReportsAllDuplicateFields() {
        // 1. Precondiciones
        when(userServiceMock.isIdNumberInUse(ID_NUMBER, null)).thenReturn(true);
        when(userServiceMock.isEmailInUse(EMAIL, null)).thenReturn(true);
        when(userServiceMock.isMobileInUse(MOBILE, null)).thenReturn(true);
        when(patientDaoMock.isAffiliateNumberTaken(AFFILIATE_NUMBER, null)).thenReturn(true);
        CreatePatientCommand command = new CreatePatientCommand(ID_NUMBER, FIRST_NAME, LAST_NAME, DATE_OF_BIRTH,
                EMAIL, MOBILE, COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER, "password", "es");

        // 2. Ejercitar la clase bajo prueba
        ConflictException exception = assertThrows(ConflictException.class, () -> patientService.create(command));

        // 3. Postcondiciones
        assertEquals(4, exception.getFieldErrors().size());
        assertEquals("alreadyExists", exception.getFieldErrors().get("idNumber"));
        assertEquals("alreadyExists", exception.getFieldErrors().get("email"));
        assertEquals("alreadyExists", exception.getFieldErrors().get("mobile"));
        assertEquals("alreadyExists", exception.getFieldErrors().get("affiliateNumber"));
    }

    @Test
    public void testUpdatePatientFromCommandSuccess() {
        // 1. Precondiciones
        Patient existing = givenEditablePatient();
        UUID patientId = existing.getId();
        UpdatePatientCommand command = new UpdatePatientCommand(patientId, "Julián", null, null, null, null,
                "New coverage", null, null);
        AuthenticatedActor actor = new AuthenticatedActor(patientId, AuthenticatedActor.Role.PATIENT);

        LocalDateTime persistedRevision = LocalDateTime.of(2026, 12, 4, 15, 0, 0, 123456000);
        doAnswer(invocation -> {
            invocation.<Patient>getArgument(0).setUpdatedAt(persistedRevision);
            return null;
        }).when(patientDaoMock).refreshAfterUpdate(existing);

        // 2. Ejercitar la clase bajo prueba
        Patient result = patientService.update(command, actor, revision -> true);
        assertEquals(persistedRevision, result.getUpdatedAt());

        // 3. Postcondiciones
        assertEquals(patientId, result.getId());
        assertPatientDetails(existing, "Julián", "New coverage");
        assertPatientDetails(result, "Julián", "New coverage");
    }

    @Test
    public void testUpdatePatientFromCommandRejectsDifferentActor() {
        // 1. Precondiciones
        Patient existing = givenEditablePatient();
        UpdatePatientCommand command = new UpdatePatientCommand(existing.getId(), "Julián", null, null, null, null,
                "New coverage", null, null);
        AuthenticatedActor actor = new AuthenticatedActor(UUID.randomUUID(), AuthenticatedActor.Role.PATIENT);

        // 2. Ejercitar la clase bajo prueba
        ForbiddenOperationException exception = assertThrows(ForbiddenOperationException.class,
                () -> patientService.update(command, actor, revision -> true));

        // 3. Postcondiciones
        assertEquals("Forbidden operation", exception.getMessage());
        assertPatientDetails(existing, FIRST_NAME, COVERAGE_NAME);
    }

    private Map<UUID, Patient> storeCreatedPatients(User user) {
        Map<UUID, Patient> patients = new HashMap<>();
        // An affiliate conflict can stop registration before either write.
        lenient().when(userServiceMock.create(ID_NUMBER, FIRST_NAME, LAST_NAME, DATE_OF_BIRTH, EMAIL, MOBILE, "password", "es"))
                .thenReturn(user);
        lenient().when(patientDaoMock.create(eq(user.getId()), anyString(), anyString(), anyString()))
                .thenAnswer(invocation -> {
                    Patient patient = new Patient(user, invocation.getArgument(1), invocation.getArgument(2),
                            invocation.getArgument(3));
                    patient.setId(UUID.randomUUID());
                    patients.put(patient.getId(), patient);
                    return patient;
                });
        return patients;
    }

    private Patient givenEditablePatient() {
        User user = patientUser();
        Patient patient = new Patient(user, COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER);
        patient.setId(UUID.randomUUID());
        // These operations may go unused when authorization rejects the update.
        lenient().when(patientDaoMock.findByIdForUpdate(patient.getId())).thenReturn(Optional.of(patient));
        lenient().when(patientDaoMock.update(eq(patient.getId()), anyString(), anyString(), anyString()))
                .thenAnswer(invocation -> {
                    patient.setCoverageName(invocation.getArgument(1));
                    patient.setCoveragePlan(invocation.getArgument(2));
                    patient.setAffiliateNumber(invocation.getArgument(3));
                    return patient;
                });
        lenient().when(userServiceMock.update(eq(user.getId()), anyString(), anyString(), any(LocalDate.class),
                        anyString(), anyString(), anyString()))
                .thenAnswer(invocation -> {
                    user.setFirstName(invocation.getArgument(1));
                    user.setLastName(invocation.getArgument(2));
                    user.setDateOfBirth(invocation.getArgument(3));
                    user.setEmail(invocation.getArgument(4));
                    user.setMobile(invocation.getArgument(5));
                    user.setLocale(invocation.getArgument(6));
                    return user;
                });
        return patient;
    }

    private static User patientUser() {
        User user = new User(ID_NUMBER, FIRST_NAME, LAST_NAME, DATE_OF_BIRTH, EMAIL, MOBILE, PWD_HASH, "es");
        user.setId(UUID.randomUUID());
        return user;
    }

    private static void assertPatientDetails(Patient patient, String firstName, String coverageName) {
        assertEquals(firstName, patient.getFirstName());
        assertEquals(LAST_NAME, patient.getLastName());
        assertEquals(DATE_OF_BIRTH, patient.getDateOfBirth());
        assertEquals(EMAIL, patient.getEmail());
        assertEquals(MOBILE, patient.getMobile());
        assertEquals("es", patient.getUser().getLocale());
        assertCoverage(patient, coverageName);
    }

    private static void assertCoverage(Patient patient, String coverageName) {
        assertEquals(coverageName, patient.getCoverageName());
        assertEquals(COVERAGE_PLAN, patient.getCoveragePlan());
        assertEquals(AFFILIATE_NUMBER, patient.getAffiliateNumber());
    }

    @Test
    public void testGetPatientStatsSuccess() {
        // 1. Precondiciones
        UUID patientId = UUID.randomUUID(); PatientStats expected = new PatientStats(4, 3, 2, 1);
        when(patientDaoMock.getStats(patientId)).thenReturn(Optional.of(expected));

        // 2. Ejercitar la clase bajo prueba
        PatientStats result = patientService.getStats(patientId);

        // 3. Postcondiciones
        assertSame(expected, result);
    }

    @Test
    public void testGetPatientStatsNotFound() {
        // 1. Precondiciones
        UUID patientId = UUID.randomUUID(); when(patientDaoMock.getStats(patientId)).thenReturn(Optional.empty());

        // 2. Ejercitar la clase bajo prueba
        PatientNotFoundException exception = assertThrows(PatientNotFoundException.class,
                () -> patientService.getStats(patientId));

        // 3. Postcondiciones
        assertEquals("Patient not found", exception.getMessage());
    }

    @Test
    public void testUpdatePatientSuccess(){
        // 1. Precondiciones
        UUID patientId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        String newCoverageName = "Swiss Medical";
        String newCoveragePlan = "Plan SMG1";
        String newAffiliateNumber = "87654321";
        
        User user = new User(ID_NUMBER, FIRST_NAME, LAST_NAME, DATE_OF_BIRTH, EMAIL, MOBILE, PWD_HASH, "en");
        user.setId(userId);
        
        Patient existingPatient = new Patient(user, COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER);
        existingPatient.setId(patientId);
        
        Patient updatedPatient = new Patient(user, newCoverageName, newCoveragePlan, newAffiliateNumber);
        updatedPatient.setId(patientId);
        
        when(patientDaoMock.findById(patientId)).thenReturn(Optional.of(existingPatient));
        when(patientDaoMock.update(eq(patientId), eq(newCoverageName), eq(newCoveragePlan), eq(newAffiliateNumber))).thenReturn(updatedPatient);
        
        // 2. Ejercitar la class under test
        Patient result = patientService.update(patientId, newCoverageName, newCoveragePlan, newAffiliateNumber);
        
        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(patientId, result.getId());
        assertEquals(newCoverageName, result.getCoverageName());
        assertEquals(newCoveragePlan, result.getCoveragePlan());
        assertEquals(newAffiliateNumber, result.getAffiliateNumber());
    }
    
    @Test
    public void testUpdatePatientNotFound(){
        // 1. Precondiciones
        UUID patientId = UUID.randomUUID();
        
        when(patientDaoMock.findById(patientId)).thenReturn(Optional.empty());
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        PatientNotFoundException e = assertThrows(PatientNotFoundException.class, () ->
                patientService.update(patientId, "New Coverage", "New Plan", "99999999")
        );
        assertEquals("Patient with id " + patientId + " does not exist", e.getMessage());
    }
    
    @Test
    public void testUpdatePatientTrimsAffiliateNumber(){
        // 1. Precondiciones
        UUID patientId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        String affiliateWithSpaces = "  87654321  ";
        String expectedTrimmed = "87654321";
        
        User user = new User(ID_NUMBER, FIRST_NAME, LAST_NAME, DATE_OF_BIRTH, EMAIL, MOBILE, PWD_HASH, "en");
        user.setId(userId);
        
        Patient existingPatient = new Patient(user, COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER);
        existingPatient.setId(patientId);
        
        Patient updatedPatient = new Patient(user, COVERAGE_NAME, COVERAGE_PLAN, expectedTrimmed);
        updatedPatient.setId(patientId);
        
        when(patientDaoMock.findById(patientId)).thenReturn(Optional.of(existingPatient));
        when(patientDaoMock.update(eq(patientId), eq(COVERAGE_NAME), eq(COVERAGE_PLAN), eq(expectedTrimmed))).thenReturn(updatedPatient);
        
        // 2. Ejercitar la class under test
        Patient result = patientService.update(patientId, COVERAGE_NAME, COVERAGE_PLAN, affiliateWithSpaces);
        
        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(expectedTrimmed, result.getAffiliateNumber());
    }

    @Test
    public void testCreateOrUpdatePatientExistingPatient(){
        // 1. Precondiciones - Patient ya existe
        UUID userId = UUID.randomUUID();
        User user = new User(ID_NUMBER, FIRST_NAME, LAST_NAME, DATE_OF_BIRTH, EMAIL, MOBILE, PWD_HASH, "en");
        user.setId(userId);
        
        Patient existingPatient = new Patient(user, COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER);
        existingPatient.setId(UUID.randomUUID());
        
        Patient updatedPatient = new Patient(user, "New Coverage", "New Plan", "99999999");
        updatedPatient.setId(existingPatient.getId());
        
        when(userServiceMock.findByIdNumber(ID_NUMBER)).thenReturn(Optional.of(user));
        when(patientDaoMock.findByUserId(user.getId())).thenReturn(Optional.of(existingPatient));
        when(patientDaoMock.update(eq(existingPatient.getId()), eq("New Coverage"), eq("New Plan"), eq("99999999"))).thenReturn(updatedPatient);
        
        // 2. Ejercitar la class under test
        Patient result = patientService.createOrUpdatePatient(ID_NUMBER, "Updated Name", "Updated Last", 
                DATE_OF_BIRTH, "updated@email.com", "+54-11-9999-9999", "New Coverage", "New Plan", "99999999", "password", "en");
        
        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(existingPatient.getId(), result.getId());
        assertEquals("New Coverage", result.getCoverageName());
        assertEquals("New Plan", result.getCoveragePlan());
        assertEquals("99999999", result.getAffiliateNumber());
    }
    
    @Test
    public void testCreateOrUpdatePatientNewUserAndPatient(){
        // 1. Precondiciones - No existe patient ni user
        User newUser = new User(ID_NUMBER, FIRST_NAME, LAST_NAME, DATE_OF_BIRTH, EMAIL, MOBILE, PWD_HASH, "en");
        newUser.setId(UUID.randomUUID());
        
        Patient newPatient = new Patient(newUser, COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER);
        newPatient.setId(UUID.randomUUID());
        
        when(userServiceMock.findByIdNumber(ID_NUMBER)).thenReturn(Optional.empty());
        when(userServiceMock.create(ID_NUMBER, FIRST_NAME, LAST_NAME, DATE_OF_BIRTH, EMAIL, MOBILE, "password", "en")).thenReturn(newUser);
        when(patientDaoMock.create(eq(newUser.getId()), eq(COVERAGE_NAME), eq(COVERAGE_PLAN), eq(AFFILIATE_NUMBER))).thenReturn(newPatient);
        
        // 2. Ejercitar la class under test
        Patient result = patientService.createOrUpdatePatient(ID_NUMBER, FIRST_NAME, LAST_NAME, 
                DATE_OF_BIRTH, EMAIL, MOBILE, COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER, "password", "en");
        
        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(newPatient.getId(), result.getId());
        assertEquals(COVERAGE_NAME, result.getCoverageName());
        assertEquals(COVERAGE_PLAN, result.getCoveragePlan());
        assertEquals(AFFILIATE_NUMBER, result.getAffiliateNumber());
    }
    
    @Test
    public void testCreateOrUpdatePatientExistingUserNewPatient(){
        // 1. Precondiciones - User existe pero patient no
        UUID userId = UUID.randomUUID();
        User existingUser = new User(ID_NUMBER, FIRST_NAME, LAST_NAME, DATE_OF_BIRTH, EMAIL, MOBILE, PWD_HASH, "en");
        existingUser.setId(userId);
        
        Patient newPatient = new Patient(existingUser, COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER);
        newPatient.setId(UUID.randomUUID());
        
        when(userServiceMock.findByIdNumber(ID_NUMBER)).thenReturn(Optional.of(existingUser));
        when(patientDaoMock.findByUserId(userId)).thenReturn(Optional.empty());
        when(patientDaoMock.create(eq(userId), eq(COVERAGE_NAME), eq(COVERAGE_PLAN), eq(AFFILIATE_NUMBER))).thenReturn(newPatient);
        
        // 2. Ejercitar la class under test
        Patient result = patientService.createOrUpdatePatient(ID_NUMBER, "Updated Name", "Updated Last", 
                DATE_OF_BIRTH, "updated@email.com", "+54-11-9999-9999", COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER, "password", "en");
        
        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(newPatient.getId(), result.getId());
        assertEquals(COVERAGE_NAME, result.getCoverageName());
        assertEquals(COVERAGE_PLAN, result.getCoveragePlan());
        assertEquals(AFFILIATE_NUMBER, result.getAffiliateNumber());
    }
    
    @Test
    public void testCreateOrUpdatePatientUserNotFoundForExistingPatient(){
        // 1. Precondiciones - Patient existe pero su user no se encuentra
        UUID userId = UUID.randomUUID();
        User user = new User(ID_NUMBER, FIRST_NAME, LAST_NAME, DATE_OF_BIRTH, EMAIL, MOBILE, PWD_HASH, "en");
        user.setId(userId);
        
        Patient existingPatient = new Patient(user, COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER);
        existingPatient.setId(UUID.randomUUID());
        
        when(userServiceMock.findByIdNumber(ID_NUMBER)).thenReturn(Optional.of(user), Optional.empty());
        when(patientDaoMock.findByUserId(userId)).thenReturn(Optional.of(existingPatient));
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        UserNotFoundException e = assertThrows(UserNotFoundException.class, () ->
                patientService.createOrUpdatePatient(ID_NUMBER, FIRST_NAME, LAST_NAME, 
                        DATE_OF_BIRTH, EMAIL, MOBILE, COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER, "password", "en")
        );
        assertEquals("User not found for existing patient with idNumber: " + ID_NUMBER, e.getMessage());
    }
    
    @Test
    public void testCreateOrUpdatePatientTrimsInputs(){
        // 1. Precondiciones - Testear que se haga trim de los inputs
        String idNumberWithSpaces = "  " + ID_NUMBER + "  ";
        String emailWithSpaces = "  " + EMAIL + "  ";
        String mobileWithSpaces = "  " + MOBILE + "  ";
        String affiliateWithSpaces = "  " + AFFILIATE_NUMBER + "  ";
        
        User newUser = new User(ID_NUMBER, FIRST_NAME, LAST_NAME, DATE_OF_BIRTH, EMAIL, MOBILE, PWD_HASH, "en");
        newUser.setId(UUID.randomUUID());
        
        Patient newPatient = new Patient(newUser, COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER);
        newPatient.setId(UUID.randomUUID());
        
        when(userServiceMock.findByIdNumber(ID_NUMBER)).thenReturn(Optional.empty());
        when(userServiceMock.create(ID_NUMBER, FIRST_NAME, LAST_NAME, DATE_OF_BIRTH, EMAIL, MOBILE, "password", "en")).thenReturn(newUser);
        when(patientDaoMock.create(eq(newUser.getId()), eq(COVERAGE_NAME), eq(COVERAGE_PLAN), eq(AFFILIATE_NUMBER))).thenReturn(newPatient);
        
        // 2. Ejercitar la class under test
        Patient result = patientService.createOrUpdatePatient(idNumberWithSpaces, FIRST_NAME, LAST_NAME, 
                DATE_OF_BIRTH, emailWithSpaces, mobileWithSpaces, COVERAGE_NAME, COVERAGE_PLAN, affiliateWithSpaces, "password", "en");
        
        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(AFFILIATE_NUMBER, result.getAffiliateNumber());
    }

}
