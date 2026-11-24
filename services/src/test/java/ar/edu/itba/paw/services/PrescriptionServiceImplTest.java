package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.model.*;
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
		when(prescriptionDaoMock.findById(created.getId())).thenReturn(Optional.of(created));

        // 2. Ejercitar la class under test
		Prescription result = prescriptionService.create(patientId, medicId, "Desc", "2x/day", files, null);

        // 3. Postcondiciones
		assertNotNull(result);
		assertEquals("Desc", result.getDescription());
		assertEquals("2x/day", result.getFrequency());
	}

	@Test
	public void testUpdateSuccess() {
        // 1. Precondiciones
		UUID prescId = UUID.randomUUID();
		Prescription existing = new Prescription();
		existing.setId(prescId);
		existing.setDescription("Old");
		existing.setFrequency("1x/day");

		Prescription updated = new Prescription();
		updated.setId(prescId);
		updated.setDescription("New");
		updated.setFrequency("3x/day");

		when(prescriptionDaoMock.findById(prescId)).thenReturn(Optional.of(existing));
		when(prescriptionDaoMock.update(eq(prescId), eq("New"), eq("3x/day"))).thenReturn(updated);

        // 2. Ejercitar la class under test
		Prescription res = prescriptionService.update(prescId, "New", "3x/day");

        // 3. Postcondiciones
		assertNotNull(res);
		assertEquals("New", res.getDescription());
		assertEquals("3x/day", res.getFrequency());
	}

}
