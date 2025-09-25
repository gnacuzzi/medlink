package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.MedicDao;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.Medic;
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

import ar.edu.itba.paw.model.exceptions.MedicNotFoundException;

@RunWith(MockitoJUnitRunner.class)
public class MedicServiceImplTest {

    private static final UUID NON_EXISTENT_MEDIC_ID = UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccccc");
    private static final UUID INVALID_MEDIC_ID = null;
    
    private static final String ID_NUMBER = "DNI1234567";
    private static final String FIRST = "Dr. María";
    private static final String LAST = "González";
    private static final LocalDate DOB = LocalDate.of(1985, 5, 15);
    private static final String EMAIL = "maria@example.com";
    private static final String MOBILE = "+54-11-5555-0000";
    private static final String PWD_HASH = "$2a$10$hashDeEjemplo";
    private static final String LICENSE_NUMBER = "MP123456";
    private static final String SPECIALTY = "Cardiología";

    @InjectMocks
    private MedicServiceImpl medicService;

    @Mock
    private MedicDao medicDaoMock;
    
    @Mock
    private UserService userServiceMock;

    @Test
    public void testFindByIdNotFound(){
        // 1. Precondiciones
        when(medicDaoMock.findById(eq(NON_EXISTENT_MEDIC_ID)))
                .thenReturn(null);

        // 2. Ejercitar la class under class
        Medic maybeMedic = medicService.findById(NON_EXISTENT_MEDIC_ID);

        // 3. Postcondiciones
        assertNull(maybeMedic);
    }

    @Test
    public void testFindByIdIllegalArg(){
        // 1. Precondiciones
        when(medicDaoMock.findById(eq(INVALID_MEDIC_ID)))
                .thenReturn(null);

        // 2. Ejercitar la class under class
        Medic maybeMedic = medicService.findById(INVALID_MEDIC_ID);

        // 3. Postcondiciones
        assertNull(maybeMedic);
    }

    @Test
    public void testFindBySpecialtySuccess(){
        // 1. Precondiciones
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);
        Medic medic = new Medic(user, LICENSE_NUMBER, SPECIALTY);

        when(medicDaoMock.findAll(null, SPECIALTY, null))
                .thenReturn(List.of(medic));

        // 2. Ejercitar la class under class
        Medic maybeMedic = medicService.findAll(null, SPECIALTY, null).get(0);

        // 3. Postcondiciones
        assertNotNull(maybeMedic);
        assertEquals(SPECIALTY, maybeMedic.getSpecialty());
    }

    @Test
    public void testFindByLicenseNumberSuccess(){
        // 1. Precondiciones
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);
        Medic medic = new Medic(user, LICENSE_NUMBER, SPECIALTY);

        when(medicDaoMock.findAll(null, null, LICENSE_NUMBER))
                .thenReturn(List.of(medic));

        // 2. Ejercitar la class under class
        Medic maybeMedic = medicService.findAll(null, null, LICENSE_NUMBER).get(0);

        // 3. Postcondiciones
        assertNotNull(maybeMedic);
        assertEquals(LICENSE_NUMBER, maybeMedic.getLicenseNumber());
    }

    @Test
    public void testFindByNonExistentLicenseNumber(){
        // 1. Precondiciones
        when(medicDaoMock.findAll(null, null, "NON_EXISTENT_LICENSE"))
                .thenReturn(List.of());

        // 2. Ejercitar la class under class
        List<Medic> medics = medicService.findAll(null, null, "NON_EXISTENT_LICENSE");

        // 3. Postcondiciones
        assertTrue(medics.isEmpty());
    }

    @Test
    public void testFindByNonExistentSpecialty(){
        // 1. Precondiciones
        when(medicDaoMock.findAll(null, "NonExistentSpecialty", null))
                .thenReturn(List.of());

        // 2. Ejercitar la class under class
        List<Medic> medics = medicService.findAll(null, "NonExistentSpecialty", null);

        // 3. Postcondiciones
        assertTrue(medics.isEmpty());
    }

    @Test
    public void testFindByUserIdSuccess(){
        // 1. Precondiciones
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);
        Medic medic = new Medic(user, LICENSE_NUMBER, SPECIALTY);

        when(medicDaoMock.findAll(user.getId(), null, null))
                .thenReturn(List.of(medic));

        // 2. Ejercitar la class under class
        Medic maybeMedic = medicService.findAll(user.getId(), null, null).get(0);

        // 3. Postcondiciones
        assertNotNull(maybeMedic);
        assertEquals(user.getId(), maybeMedic.getId());
    }

    @Test
    public void testCreateSuccess(){
        // 1. Precondiciones
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);

        when(userServiceMock.findById(eq(user.getId())))
                .thenReturn(user);

        when(medicDaoMock.findAll(user.getId(), null, null))
                .thenReturn(List.of());
        when(medicDaoMock.create(org.mockito.ArgumentMatchers.any(Medic.class)))
                .thenReturn(new Medic(user, LICENSE_NUMBER, SPECIALTY));

        // 2. Ejercitar la class under class
        Medic createdMedic = medicService.create(user.getId(), LICENSE_NUMBER, SPECIALTY);

        // 3. Postcondiciones
        assertNotNull(createdMedic);
        assertEquals(LICENSE_NUMBER, createdMedic.getLicenseNumber());
        assertEquals(SPECIALTY, createdMedic.getSpecialty());
        assertEquals(user.getId(), createdMedic.getId());
    }

    @Test
    public void testUpdateSuccess(){
        // 1. Precondiciones
        UUID medicId = UUID.randomUUID();
        String newLicense = "MP999888";
        String newSpecialty = "Neurología";
        
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH);
        Medic existingMedic = new Medic(user, LICENSE_NUMBER, SPECIALTY);
        existingMedic.setId(medicId);

        Medic updatedMedic = new Medic(user, newLicense, newSpecialty);
        updatedMedic.setId(medicId);

        when(medicDaoMock.findById(medicId)).thenReturn(existingMedic);
        when(medicDaoMock.update(org.mockito.ArgumentMatchers.any(Medic.class))).thenReturn(updatedMedic);
/*
        // 2. Ejercitar la class under class
        Medic result = medicService.update(medicId, newLicense, newSpecialty);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(newLicense, result.getLicenseNumber());
        assertEquals(newSpecialty, result.getSpecialty());

 */
    }

    @Test
    public void testUpdateMedicNotFound(){
        // 1. Precondiciones
        UUID medicId = UUID.randomUUID();
        when(medicDaoMock.findById(medicId)).thenReturn(null);
/*
        // 2. Ejercitar la class under class y 3. Postcondiciones
        try {
            medicService.update(medicId, "NewLicense", "NewSpecialty");
            fail("Should have thrown MedicNotFoundException");
        } catch (MedicNotFoundException e) {
            assertEquals("Medic with id " + medicId.toString() + " does not exist", e.getMessage());
        }

 */
    }

    @Test
    public void testDeleteSuccess(){
        // 1. Precondiciones
        UUID medicId = UUID.randomUUID();

        // 2. Ejercitar la class under class
        medicService.delete(medicId);

        // 3. Postcondiciones - verify dao.delete was called
        verify(medicDaoMock).delete(medicId);
    }

}
