package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.model.*;
import ar.edu.itba.paw.model.exceptions.ForbiddenOperationException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ClinicalReadAuthorizationTest {

    private static final UUID PATIENT_A = UUID.fromString("10000000-0000-0000-0000-000000000001");
    private static final UUID PATIENT_B = UUID.fromString("10000000-0000-0000-0000-000000000002");
    private static final UUID MEDIC_A = UUID.fromString("20000000-0000-0000-0000-000000000001");
    private static final UUID MEDIC_B = UUID.fromString("20000000-0000-0000-0000-000000000002");
    private static final AuthenticatedActor PATIENT_ACTOR =
            new AuthenticatedActor(PATIENT_A, AuthenticatedActor.Role.PATIENT);
    private static final AuthenticatedActor MEDIC_ACTOR =
            new AuthenticatedActor(MEDIC_A, AuthenticatedActor.Role.MEDIC);

    @Mock private AppointmentDao appointmentDao;
    @Mock private ScheduleService scheduleService;
    @Mock private MedicService medicService;
    @Mock private EmailService emailService;
    @Mock private ExamDao examDao;
    @Mock private FileService fileService;
    @Mock private FileDao fileDao;
    @Mock private PatientDao patientDao;
    @Mock private MedicDao medicDao;
    @Mock private PrescriptionDao prescriptionDao;
    @Mock private RequestPrescriptionDao requestDao;

    private AppointmentServiceImpl appointmentService;
    private ExamServiceImpl examService;
    private PrescriptionServiceImpl prescriptionService;
    private RequestPrescriptionServiceImpl requestService;

    @Before
    public void setUp() {
        appointmentService = new AppointmentServiceImpl(
                appointmentDao, scheduleService, medicService, emailService);
        examService = new ExamServiceImpl(
                examDao, fileService, fileDao, emailService, appointmentService, patientDao, medicDao);
        prescriptionService = new PrescriptionServiceImpl(
                prescriptionDao, fileService, emailService, appointmentService, patientDao, medicDao, examDao);
        requestService = new RequestPrescriptionServiceImpl(requestDao, prescriptionService, fileService);
    }

    @Test
    public void patientCannotListAnotherPatientsAppointments() {
        final AppointmentFilter filter = new AppointmentFilter(
                null, PATIENT_B, null, null, null, false, 1, 10);

        assertThrows(ForbiddenOperationException.class,
                () -> appointmentService.findAll(filter, PATIENT_ACTOR));
    }

    @Test
    public void medicCannotListAnotherMedicsExams() {
        final ExamFilter filter = new ExamFilter(null, null, MEDIC_B, null, null, 1, 10);

        assertThrows(ForbiddenOperationException.class,
                () -> examService.findAll(filter, MEDIC_ACTOR));
    }

    @Test
    public void patientCannotListAnotherPatientsPrescriptions() {
        final PrescriptionFilter filter = new PrescriptionFilter(null, PATIENT_B, null, null, 1, 10);

        assertThrows(ForbiddenOperationException.class,
                () -> prescriptionService.findAll(filter, PATIENT_ACTOR));
    }

    @Test
    public void medicCannotListAnotherMedicsPrescriptionRequests() {
        final RequestPrescriptionFilter filter =
                new RequestPrescriptionFilter(null, MEDIC_B, null, null, 1, 10);

        assertThrows(ForbiddenOperationException.class,
                () -> requestService.findAll(filter, MEDIC_ACTOR));
    }

    @Test
    public void patientAppointmentListIsScopedWhenQueryOmitsPatientId() {
        Appointment owned = appointment(UUID.randomUUID());
        owned.setPatient(new Patient(PATIENT_A));
        when(appointmentDao.findAll(null, PATIENT_A, null, null, false, 1, 10)).thenReturn(singleItemPage(owned));

        PaginatedResult<Appointment> result = appointmentService.findAll(
                new AppointmentFilter(null, null, null, null, null, false, 1, 10), PATIENT_ACTOR);

        assertEquals(List.of(owned.getId()), result.getItems().stream().map(Appointment::getId).toList());
        assertEquals(PATIENT_A, result.getItems().get(0).getPatient().getId());
    }

    @Test
    public void medicExamListIsScopedWhenQueryOmitsMedicId() {
        Exam owned = exam(UUID.randomUUID());
        owned.setMedic(new Medic(MEDIC_A));
        when(examDao.findAll(null, null, null, MEDIC_A, null, 1, 10)).thenReturn(singleItemPage(owned));

        PaginatedResult<Exam> result = examService.findAll(new ExamFilter(null, null, null, null, null, 1, 10), MEDIC_ACTOR);

        assertEquals(List.of(owned.getId()), result.getItems().stream().map(Exam::getId).toList());
        assertEquals(MEDIC_A, result.getItems().get(0).getMedic().getId());
    }

    @Test
    public void patientPrescriptionListIsScopedWhenQueryOmitsPatientId() {
        Prescription owned = prescription(UUID.randomUUID());
        owned.setPatient(new Patient(PATIENT_A));
        when(prescriptionDao.findAll(null, PATIENT_A, null, 1, 10, null)).thenReturn(singleItemPage(owned));

        PaginatedResult<Prescription> result = prescriptionService.findAll(
                new PrescriptionFilter(null, null, null, null, 1, 10), PATIENT_ACTOR);

        assertEquals(List.of(owned.getId()), result.getItems().stream().map(Prescription::getId).toList());
        assertEquals(PATIENT_A, result.getItems().get(0).getPatient().getId());
    }

    @Test
    public void patientCanFilterExamsByAppointmentWithinTheirOwnScope() {
        final UUID appointmentId = UUID.randomUUID();
        Exam owned = exam(UUID.randomUUID());
        owned.setPatient(new Patient(PATIENT_A));
        Appointment linked = appointment(appointmentId);
        linked.setPatient(owned.getPatient());
        owned.setAppointment(linked);
        when(examDao.findAll(appointmentId, PATIENT_A, null, null, null, 1, 10)).thenReturn(singleItemPage(owned));

        PaginatedResult<Exam> result = examService.findAll(
                new ExamFilter(appointmentId, null, null, null, null, 1, 10), PATIENT_ACTOR);

        assertEquals(List.of(owned.getId()), result.getItems().stream().map(Exam::getId).toList());
        assertEquals(PATIENT_A, result.getItems().get(0).getPatient().getId());
        assertEquals(appointmentId, result.getItems().get(0).getAppointment().getId());
    }

    @Test
    public void patientCanFilterPrescriptionsByAppointmentWithinTheirOwnScope() {
        final UUID appointmentId = UUID.randomUUID();
        Prescription owned = prescription(UUID.randomUUID());
        owned.setPatient(new Patient(PATIENT_A));
        Appointment linked = appointment(appointmentId);
        linked.setPatient(owned.getPatient());
        owned.setAppointment(linked);
        when(prescriptionDao.findAll(appointmentId, PATIENT_A, null, 1, 10, null)).thenReturn(singleItemPage(owned));

        PaginatedResult<Prescription> result = prescriptionService.findAll(
                new PrescriptionFilter(appointmentId, null, null, null, 1, 10), PATIENT_ACTOR);

        assertEquals(List.of(owned.getId()), result.getItems().stream().map(Prescription::getId).toList());
        assertEquals(PATIENT_A, result.getItems().get(0).getPatient().getId());
        assertEquals(appointmentId, result.getItems().get(0).getAppointment().getId());
    }

    @Test
    public void medicRequestListIsScopedWhenQueryOmitsMedicId() {
        RequestPrescription owned = request(UUID.randomUUID());
        owned.setMedic(new Medic(MEDIC_A));
        when(requestDao.findAll(null, MEDIC_A, null, null, 1, 10)).thenReturn(singleItemPage(owned));

        PaginatedResult<RequestPrescription> result = requestService.findAll(
                new RequestPrescriptionFilter(null, null, null, null, 1, 10), MEDIC_ACTOR);

        assertEquals(List.of(owned.getId()), result.getItems().stream().map(RequestPrescription::getId).toList());
        assertEquals(MEDIC_A, result.getItems().get(0).getMedic().getId());
    }

    @Test
    public void patientCannotOpenAnotherPatientsExam() {
        final UUID id = UUID.randomUUID();
        when(examDao.findById(id)).thenReturn(Optional.of(exam(id)));

        assertThrows(ForbiddenOperationException.class,
                () -> examService.findById(id, PATIENT_ACTOR));
    }

    @Test
    public void medicCannotOpenAnotherMedicsPrescription() {
        final UUID id = UUID.randomUUID();
        when(prescriptionDao.findById(id)).thenReturn(Optional.of(prescription(id)));

        assertThrows(ForbiddenOperationException.class,
                () -> prescriptionService.findById(id, MEDIC_ACTOR));
    }

    @Test
    public void patientCannotOpenAnotherPatientsAppointment() {
        final UUID id = UUID.randomUUID();
        when(appointmentDao.findDetailById(id)).thenReturn(Optional.of(appointment(id)));

        assertThrows(ForbiddenOperationException.class,
                () -> appointmentService.findById(id, PATIENT_ACTOR));
    }

    @Test
    public void medicCannotOpenAnotherMedicsPrescriptionRequest() {
        final UUID id = UUID.randomUUID();
        when(requestDao.findById(id)).thenReturn(Optional.of(request(id)));

        assertThrows(ForbiddenOperationException.class,
                () -> requestService.findById(id, MEDIC_ACTOR));
    }

    private Appointment appointment(final UUID id) {
        final Appointment value = new Appointment();
        value.setId(id);
        value.setPatient(new Patient(PATIENT_B));
        value.setMedic(new Medic(MEDIC_B));
        return value;
    }

    private Exam exam(final UUID id) {
        final Exam value = new Exam();
        value.setId(id);
        value.setPatient(new Patient(PATIENT_B));
        value.setMedic(new Medic(MEDIC_B));
        return value;
    }

    private Prescription prescription(final UUID id) {
        final Prescription value = new Prescription();
        value.setId(id);
        value.setPatient(new Patient(PATIENT_B));
        value.setMedic(new Medic(MEDIC_B));
        return value;
    }

    private RequestPrescription request(final UUID id) {
        final RequestPrescription value = new RequestPrescription();
        value.setId(id);
        value.setPatient(new Patient(PATIENT_B));
        value.setMedic(new Medic(MEDIC_B));
        return value;
    }

    private <T> PaginatedResult<T> singleItemPage(T item) {
        return new PaginatedResult<>(List.of(item), 1, 10, 1, 1);
    }
}
