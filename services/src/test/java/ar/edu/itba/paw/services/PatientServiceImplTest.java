package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.PatientDao;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.dto.CreatePatientRequestDto;
import ar.edu.itba.paw.model.dto.PatientDto;
import ar.edu.itba.paw.model.dto.UpdatePatientRequestDto;
import ar.edu.itba.paw.model.dto.UserDto;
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

@RunWith(MockitoJUnitRunner.class)
public class PatientServiceImplTest {

    private static final UUID NON_EXISTENT_PATIENT_ID = UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccccc");
    private static final UUID INVALID_PATIENT_ID = null;
    
    private static final String ID_NUMBER = "DNI1234567";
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
        List<PatientDto> patients = patientService.findAll(AFFILIATE_NUMBER, null, null, null);
        PatientDto maybePatient = patients.get(0);

        // 3. Postcondiciones
        assertNotNull(maybePatient);
        assertEquals(AFFILIATE_NUMBER, maybePatient.getAffiliateNumber());
    }

}