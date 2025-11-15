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
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import ar.edu.itba.paw.model.exceptions.MedicNotFoundException;
import ar.edu.itba.paw.model.exceptions.UserNotFoundException;
import ar.edu.itba.paw.model.exceptions.DuplicateEntityException;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import java.time.LocalTime;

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
    public void testCreateSuccess(){
        // 1. Precondiciones
        UUID userId = UUID.randomUUID();
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH, "en");

        when(userServiceMock.findById(userId)).thenReturn(Optional.of(user));
        when(medicDaoMock.create(eq(userId), eq(LICENSE_NUMBER), eq(SPECIALTY)))
                .thenReturn(new Medic(user, LICENSE_NUMBER, SPECIALTY));

        // 2. Ejercitar la class under test
        Medic createdMedic = medicService.create(userId, LICENSE_NUMBER, SPECIALTY);

        // 3. Postcondiciones
        assertNotNull(createdMedic);
        assertEquals(LICENSE_NUMBER, createdMedic.getLicenseNumber());
        assertEquals(SPECIALTY, createdMedic.getSpecialty());
    }
    
    @Test
    public void testCreateUserNotFound(){
        // 1. Precondiciones
        UUID userId = UUID.randomUUID();
        
        when(userServiceMock.findById(userId)).thenReturn(Optional.empty());
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        try {
            medicService.create(userId, LICENSE_NUMBER, SPECIALTY);
            fail("Should have thrown UserNotFoundException");
        } catch (UserNotFoundException e) {
            assertEquals("User with id " + userId.toString() + " does not exist", e.getMessage());
        }
    }
    
    @Test
    public void testCreateMedicAlreadyExists(){
        // 1. Precondiciones
        UUID userId = UUID.randomUUID();
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH, "en");
        user.setId(userId);
        
        Medic existingMedic = new Medic(user, LICENSE_NUMBER, SPECIALTY);
        
        when(userServiceMock.findById(userId)).thenReturn(Optional.of(user));
        when(medicDaoMock.findAll(userId, null, null)).thenReturn(List.of(existingMedic));
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        try {
            medicService.create(userId, LICENSE_NUMBER, SPECIALTY);
            fail("Should have thrown DuplicateEntityException");
        } catch (DuplicateEntityException e) {
            assertEquals("Medic with user id " + userId.toString() + " already exists", e.getMessage());
        }
    }
    
    @Test
    public void testCreateTrimsInputs(){
        // 1. Precondiciones
        UUID userId = UUID.randomUUID();
        String licenseWithSpaces = "  " + LICENSE_NUMBER + "  ";
        String specialtyWithSpaces = "  " + SPECIALTY + "  ";
        
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH, "en");
        user.setId(userId);
        
        Medic expectedMedic = new Medic(user, LICENSE_NUMBER, SPECIALTY);
        
        when(userServiceMock.findById(userId)).thenReturn(Optional.of(user));
        when(medicDaoMock.findAll(userId, null, null)).thenReturn(List.of());
        when(medicDaoMock.create(eq(userId), eq(LICENSE_NUMBER), eq(SPECIALTY))).thenReturn(expectedMedic);
        
        // 2. Ejercitar la class under test
        Medic result = medicService.create(userId, licenseWithSpaces, specialtyWithSpaces);
        
        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(LICENSE_NUMBER, result.getLicenseNumber());
        assertEquals(SPECIALTY, result.getSpecialty());
    }

    @Test
    public void testUpdateSuccess(){
        // 1. Precondiciones
        UUID medicId = UUID.randomUUID();
        String newLicense = "MP999888";
        String newSpecialty = "Neurología";
        String newAddress = "Av. Corrientes 1234";
        String newCity = "Buenos Aires";
        String newPostalCode = "C1043";
        String newCountry = "Argentina";
        
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH, "en");
        Medic existingMedic = new Medic(user, LICENSE_NUMBER, SPECIALTY);
        existingMedic.setId(medicId);

        Medic updatedMedic = new Medic(user, newLicense, newSpecialty);
        updatedMedic.setId(medicId);
        updatedMedic.setAddress(newAddress);
        updatedMedic.setCity(newCity);
        updatedMedic.setPostalCode(newPostalCode);
        updatedMedic.setCountry(newCountry);

        when(medicDaoMock.findById(medicId)).thenReturn(Optional.of(existingMedic));
        when(medicDaoMock.update(eq(medicId), eq(newLicense), eq(newSpecialty), eq(newAddress), eq(newCity), eq(newPostalCode), eq(newCountry))).thenReturn(updatedMedic);

        // 2. Ejercitar la class under test
        Medic result = medicService.update(medicId, newLicense, newSpecialty, newAddress, newCity, newPostalCode, newCountry);

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(newLicense, result.getLicenseNumber());
        assertEquals(newSpecialty, result.getSpecialty());
        assertEquals(newAddress, result.getAddress());
        assertEquals(newCity, result.getCity());
        assertEquals(newPostalCode, result.getPostalCode());
        assertEquals(newCountry, result.getCountry());
    }
    
    @Test
    public void testUpdateMedicNotFound(){
        // 1. Precondiciones
        UUID medicId = UUID.randomUUID();
        
        when(medicDaoMock.findById(medicId)).thenReturn(Optional.empty());
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        try {
            medicService.update(medicId, "New License", "New Specialty", null, null, null, null);
            fail("Should have thrown MedicNotFoundException");
        } catch (MedicNotFoundException e) {
            assertEquals("Medic with id " + medicId.toString() + " does not exist", e.getMessage());
        }
    }
    
    @Test
    public void testUpdateTrimsInputs(){
        // 1. Precondiciones
        UUID medicId = UUID.randomUUID();
        String licenseWithSpaces = "  MP999888  ";
        String specialtyWithSpaces = "  Neurología  ";
        
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH, "en");
        Medic existingMedic = new Medic(user, LICENSE_NUMBER, SPECIALTY);
        existingMedic.setId(medicId);
        
        Medic updatedMedic = new Medic(user, "MP999888", "Neurología");
        updatedMedic.setId(medicId);
        
        when(medicDaoMock.findById(medicId)).thenReturn(Optional.of(existingMedic));
        when(medicDaoMock.update(eq(medicId), eq("MP999888"), eq("Neurología"), eq(null), eq(null), eq(null), eq(null))).thenReturn(updatedMedic);
        
        // 2. Ejercitar la class under test
        Medic result = medicService.update(medicId, licenseWithSpaces, specialtyWithSpaces, null, null, null, null);
        
        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals("MP999888", result.getLicenseNumber());
        assertEquals("Neurología", result.getSpecialty());
    }


    @Test
    public void testCreateOrUpdateExistingMedic(){
        // 1. Precondiciones - Medic ya existe
        UUID userId = UUID.randomUUID();
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH, "en");
        user.setId(userId);
        
        Medic existingMedic = new Medic(user, LICENSE_NUMBER, SPECIALTY);
        existingMedic.setId(UUID.randomUUID());
        
        String newSpecialty = "Neurología";
        Medic updatedMedic = new Medic(user, LICENSE_NUMBER, newSpecialty);
        updatedMedic.setId(existingMedic.getId());
        
        when(medicDaoMock.findAll(null, null, LICENSE_NUMBER)).thenReturn(List.of(existingMedic));
        when(userServiceMock.findAll(null, ID_NUMBER, null)).thenReturn(List.of(user));
        when(medicDaoMock.update(eq(existingMedic.getId()), eq(LICENSE_NUMBER), eq(newSpecialty), eq("Av. Example 123"), eq("City"), eq("12345"), eq("Country"))).thenReturn(updatedMedic);
        
        // 2. Ejercitar la class under test
        Medic result = medicService.createOrUpdateMedic(ID_NUMBER, "Updated Name", "Updated Last",
                DOB, "updated@email.com", "+54-11-9999-9999", LICENSE_NUMBER, newSpecialty, "password", "en",
                "medicoffice", "Av. Example 123", "City", "12345", "Country");
        
        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(existingMedic.getId(), result.getId());
        assertEquals(LICENSE_NUMBER, result.getLicenseNumber());
        assertEquals(newSpecialty, result.getSpecialty());
    }
    
    @Test
    public void testCreateOrUpdateNewUserAndMedic(){
        // 1. Precondiciones - No existe medic ni user
        User newUser = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH, "en");
        newUser.setId(UUID.randomUUID());
        
        Medic newMedic = new Medic(newUser, LICENSE_NUMBER, SPECIALTY);
        newMedic.setId(UUID.randomUUID());
        
        when(medicDaoMock.findAll(null, null, LICENSE_NUMBER)).thenReturn(List.of());
        when(userServiceMock.findAll(null, ID_NUMBER, null)).thenReturn(List.of());
        when(userServiceMock.create(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, "password", "en")).thenReturn(newUser);
        when(medicDaoMock.create(eq(newUser.getId()), eq(LICENSE_NUMBER), eq(SPECIALTY))).thenReturn(newMedic);
        
        // 2. Ejercitar la class under test
        Medic result = medicService.createOrUpdateMedic(ID_NUMBER, FIRST, LAST,
                DOB, EMAIL, MOBILE, LICENSE_NUMBER, SPECIALTY, "password", "en",
                "medicoffice", "Av. Example 123", "City", "12345", "Country");
        
        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(newMedic.getId(), result.getId());
        assertEquals(LICENSE_NUMBER, result.getLicenseNumber());
        assertEquals(SPECIALTY, result.getSpecialty());
    }
    
    @Test
    public void testCreateOrUpdateExistingUserNewMedic(){
        // 1. Precondiciones - User existe pero medic no
        UUID userId = UUID.randomUUID();
        User existingUser = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH, "en");
        existingUser.setId(userId);
        
        Medic newMedic = new Medic(existingUser, LICENSE_NUMBER, SPECIALTY);
        newMedic.setId(UUID.randomUUID());
        
        when(medicDaoMock.findAll(null, null, LICENSE_NUMBER)).thenReturn(List.of());
        when(userServiceMock.findAll(null, ID_NUMBER, null)).thenReturn(List.of(existingUser));
        when(medicDaoMock.create(eq(userId), eq(LICENSE_NUMBER), eq(SPECIALTY))).thenReturn(newMedic);
        
        // 2. Ejercitar la class under test
        Medic result = medicService.createOrUpdateMedic(ID_NUMBER, "Updated Name", "Updated Last",
                DOB, "updated@email.com", "+54-11-9999-9999", LICENSE_NUMBER, SPECIALTY, "password", "en",
                "medicoffice", "Av. Example 123", "City", "12345", "Country");
        
        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(newMedic.getId(), result.getId());
        assertEquals(LICENSE_NUMBER, result.getLicenseNumber());
        assertEquals(SPECIALTY, result.getSpecialty());
    }
    
    @Test
    public void testCreateOrUpdateUserNotFoundForExistingMedic(){
        // 1. Precondiciones - Medic existe pero su user no se encuentra
        UUID userId = UUID.randomUUID();
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH, "en");
        user.setId(userId);
        
        Medic existingMedic = new Medic(user, LICENSE_NUMBER, SPECIALTY);
        existingMedic.setId(UUID.randomUUID());
        
        when(medicDaoMock.findAll(null, null, LICENSE_NUMBER)).thenReturn(List.of(existingMedic));
        when(userServiceMock.findAll(null, ID_NUMBER, null)).thenReturn(List.of()); // User no encontrado
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        try {
            medicService.createOrUpdateMedic(ID_NUMBER, FIRST, LAST,
                    DOB, EMAIL, MOBILE, LICENSE_NUMBER, SPECIALTY, "password", "en",
                    "medicoffice", "Av. Example 123", "City", "12345", "Country");
            fail("Should have thrown UserNotFoundException");
        } catch (UserNotFoundException e) {
            assertEquals("User not found for existing medic with idNumber: " + ID_NUMBER, e.getMessage());
        }
    }

    @Test
    public void testUpdateOfficeDataSuccess(){
        // 1. Precondiciones
        UUID medicId = UUID.randomUUID();
        String officeName = "Consultorio Dr. González";
        String address = "Av. Corrientes 1234";
        String city = "Buenos Aires";
        String postalCode = "C1043";
        String country = "Argentina";
        LocalTime duration = LocalTime.of(0, 30); // 30 minutos
        
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH, "en");
        Medic existingMedic = new Medic(user, LICENSE_NUMBER, SPECIALTY);
        existingMedic.setId(medicId);
        
        Medic updatedMedic = new Medic(user, LICENSE_NUMBER, SPECIALTY);
        updatedMedic.setId(medicId);
        updatedMedic.setAddress(address);
        updatedMedic.setCity(city);
        updatedMedic.setPostalCode(postalCode);
        updatedMedic.setCountry(country);
        updatedMedic.setAppointmentDuration(duration);
        
        when(medicDaoMock.findById(medicId)).thenReturn(Optional.of(existingMedic));
        when(medicDaoMock.updateOfficeData(medicId, officeName, address, city, postalCode, country, duration))
                .thenReturn(updatedMedic);
        
        // 2. Ejercitar la class under test
        Medic result = medicService.updateOfficeData(medicId, officeName, address, city, postalCode, country, duration);
        
        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(address, result.getAddress());
        assertEquals(city, result.getCity());
        assertEquals(postalCode, result.getPostalCode());
        assertEquals(country, result.getCountry());
        assertEquals(duration, result.getAppointmentDuration());
    }
    
    @Test
    public void testUpdateOfficeDataMedicNotFound(){
        // 1. Precondiciones
        UUID medicId = UUID.randomUUID();
        
        when(medicDaoMock.findById(medicId)).thenReturn(Optional.empty());
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        try {
            medicService.updateOfficeData(medicId, "Office", "Address", "City", "12345", "Country", LocalTime.of(0, 30));
            fail("Should have thrown MedicNotFoundException");
        } catch (MedicNotFoundException e) {
            assertEquals("Medic with ID " + medicId + " not found", e.getMessage());
        }
    }
    
    @Test
    public void testUpdateOfficeDataNullMedicId(){
        // 1. Precondiciones - medicId es null
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        try {
            medicService.updateOfficeData(null, "Office", "Address", "City", "12345", "Country", LocalTime.of(0, 30));
            fail("Should have thrown InvalidParameterException");
        } catch (InvalidParameterException e) {
            assertEquals("Medic ID cannot be null", e.getMessage());
        }
    }
    
    @Test
    public void testUpdateOfficeDataNameTooLong(){
        // 1. Precondiciones
        UUID medicId = UUID.randomUUID();
        String tooLongName = "a".repeat(65);
        
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH, "en");
        Medic existingMedic = new Medic(user, LICENSE_NUMBER, SPECIALTY);
        existingMedic.setId(medicId);
        
        when(medicDaoMock.findById(medicId)).thenReturn(Optional.of(existingMedic));
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        try {
            medicService.updateOfficeData(medicId, tooLongName, "Address", "City", "12345", "Country", LocalTime.of(0, 30));
            fail("Should have thrown InvalidParameterException");
        } catch (InvalidParameterException e) {
            assertEquals("Name cannot exceed 64 characters", e.getMessage());
        }
    }
    
    @Test
    public void testUpdateOfficeDataTrimsInputs(){
        // 1. Precondiciones
        UUID medicId = UUID.randomUUID();
        String nameWithSpaces = "  Office Name  ";
        String addressWithSpaces = "  Av. Corrientes 1234  ";
        
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH, "en");
        Medic existingMedic = new Medic(user, LICENSE_NUMBER, SPECIALTY);
        existingMedic.setId(medicId);
        
        Medic updatedMedic = new Medic(user, LICENSE_NUMBER, SPECIALTY);
        updatedMedic.setId(medicId);
        
        when(medicDaoMock.findById(medicId)).thenReturn(Optional.of(existingMedic));
        when(medicDaoMock.updateOfficeData(medicId, "Office Name", "Av. Corrientes 1234", null, null, null, null))
                .thenReturn(updatedMedic);
        
        // 2. Ejercitar la class under test
        Medic result = medicService.updateOfficeData(medicId, nameWithSpaces, addressWithSpaces, null, null, null, null);
        
        // 3. Postcondiciones
        assertNotNull(result);
    }

}
