package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.MedicDao;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.CreateMedicCommand;
import ar.edu.itba.paw.interfaces.UpdateMedicCommand;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.MedicStats;
import ar.edu.itba.paw.model.User;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import ar.edu.itba.paw.model.exceptions.MedicNotFoundException;
import ar.edu.itba.paw.model.exceptions.UserNotFoundException;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.model.exceptions.ConflictException;
import ar.edu.itba.paw.model.exceptions.ForbiddenOperationException;
import java.time.LocalTime;

@RunWith(MockitoJUnitRunner.class)
public class MedicServiceImplTest {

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

    @Mock
    private EmailService emailServiceMock;

    @Test
    public void testCreateMedicFromCommandSuccess() {
        // 1. Precondiciones
        UUID userId = UUID.randomUUID();
        UUID medicId = UUID.randomUUID();
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH, "es");
        user.setId(userId);
        Medic initial = new Medic(user, LICENSE_NUMBER, SPECIALTY);
        initial.setId(medicId);
        Medic expected = new Medic(user, LICENSE_NUMBER, SPECIALTY);
        expected.setId(medicId);
        expected.setAppointmentDuration(LocalTime.of(0, 45));
        when(medicDaoMock.findByLicenseNumber(LICENSE_NUMBER)).thenReturn(Optional.empty());
        when(userServiceMock.create(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, "password", "es")).thenReturn(user);
        when(medicDaoMock.create(userId, LICENSE_NUMBER, SPECIALTY)).thenReturn(initial);
        when(medicDaoMock.updateOfficeData(medicId, FIRST, "Address", "City", "1234", "Country", LocalTime.of(0, 45)))
                .thenReturn(expected);
        CreateMedicCommand command = new CreateMedicCommand(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE,
                LICENSE_NUMBER, SPECIALTY, "password", null, "Address", "City", "1234", "Country", "es", 45);

        // 2. Ejercitar la clase bajo prueba
        Medic result = medicService.create(command);

        // 3. Postcondiciones
        assertSame(expected, result);
        verify(medicDaoMock).create(userId, LICENSE_NUMBER, SPECIALTY);
    }

    @Test
    public void testCreateMedicWithoutDurationKeepsThirtyMinuteRecommendation() {
        UUID userId = UUID.randomUUID();
        UUID medicId = UUID.randomUUID();
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH, "es");
        user.setId(userId);
        Medic initial = new Medic(user, LICENSE_NUMBER, SPECIALTY);
        initial.setId(medicId);
        Medic expected = new Medic(user, LICENSE_NUMBER, SPECIALTY);
        expected.setId(medicId);
        expected.setAppointmentDuration(LocalTime.of(0, 30));
        when(medicDaoMock.findByLicenseNumber(LICENSE_NUMBER)).thenReturn(Optional.empty());
        when(userServiceMock.create(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, "password", "es")).thenReturn(user);
        when(medicDaoMock.create(userId, LICENSE_NUMBER, SPECIALTY)).thenReturn(initial);
        when(medicDaoMock.updateOfficeData(medicId, FIRST, "Address", "City", "1234", "Country", LocalTime.of(0, 30)))
                .thenReturn(expected);
        CreateMedicCommand command = new CreateMedicCommand(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE,
                LICENSE_NUMBER, SPECIALTY, "password", null, "Address", "City", "1234", "Country", "es", null);

        Medic result = medicService.create(command);

        assertSame(expected, result);
        verify(medicDaoMock).updateOfficeData(medicId, FIRST, "Address", "City", "1234", "Country", LocalTime.of(0, 30));
    }

    @Test
    public void testCreateMedicFromCommandRejectsDuplicateIdNumber() {
        // 1. Precondiciones
        when(userServiceMock.isIdNumberInUse(ID_NUMBER, null)).thenReturn(true);
        CreateMedicCommand command = new CreateMedicCommand(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE,
                LICENSE_NUMBER, SPECIALTY, "password", null, "Address", "City", "1234", "Country", "es", 30);

        // 2. Ejercitar la clase bajo prueba
        ConflictException exception = assertThrows(ConflictException.class, () -> medicService.create(command));

        // 3. Postcondiciones
        assertEquals("One or more unique fields already exist", exception.getMessage());
        assertEquals("idNumber", exception.getField());
        assertEquals("alreadyExists", exception.getFieldErrors().get("idNumber"));
        verify(medicDaoMock, never()).create(any(), anyString(), anyString());
    }

    @Test
    public void testCreateMedicFromCommandReportsAllDuplicateFields() {
        // 1. Precondiciones
        when(userServiceMock.isIdNumberInUse(ID_NUMBER, null)).thenReturn(true);
        when(userServiceMock.isEmailInUse(EMAIL, null)).thenReturn(true);
        when(userServiceMock.isMobileInUse(MOBILE, null)).thenReturn(true);
        Medic duplicateLicense = mock(Medic.class);
        when(duplicateLicense.getId()).thenReturn(UUID.randomUUID());
        when(medicDaoMock.findByLicenseNumber(LICENSE_NUMBER)).thenReturn(Optional.of(duplicateLicense));
        CreateMedicCommand command = new CreateMedicCommand(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE,
                LICENSE_NUMBER, SPECIALTY, "password", null, "Address", "City", "1234", "Country", "es", 30);

        // 2. Ejercitar la clase bajo prueba
        ConflictException exception = assertThrows(ConflictException.class, () -> medicService.create(command));

        // 3. Postcondiciones
        assertEquals(4, exception.getFieldErrors().size());
        assertEquals("alreadyExists", exception.getFieldErrors().get("idNumber"));
        assertEquals("alreadyExists", exception.getFieldErrors().get("email"));
        assertEquals("alreadyExists", exception.getFieldErrors().get("mobile"));
        assertEquals("alreadyExists", exception.getFieldErrors().get("licenseNumber"));
    }

    @Test
    public void testUpdateMedicFromCommandSuccess() {
        // 1. Precondiciones
        UUID medicId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH, "es");
        user.setId(userId);
        Medic existing = new Medic(user, LICENSE_NUMBER, SPECIALTY);
        existing.setId(medicId);
        existing.setName(FIRST);
        existing.setAddress("Old address"); existing.setCity("City"); existing.setPostalCode("1234"); existing.setCountry("Country");
        existing.setAppointmentDuration(LocalTime.of(0, 30));
        Medic expected = new Medic(user, LICENSE_NUMBER, "Neurology"); expected.setId(medicId);
        when(medicDaoMock.findById(medicId)).thenReturn(Optional.of(existing));
        when(medicDaoMock.findByLicenseNumber(LICENSE_NUMBER)).thenReturn(Optional.of(existing));
        when(medicDaoMock.updateOfficeData(medicId, FIRST, "New address", "City", "1234", "Country", LocalTime.of(0, 30)))
                .thenReturn(expected);
        UpdateMedicCommand command = new UpdateMedicCommand(medicId, null, null, null, null, null,
                "Neurology", null, null, "New address", null, null, null, null);
        AuthenticatedActor actor = new AuthenticatedActor(medicId, AuthenticatedActor.Role.MEDIC);

        // 2. Ejercitar la clase bajo prueba
        Medic result = medicService.update(command, actor);

        // 3. Postcondiciones
        assertSame(expected, result);
        verify(userServiceMock).update(userId, FIRST, LAST, DOB, EMAIL, MOBILE, "es");
    }

    @Test
    public void testUpdateMedicFromCommandRejectsDifferentActor() {
        // 1. Precondiciones
        UUID medicId = UUID.randomUUID();
        UpdateMedicCommand command = new UpdateMedicCommand(medicId, null, null, null, null, null,
                null, null, null, null, null, null, null, null);
        AuthenticatedActor actor = new AuthenticatedActor(UUID.randomUUID(), AuthenticatedActor.Role.MEDIC);

        // 2. Ejercitar la clase bajo prueba
        ForbiddenOperationException exception = assertThrows(ForbiddenOperationException.class,
                () -> medicService.update(command, actor));

        // 3. Postcondiciones
        assertEquals("Forbidden operation", exception.getMessage());
        verify(medicDaoMock, never()).update(any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    public void testGetMedicStatsSuccess() {
        // 1. Precondiciones
        UUID medicId = UUID.randomUUID();
        MedicStats expected = new MedicStats(4, 3, 2, 1);
        when(medicDaoMock.getStats(medicId)).thenReturn(Optional.of(expected));

        // 2. Ejercitar la clase bajo prueba
        MedicStats result = medicService.getStats(medicId);

        // 3. Postcondiciones
        assertSame(expected, result);
    }

    @Test
    public void testGetMedicStatsNotFound() {
        // 1. Precondiciones
        UUID medicId = UUID.randomUUID();
        when(medicDaoMock.getStats(medicId)).thenReturn(Optional.empty());

        // 2. Ejercitar la clase bajo prueba
        MedicNotFoundException exception = assertThrows(MedicNotFoundException.class,
                () -> medicService.getStats(medicId));

        // 3. Postcondiciones
        assertEquals("Medic not found", exception.getMessage());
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
        MedicNotFoundException e = assertThrows(MedicNotFoundException.class, () ->
                medicService.update(medicId, "New License", "New Specialty", null, null, null, null)
        );
        assertEquals("Medic with id " + medicId.toString() + " does not exist", e.getMessage());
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
        
        when(medicDaoMock.findByLicenseNumber(LICENSE_NUMBER)).thenReturn(Optional.of(existingMedic));
        when(userServiceMock.findByIdNumber(ID_NUMBER)).thenReturn(Optional.of(user));
        when(medicDaoMock.update(eq(existingMedic.getId()), eq(LICENSE_NUMBER), eq(newSpecialty), eq((String) null), eq((String) null), eq((String) null), eq((String) null))).thenReturn(updatedMedic);
        when(medicDaoMock.updateOfficeData(eq(existingMedic.getId()), eq("medicoffice"), eq("Av. Example 123"), eq("City"), eq("12345"), eq("Country"), eq(java.time.LocalTime.of(0,30)))).thenReturn(updatedMedic);
        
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
        
        when(medicDaoMock.findByLicenseNumber(LICENSE_NUMBER)).thenReturn(Optional.empty());
        when(userServiceMock.findByIdNumber(ID_NUMBER)).thenReturn(Optional.empty());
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
        
        when(medicDaoMock.findByLicenseNumber(LICENSE_NUMBER)).thenReturn(Optional.empty());
        when(userServiceMock.findByIdNumber(ID_NUMBER)).thenReturn(Optional.of(existingUser));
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
        
        when(medicDaoMock.findByLicenseNumber(LICENSE_NUMBER)).thenReturn(Optional.of(existingMedic));
        when(userServiceMock.findByIdNumber(ID_NUMBER)).thenReturn(Optional.empty());
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        UserNotFoundException e = assertThrows(UserNotFoundException.class, () ->
                medicService.createOrUpdateMedic(ID_NUMBER, FIRST, LAST,
                        DOB, EMAIL, MOBILE, LICENSE_NUMBER, SPECIALTY, "password", "en",
                        "medicoffice", "Av. Example 123", "City", "12345", "Country")
        );
        assertEquals("User not found for existing medic with idNumber: " + ID_NUMBER, e.getMessage());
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
        MedicNotFoundException e = assertThrows(MedicNotFoundException.class, () ->
                medicService.updateOfficeData(medicId, "Office", "Address", "City", "12345", "Country", LocalTime.of(0, 30))
        );
        assertEquals("Medic with ID " + medicId + " not found", e.getMessage());
    }
    
    @Test
    public void testUpdateOfficeDataNullMedicId(){
        // 1. Precondiciones - medicId es null
        
        // 2. Ejercitar la class under test y 3. Postcondiciones
        InvalidParameterException e = assertThrows(InvalidParameterException.class, () ->
                medicService.updateOfficeData(null, "Office", "Address", "City", "12345", "Country", LocalTime.of(0, 30))
        );
        assertEquals("Medic ID cannot be null", e.getMessage());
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
        InvalidParameterException e = assertThrows(InvalidParameterException.class, () ->
                medicService.updateOfficeData(medicId, tooLongName, "Address", "City", "12345", "Country", LocalTime.of(0, 30))
        );
        assertEquals("Name cannot exceed 64 characters", e.getMessage());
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
