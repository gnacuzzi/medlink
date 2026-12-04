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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import ar.edu.itba.paw.model.exceptions.MedicNotFoundException;
import ar.edu.itba.paw.model.exceptions.UserNotFoundException;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.model.exceptions.ConflictException;
import ar.edu.itba.paw.model.exceptions.ForbiddenOperationException;
import ar.edu.itba.paw.model.exceptions.StaleResourceException;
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
    public void findByIdReturnsTheMedicDetailWithUserAndCoverages() {
        UUID id = UUID.randomUUID();
        Medic medic = new Medic(medicUser(), LICENSE_NUMBER, SPECIALTY);
        medic.setId(id);
        medic.replaceAcceptedCoverageNames(Set.of("OSDE"));
        when(medicDaoMock.findDetailById(id)).thenReturn(Optional.of(medic));

        Medic detail = medicService.findById(id).orElseThrow();

        assertEquals(id, detail.getId());
        assertEquals(EMAIL, detail.getEmail());
        assertEquals(Set.of("OSDE"), detail.getAcceptedCoverageNames());
    }

    @Test
    public void testCreateMedicFromCommandSuccess() {
        // 1. Precondiciones
        User user = medicUser();
        Map<UUID, Medic> medics = storeCreatedMedics(user);
        CreateMedicCommand command = new CreateMedicCommand(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE,
                LICENSE_NUMBER, SPECIALTY, "password", null, "Address", "City", "1234", "Country", "es", 45,
                new BigDecimal("18500.50"), List.of(" OSDE ", "osde", "Swiss Medical"));

        // 2. Ejercitar la clase bajo prueba
        Medic result = medicService.create(command);

        // 3. Postcondiciones
        assertCreatedMedic(medics, result, user.getId(), LocalTime.of(0, 45));
        assertEquals(new BigDecimal("18500.50"), medics.get(result.getId()).getAppointmentPrice());
        assertEquals(Set.of("OSDE", "Swiss Medical"), result.getAcceptedCoverageNames());
    }

    @Test
    public void testCreateMedicWithoutDurationKeepsThirtyMinuteRecommendation() {
        User user = medicUser();
        Map<UUID, Medic> medics = storeCreatedMedics(user);
        CreateMedicCommand command = new CreateMedicCommand(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE,
                LICENSE_NUMBER, SPECIALTY, "password", null, "Address", "City", "1234", "Country", "es", null);

        Medic result = medicService.create(command);

        assertCreatedMedic(medics, result, user.getId(), LocalTime.of(0, 30));
    }

    @Test
    public void testCreateMedicFromCommandRejectsDuplicateIdNumber() {
        // 1. Precondiciones
        Map<UUID, Medic> medics = storeCreatedMedics(medicUser());
        when(userServiceMock.isIdNumberInUse(ID_NUMBER, null)).thenReturn(true);
        CreateMedicCommand command = new CreateMedicCommand(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE,
                LICENSE_NUMBER, SPECIALTY, "password", null, "Address", "City", "1234", "Country", "es", 30);

        // 2. Ejercitar la clase bajo prueba
        ConflictException exception = assertThrows(ConflictException.class, () -> medicService.create(command));

        // 3. Postcondiciones
        assertEquals("One or more unique fields already exist", exception.getMessage());
        assertEquals("idNumber", exception.getField());
        assertEquals("alreadyExists", exception.getFieldErrors().get("idNumber"));
        assertTrue(medics.isEmpty());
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
        Medic existing = givenEditableMedic();
        existing.setAppointmentPrice(new BigDecimal("18500.50"));
        existing.replaceAcceptedCoverageNames(Set.of("OSDE"));
        UUID medicId = existing.getId();
        UpdateMedicCommand command = profileUpdate(medicId);
        AuthenticatedActor actor = new AuthenticatedActor(medicId, AuthenticatedActor.Role.MEDIC);

        LocalDateTime persistedRevision = LocalDateTime.of(2026, 12, 4, 15, 0, 0, 123456000);
        doAnswer(invocation -> {
            invocation.<Medic>getArgument(0).setUpdatedAt(persistedRevision);
            return null;
        }).when(medicDaoMock).refreshAfterUpdate(existing);

        // 2. Ejercitar la clase bajo prueba
        Medic result = medicService.update(command, actor, revision -> true);
        assertEquals(persistedRevision, result.getUpdatedAt());

        // 3. Postcondiciones
        assertNotNull(result);
        assertEquals(medicId, result.getId());
        assertMedicDetails(existing, "María Elena", "Neurology", "New address", LocalTime.of(0, 30));
        assertMedicDetails(result, "María Elena", "Neurology", "New address", LocalTime.of(0, 30));
        assertEquals(new BigDecimal("18500.50"), result.getAppointmentPrice());
        assertEquals(Set.of("OSDE"), result.getAcceptedCoverageNames());
    }

    @Test
    public void rejectsAnObsoleteProfileRevisionWithoutOverwritingTheProfile() {
        Medic existing = givenEditableMedic();
        LocalDateTime openedRevision = LocalDateTime.of(2026, 11, 25, 10, 0);
        existing.setUpdatedAt(openedRevision.plusMinutes(1));
        AuthenticatedActor actor = new AuthenticatedActor(existing.getId(), AuthenticatedActor.Role.MEDIC);

        assertThrows(StaleResourceException.class,
                () -> medicService.update(profileUpdate(existing.getId()), actor, openedRevision::equals));

        assertEquals(FIRST, existing.getFirstName());
        assertEquals("Old address", existing.getAddress());
        assertEquals(openedRevision.plusMinutes(1), existing.getUpdatedAt());
    }

    @Test
    public void updateConsultationDetailsReplacesCoveragesAndSupportsClearing() {
        Medic existing = givenEditableMedic();
        existing.replaceAcceptedCoverageNames(Set.of("Old coverage"));
        AuthenticatedActor actor = new AuthenticatedActor(existing.getId(), AuthenticatedActor.Role.MEDIC);

        Medic updated = medicService.update(consultationUpdate(existing.getId(), new BigDecimal("1234.50"),
                List.of(" OSDE ", "osde")), actor, revision -> true);
        assertEquals(new BigDecimal("1234.50"), updated.getAppointmentPrice());
        assertEquals(Set.of("OSDE"), updated.getAcceptedCoverageNames());

        Medic cleared = medicService.update(consultationUpdate(existing.getId(), null, List.of()), actor, revision -> true);
        assertTrue(cleared.getAcceptedCoverageNames().isEmpty());
        assertEquals(new BigDecimal("1234.50"), cleared.getAppointmentPrice());
    }

    @Test
    public void rejectsInvalidConsultationFieldsWithoutChangingExistingDetails() {
        Medic existing = givenEditableMedic();
        existing.setAppointmentPrice(new BigDecimal("500.00"));
        existing.replaceAcceptedCoverageNames(Set.of("OSDE"));
        AuthenticatedActor actor = new AuthenticatedActor(existing.getId(), AuthenticatedActor.Role.MEDIC);

        for (String invalid : List.of("-1", "100000000", "12.345")) {
            assertThrows(InvalidParameterException.class, () -> medicService.update(
                    consultationUpdate(existing.getId(), new BigDecimal(invalid), List.of()), actor, revision -> true));
        }
        assertThrows(InvalidParameterException.class, () -> medicService.update(
                consultationUpdate(existing.getId(), null, List.of(" ")), actor, revision -> true));
        assertEquals(new BigDecimal("500.00"), existing.getAppointmentPrice());
        assertEquals(Set.of("OSDE"), existing.getAcceptedCoverageNames());
    }

    @Test
    public void testUpdateMedicFromCommandRejectsDifferentActor() {
        // 1. Precondiciones
        Medic existing = givenEditableMedic();
        UpdateMedicCommand command = profileUpdate(existing.getId());
        AuthenticatedActor actor = new AuthenticatedActor(UUID.randomUUID(), AuthenticatedActor.Role.MEDIC);

        // 2. Ejercitar la clase bajo prueba
        ForbiddenOperationException exception = assertThrows(ForbiddenOperationException.class,
                () -> medicService.update(command, actor, revision -> true));

        // 3. Postcondiciones
        assertEquals("Forbidden operation", exception.getMessage());
        assertMedicDetails(existing, FIRST, SPECIALTY, "Old address", LocalTime.of(0, 30));
    }

    private Map<UUID, Medic> storeCreatedMedics(User user) {
        Map<UUID, Medic> medics = new HashMap<>();
        // A duplicate identity can stop registration before the writes.
        lenient().when(userServiceMock.create(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, "password", "es"))
                .thenReturn(user);
        lenient().when(medicDaoMock.create(eq(user.getId()), anyString(), anyString())).thenAnswer(invocation -> {
            Medic medic = new Medic(user, invocation.getArgument(1), invocation.getArgument(2));
            medic.setId(UUID.randomUUID());
            medics.put(medic.getId(), medic);
            return medic;
        });
        stubOfficeUpdates(medics);
        stubConsultationUpdates(medics);
        return medics;
    }

    private Medic givenEditableMedic() {
        User user = medicUser();
        Medic medic = new Medic(user, LICENSE_NUMBER, SPECIALTY);
        medic.setId(UUID.randomUUID());
        medic.setName(FIRST);
        medic.setAddress("Old address");
        medic.setCity("City");
        medic.setPostalCode("1234");
        medic.setCountry("Country");

        // These operations may go unused when authorization rejects the update.
        lenient().when(medicDaoMock.findByIdForUpdate(medic.getId())).thenReturn(Optional.of(medic));
        lenient().when(medicDaoMock.findByLicenseNumber(LICENSE_NUMBER)).thenReturn(Optional.of(medic));
        lenient().when(medicDaoMock.update(eq(medic.getId()), anyString(), anyString(), anyString(), anyString(),
                        anyString(), anyString())).thenAnswer(invocation -> {
            medic.setLicenseNumber(invocation.getArgument(1));
            medic.setSpecialty(invocation.getArgument(2));
            medic.setAddress(invocation.getArgument(3));
            medic.setCity(invocation.getArgument(4));
            medic.setPostalCode(invocation.getArgument(5));
            medic.setCountry(invocation.getArgument(6));
            return medic;
        });
        lenient().when(userServiceMock.update(eq(user.getId()), anyString(), anyString(), any(LocalDate.class),
                        anyString(), anyString(), anyString())).thenAnswer(invocation -> {
            user.setFirstName(invocation.getArgument(1));
            user.setLastName(invocation.getArgument(2));
            user.setDateOfBirth(invocation.getArgument(3));
            user.setEmail(invocation.getArgument(4));
            user.setMobile(invocation.getArgument(5));
            user.setLocale(invocation.getArgument(6));
            return user;
        });
        stubOfficeUpdates(Map.of(medic.getId(), medic));
        stubConsultationUpdates(Map.of(medic.getId(), medic));
        return medic;
    }

    private void stubConsultationUpdates(Map<UUID, Medic> medics) {
        lenient().when(medicDaoMock.updateConsultationDetails(any(UUID.class), nullable(BigDecimal.class), any()))
                .thenAnswer(invocation -> {
                    Medic medic = medics.get(invocation.getArgument(0));
                    BigDecimal price = invocation.getArgument(1);
                    Set<String> names = invocation.getArgument(2);
                    if (price != null) medic.setAppointmentPrice(price);
                    if (names != null) medic.replaceAcceptedCoverageNames(names);
                    return medic;
                });
    }

    private void stubOfficeUpdates(Map<UUID, Medic> medics) {
        lenient().when(medicDaoMock.updateOfficeData(any(UUID.class), anyString(), anyString(), anyString(),
                        anyString(), anyString(), nullable(LocalTime.class))).thenAnswer(invocation -> {
            Medic medic = medics.get(invocation.getArgument(0));
            if (medic == null) {
                return null;
            }
            medic.setName(invocation.getArgument(1));
            medic.setAddress(invocation.getArgument(2));
            medic.setCity(invocation.getArgument(3));
            medic.setPostalCode(invocation.getArgument(4));
            medic.setCountry(invocation.getArgument(5));
            medic.setAppointmentDuration(invocation.getArgument(6));
            return medic;
        });
    }

    private static User medicUser() {
        User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH, "es");
        user.setId(UUID.randomUUID());
        return user;
    }

    private static UpdateMedicCommand profileUpdate(UUID medicId) {
        return new UpdateMedicCommand(medicId, "María Elena", null, null, null, null,
                "Neurology", null, null, "New address", null, null, null, null);
    }

    private static UpdateMedicCommand consultationUpdate(UUID medicId, BigDecimal price, List<String> names) {
        return new UpdateMedicCommand(medicId, null, null, null, null, null, null, null,
                null, null, null, null, null, null, price, names);
    }

    private static void assertCreatedMedic(Map<UUID, Medic> medics, Medic result, UUID userId, LocalTime duration) {
        assertEquals(1, medics.size());
        assertNotNull(result);
        Medic stored = medics.get(result.getId());
        assertNotNull(stored);
        assertEquals(userId, stored.getUser().getId());
        assertMedicDetails(stored, FIRST, SPECIALTY, "Address", duration);
        assertMedicDetails(result, FIRST, SPECIALTY, "Address", duration);
    }

    private static void assertMedicDetails(Medic medic, String firstName, String specialty, String address,
                                           LocalTime duration) {
        assertEquals(firstName, medic.getFirstName());
        assertEquals(LAST, medic.getLastName());
        assertEquals(DOB, medic.getDateOfBirth());
        assertEquals(EMAIL, medic.getEmail());
        assertEquals(MOBILE, medic.getMobile());
        assertEquals("es", medic.getUser().getLocale());
        assertEquals(LICENSE_NUMBER, medic.getLicenseNumber());
        assertEquals(specialty, medic.getSpecialty());
        assertEquals(FIRST, medic.getName());
        assertEquals(address, medic.getAddress());
        assertEquals("City", medic.getCity());
        assertEquals("1234", medic.getPostalCode());
        assertEquals("Country", medic.getCountry());
        assertEquals(duration, medic.getAppointmentDuration());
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
