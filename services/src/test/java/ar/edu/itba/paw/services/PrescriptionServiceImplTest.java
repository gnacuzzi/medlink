package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.model.*;
import ar.edu.itba.paw.model.exceptions.ForbiddenOperationException;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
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
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class PrescriptionServiceImplTest {

	private static final UUID PRESC_FOLDER_ID = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");
	private static final String ID_NUMBER = "DNI1234567";
	private static final String FIRST = "Juan";
	private static final String LAST = "Pérez";
	private static final LocalDate DOB = LocalDate.of(1990, 1, 1);
	private static final String EMAIL = "juan@example.com";
	private static final String MOBILE = "+54-11-5555-0000";
	private static final String PWD_HASH = "$2a$10$hashDeEjemplo";
	private static final String LICENSE_NUMBER = "MP123456";
	private static final String SPECIALTY = "Cardiología";

	@InjectMocks
	private PrescriptionServiceImpl prescriptionService;

	@Mock
	private PrescriptionDao prescriptionDaoMock;

	@Mock
	private FileService fileServiceMock;

	@Mock
	private PatientDao patientDaoMock;

	@Mock
	private MedicDao medicDaoMock;

	@Mock
	private EmailService emailServiceMock;

	@Mock
	private AppointmentService appointmentServiceMock;

	@Mock
	private ExamDao examDaoMock;

	@Test
	public void testCreateSuccess() {
        // 1. Precondiciones
		UUID patientId = UUID.randomUUID();
		UUID medicId = UUID.randomUUID();
		List<File> files = List.of();

		when(fileServiceMock.createFolder()).thenReturn(PRESC_FOLDER_ID);

		User user = new User(ID_NUMBER, FIRST, LAST, DOB, EMAIL, MOBILE, PWD_HASH, "es");
		Patient patient = new Patient(user, "OSDE", "Plan 210", "12345678");
		User medicUser = new User("DNI8765432", "Dr. María", "González",
				LocalDate.of(1985,5,15), "maria@example.com", "+54-11-5555-0001", PWD_HASH, "es");
		Medic medic = new Medic(medicUser, LICENSE_NUMBER, SPECIALTY);

		when(patientDaoMock.findById(patientId)).thenReturn(Optional.of(patient));
		when(medicDaoMock.findById(medicId)).thenReturn(Optional.of(medic));

		Prescription created = new Prescription();
		created.setId(UUID.randomUUID());
		created.setPatient(patient);
		created.setMedic(medic);
		created.setDescription("Desc");
		created.setFrequency("2x/day");

		when(prescriptionDaoMock.create(eq(patientId), eq(medicId), eq(null),
		                               eq("Desc"), eq("2x/day"), eq(PRESC_FOLDER_ID)))
				.thenReturn(created);
        // 2. Ejercitar la class under test
		Prescription result = prescriptionService.create(patientId, medicId, "Desc", "2x/day", files, null);

        // 3. Postcondiciones
		assertNotNull(result);
		assertEquals("Desc", result.getDescription());
		assertEquals("2x/day", result.getFrequency());
	}

	@Test
	public void testCreateUseCaseFromOwnedAppointmentSuccess() {
        // 1. Precondiciones
		UUID patientId = UUID.randomUUID();
		UUID medicId = UUID.randomUUID();
		UUID appointmentId = UUID.randomUUID();
		UUID stagedFileId = UUID.randomUUID();
		Patient patient = new Patient(patientId);
		Medic medic = new Medic(medicId);
		Appointment appointment = new Appointment();
		appointment.setPatient(patient);
		appointment.setMedic(medic);
		File staged = new File(stagedFileId, UUID.randomUUID(), "prescription.pdf",
				"%PDF-1.7".getBytes(), null, null);
		File persistedFile = new File(UUID.randomUUID(), PRESC_FOLDER_ID, "prescription.pdf",
				staged.getFile(), null, null);
		Prescription created = new Prescription();
		created.setId(UUID.randomUUID());
		created.setPatient(patient);
		created.setMedic(medic);
		when(medicDaoMock.findById(medicId)).thenReturn(Optional.of(medic));
		when(appointmentServiceMock.findById(appointmentId)).thenReturn(Optional.of(appointment));
		when(fileServiceMock.findById(stagedFileId)).thenReturn(Optional.of(staged));
		when(fileServiceMock.createFolder()).thenReturn(PRESC_FOLDER_ID);
		when(fileServiceMock.create(eq(PRESC_FOLDER_ID), anyList())).thenReturn(List.of(persistedFile));
		when(prescriptionDaoMock.create(patientId, medicId, appointmentId,
				"Take one tablet", "Once a day", PRESC_FOLDER_ID)).thenReturn(created);
		CreatePrescriptionCommand command = new CreatePrescriptionCommand(
				patientId, medicId, appointmentId, " Take one tablet ", " Once a day ", List.of(stagedFileId));
		AuthenticatedActor actor = new AuthenticatedActor(medicId, AuthenticatedActor.Role.MEDIC);

        // 2. Ejercitar la class under test
		Prescription result = prescriptionService.create(command, actor);

        // 3. Postcondiciones
		assertSame(created, result);
		assertEquals(List.of(persistedFile), result.getPrescriptionFiles());
		verify(fileServiceMock).discardStagedFiles(List.of(stagedFileId));
		verify(prescriptionDaoMock, never()).findById(created.getId());
	}

	@Test
	public void testCreateUseCaseRejectsAppointmentOwnedByAnotherMedic() {
        // 1. Precondiciones
		UUID medicId = UUID.randomUUID();
		UUID appointmentId = UUID.randomUUID();
		Medic medic = new Medic(medicId);
		Appointment appointment = new Appointment();
		appointment.setMedic(new Medic(UUID.randomUUID()));
		appointment.setPatient(new Patient(UUID.randomUUID()));
		when(medicDaoMock.findById(medicId)).thenReturn(Optional.of(medic));
		when(appointmentServiceMock.findById(appointmentId)).thenReturn(Optional.of(appointment));
		CreatePrescriptionCommand command = new CreatePrescriptionCommand(
				null, medicId, appointmentId, "Description", "Daily", List.of());
		AuthenticatedActor actor = new AuthenticatedActor(medicId, AuthenticatedActor.Role.MEDIC);

        // 2. Ejercitar la class under test
		assertThrows(ForbiddenOperationException.class, () -> prescriptionService.create(command, actor));

        // 3. Postcondiciones
		verify(fileServiceMock, never()).createFolder();
		verify(prescriptionDaoMock, never()).create(any(), any(), any(), anyString(), anyString(), any());
	}

	@Test
	public void testCreateUseCaseRejectsPatientWithoutCareRelationship() {
        // 1. Precondiciones
		UUID patientId = UUID.randomUUID();
		UUID medicId = UUID.randomUUID();
		Medic medic = new Medic(medicId);
		User medicUser = new User();
		medicUser.setEmail("medic@example.com");
		medic.setUser(medicUser);
		when(medicDaoMock.findById(medicId)).thenReturn(Optional.of(medic));
		when(patientDaoMock.findById(patientId)).thenReturn(Optional.of(new Patient(patientId)));
		CreatePrescriptionCommand command = new CreatePrescriptionCommand(
				patientId, null, null, "Description", "Daily", List.of());
		AuthenticatedActor actor = new AuthenticatedActor(medicId, AuthenticatedActor.Role.MEDIC);

        // 2. Ejercitar la class under test
		assertThrows(ForbiddenOperationException.class, () -> prescriptionService.create(command, actor));

        // 3. Postcondiciones
		verify(fileServiceMock, never()).createFolder();
	}

	@Test
	public void testCreateUseCaseForPatientWithAppointmentHistorySuccess() {
        // 1. Precondiciones
		UUID patientId = UUID.randomUUID();
		UUID medicId = UUID.randomUUID();
		Patient patient = new Patient(patientId);
		Medic medic = new Medic(medicId);
		User medicUser = new User();
		medicUser.setEmail("medic@example.com");
		medic.setUser(medicUser);
		Prescription created = new Prescription();
		created.setId(UUID.randomUUID());
		created.setPatient(patient);
		created.setMedic(medic);
		when(medicDaoMock.findById(medicId)).thenReturn(Optional.of(medic));
		when(patientDaoMock.findById(patientId)).thenReturn(Optional.of(patient));
		when(appointmentServiceMock.hasAppointmentWithMedic(patientId, "medic@example.com")).thenReturn(true);
		when(fileServiceMock.createFolder()).thenReturn(PRESC_FOLDER_ID);
		when(prescriptionDaoMock.create(patientId, medicId, null,
				"Description", "Daily", PRESC_FOLDER_ID)).thenReturn(created);
		CreatePrescriptionCommand command = new CreatePrescriptionCommand(
				patientId, null, null, "Description", "Daily", List.of());
		AuthenticatedActor actor = new AuthenticatedActor(medicId, AuthenticatedActor.Role.MEDIC);

        // 2. Ejercitar la class under test
		Prescription result = prescriptionService.create(command, actor);

        // 3. Postcondiciones
		assertSame(created, result);
		verify(prescriptionDaoMock).create(
				patientId, medicId, null, "Description", "Daily", PRESC_FOLDER_ID);
	}

	@Test
	public void testCreateRejectsFolderCreationFailure() {
        // 1. Precondiciones
		UUID patientId = UUID.randomUUID();
		UUID medicId = UUID.randomUUID();
		when(patientDaoMock.findById(patientId)).thenReturn(Optional.of(new Patient(patientId)));
		when(medicDaoMock.findById(medicId)).thenReturn(Optional.of(new Medic(medicId)));
		when(fileServiceMock.createFolder()).thenReturn(null);

        // 2. Ejercitar la class under test
		assertThrows(InvalidParameterException.class,
				() -> prescriptionService.create(patientId, medicId, "Desc", "Daily", List.of(), null));

        // 3. Postcondiciones
		verify(prescriptionDaoMock, never()).create(any(), any(), any(), anyString(), anyString(), any());
	}

	@Test
	public void testCreateDoesNotPersistPrescriptionWhenFileCreationFails() {
        // 1. Precondiciones
		UUID patientId = UUID.randomUUID();
		UUID medicId = UUID.randomUUID();
		File file = new File("prescription.pdf", "%PDF-1.7".getBytes());
		when(patientDaoMock.findById(patientId)).thenReturn(Optional.of(new Patient(patientId)));
		when(medicDaoMock.findById(medicId)).thenReturn(Optional.of(new Medic(medicId)));
		when(fileServiceMock.createFolder()).thenReturn(PRESC_FOLDER_ID);
		when(fileServiceMock.create(PRESC_FOLDER_ID, List.of(file)))
				.thenReturn(java.util.Collections.singletonList(null));

        // 2. Ejercitar la class under test
		assertThrows(InvalidParameterException.class,
				() -> prescriptionService.create(patientId, medicId, "Desc", "Daily", List.of(file), null));

        // 3. Postcondiciones
		verify(prescriptionDaoMock, never()).create(any(), any(), any(), anyString(), anyString(), any());
	}

}
