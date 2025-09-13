package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.PatientDao;
import ar.edu.itba.paw.interfaces.UserService;

import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.User;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import ar.edu.itba.paw.model.exceptions.PatientNotFoundException;

@RunWith(MockitoJUnitRunner.class)
public class PatientServiceImplTest {

    private static final UUID NON_EXISTENT_PATIENT_ID = UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccccc");
    private static final UUID INVALID_PATIENT_ID = null;
    
    private static final String ID_NUMBER = "1234567";
    private static final String FIRST = "Juan";
    private static final String LAST = "Pérez";
    private static final LocalDate DOB = LocalDate.of(1990, 1, 1);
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

    @Test
    public void testFindByAffiliateNumberSuccess(){
        // 1. Precondiciones
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);
        Patient patient = new Patient(user, COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER);

        when(patientDaoMock.findAll(null, AFFILIATE_NUMBER, null, null, null))
                .thenReturn(List.of(patient));

        // 2. Ejercitar la class under class
        Patient maybePatient = patientService.findAll(AFFILIATE_NUMBER, null, null, null).get(0);

        // 3. Postcondiciones
        assertNotNull(maybePatient);
        assertEquals(AFFILIATE_NUMBER, maybePatient.getAffiliateNumber());
    }

    @Test
    public void testFindByIdNumberSuccess(){
        // 1. Precondiciones
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);
        Patient patient = new Patient(user, COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER);

        when(patientDaoMock.findAll(null, null, ID_NUMBER, null, null))
                .thenReturn(List.of(patient));

        // 2. Ejercitar la class under class
        Patient maybePatient = patientService.findAll(null, ID_NUMBER, null, null).get(0);

        // 3. Postcondiciones
        assertNotNull(maybePatient);
        assertEquals(ID_NUMBER, maybePatient.getIdNumber());
    }

    @Test
    public void testFindByCoverageNameSuccess(){
        // 1. Precondiciones
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);
        Patient patient = new Patient(user, COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER);

        when(patientDaoMock.findAll(null, null, null, COVERAGE_NAME, null))
                .thenReturn(List.of(patient));

        // 2. Ejercitar la class under class
        Patient maybePatient = patientService.findAll(null, null, COVERAGE_NAME, null).get(0);

        // 3. Postcondiciones
        assertNotNull(maybePatient);
        assertEquals(COVERAGE_NAME, maybePatient.getCoverageName());
    }

    @Test
    public void testFindByMedicEmailSuccess(){
        // 1. Precondiciones
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);
        Patient patient = new Patient(user, COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER);

        when(patientDaoMock.findAll(null, null, null, null, EMAIL))
                .thenReturn(List.of(patient));

        // 2. Ejercitar la class under class
        Patient maybePatient = patientService.findAll(null, null, null, EMAIL).get(0);

        // 3. Postcondiciones
        assertNotNull(maybePatient);
        assertEquals(EMAIL, maybePatient.getEmail());
    }

    @Test
    public void testFindByNonExistentAffiliateNumber(){
        // 1. Precondiciones
        when(patientDaoMock.findAll(null, "nonExistentAffiliateNumber", null, null, null))
                .thenReturn(List.of());

        // 2. Ejercitar la class under class
        List<Patient> patients = patientService.findAll("nonExistentAffiliateNumber", null, null, null);

        // 3. Postcondiciones
        assertTrue(patients.isEmpty());
    }

    @Test
    public void testFindByNonExistentIdNumber(){
        // 1. Precondiciones
        when(patientDaoMock.findAll(null, null, "nonExistentIdNumber", null, null))
                .thenReturn(List.of());

        // 2. Ejercitar la class under class
        List<Patient> patients = patientService.findAll(null, "nonExistentIdNumber", null, null);

        // 3. Postcondiciones
        assertTrue(patients.isEmpty());
    }

    @Test
    public void testFindByNonExistentCoverageName(){
        // 1. Precondiciones
        when(patientDaoMock.findAll(null, null, null, "nonExistentCoverageName", null))
                .thenReturn(List.of());

        // 2. Ejercitar la class under class
        List<Patient> patients = patientService.findAll(null, null, "nonExistentCoverageName", null);

        // 3. Postcondiciones
        assertTrue(patients.isEmpty());
    }

    @Test
    public void testFindByNonExistentEmail(){
        // 1. Precondiciones
        when(patientDaoMock.findAll(null, null, null, null, "nonExistentEmail"))
                .thenReturn(List.of());

        // 2. Ejercitar la class under class
        List<Patient> patients = patientService.findAll(null, null, null, "nonExistentEmail");

        // 3. Postcondiciones
        assertTrue(patients.isEmpty());
    }

    @Test
    public void testCreateSuccess(){
        // 1. Precondiciones
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);

        when(userServiceMock.findById(eq(user.getId())))
                .thenReturn(user);

        when(patientDaoMock.findAll(user.getId(), null, null, null, null))
                .thenReturn(List.of());

        when(patientDaoMock.create(org.mockito.ArgumentMatchers.any(Patient.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // 2. Ejercitar la class under class
        Patient createdPatient = patientService.create(user.getId(), COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER);

        // 3. Postcondiciones
        assertNotNull(createdPatient);
        assertEquals(COVERAGE_NAME, createdPatient.getCoverageName());
        assertEquals(COVERAGE_PLAN, createdPatient.getCoveragePlan());
        assertEquals(AFFILIATE_NUMBER, createdPatient.getAffiliateNumber());
    }

    @Test
    public void testUpdateSuccess(){
        // 1. Precondiciones
        UUID patientId = UUID.randomUUID();
        String newCoverageName = "Swiss Medical";
        String newCoveragePlan = "Plan SMG04";
        String newAffiliateNumber = "SM987654321";
        
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);
        Patient existingPatient = new Patient(user, COVERAGE_NAME, COVERAGE_PLAN, AFFILIATE_NUMBER);
        existingPatient.setId(patientId);

        Patient updatedPatient = new Patient(user, newCoverageName, newCoveragePlan, newAffiliateNumber);
        updatedPatient.setId(patientId);

        when(patientDaoMock.findById(patientId)).thenReturn(existingPatient);
        when(patientDaoMock.update(org.mockito.ArgumentMatchers.any(Patient.class))).thenReturn(updatedPatient);

        // 2. Ejercitar la class under class
        Patient result = patientService.update(patientId, newCoverageName, newCoveragePlan, newAffiliateNumber);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(newCoverageName, result.getCoverageName());
        assertEquals(newCoveragePlan, result.getCoveragePlan());
        assertEquals(newAffiliateNumber, result.getAffiliateNumber());
    }

    @Test
    public void testUpdatePatientNotFound(){
        // 1. Precondiciones
        UUID patientId = UUID.randomUUID();
        when(patientDaoMock.findById(patientId)).thenReturn(null);

        // 2. Ejercitar la class under class y 3. Postcondiciones
        try {
            patientService.update(patientId, "New Coverage", "New Plan", "New Affiliate");
            fail("Should have thrown PatientNotFoundException");
        } catch (PatientNotFoundException e) {
            assertEquals("Patient with id " + patientId.toString() + " does not exist", e.getMessage());
        }
    }

    @Test
    public void testDeleteSuccess(){
        // 1. Precondiciones
        UUID patientId = UUID.randomUUID();

        // 2. Ejercitar la class under class
        patientService.delete(patientId);

        // 3. Postcondiciones - verify dao.delete was called
        verify(patientDaoMock).delete(patientId);
    }

}