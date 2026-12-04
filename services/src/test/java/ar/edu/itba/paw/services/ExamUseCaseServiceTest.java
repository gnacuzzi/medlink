package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.CreateExamCommand;
import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.interfaces.ExamDao;
import ar.edu.itba.paw.interfaces.FileDao;
import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.interfaces.MedicDao;
import ar.edu.itba.paw.interfaces.PatientDao;
import ar.edu.itba.paw.interfaces.UpdateExamCommand;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.ExamStatus;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.exceptions.ConflictException;
import ar.edu.itba.paw.model.exceptions.ForbiddenOperationException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class ExamUseCaseServiceTest {

    private static final UUID MEDIC_ID = UUID.randomUUID();
    private static final UUID PATIENT_ID = UUID.randomUUID();
    private static final AuthenticatedActor MEDIC =
            new AuthenticatedActor(MEDIC_ID, AuthenticatedActor.Role.MEDIC);
    private static final AuthenticatedActor PATIENT =
            new AuthenticatedActor(PATIENT_ID, AuthenticatedActor.Role.PATIENT);

    @Mock private ExamDao examDao;
    @Mock private FileService fileService;
    @Mock private FileDao fileDao;
    @Mock private EmailService emailService;
    @Mock private AppointmentService appointmentService;
    @Mock private PatientDao patientDao;
    @Mock private MedicDao medicDao;
    @InjectMocks private ExamServiceImpl examService;

    @Test
    public void examObservationEmailIsSentOnlyAfterCommit() {
        final UUID examId = UUID.randomUUID();
        final UUID resultFolderId = UUID.randomUUID();
        final Exam existing = exam(examId, resultFolderId, ExamStatus.PENDING_DOCTOR);
        final User patientUser = new User();
        patientUser.setEmail("patient@example.com");
        patientUser.setLocale("en");
        existing.getPatient().setUser(patientUser);
        givenExamStore(existing);
        when(fileDao.existsAnyInFolder(resultFolderId)).thenReturn(true);
        final List<String> sentComments = new ArrayList<>();
        doAnswer(invocation -> {
            final Exam emailedExam = invocation.getArgument(1);
            sentComments.add(emailedExam.getResultResponse());
            return null;
        }).when(emailService).sendExamCommentAddedEmail(eq("patient@example.com"), any(Exam.class), eq("en"));

        final TransactionTemplate transaction = transaction();
        transaction.executeWithoutResult(status -> {
            examService.update(new UpdateExamCommand(examId, null, null, "Rolled back"), MEDIC, value -> true);
            assertTrue(sentComments.isEmpty());
            status.setRollbackOnly();
        });
        assertTrue(sentComments.isEmpty());

        transaction.executeWithoutResult(status -> {
            examService.update(new UpdateExamCommand(examId, null, null, "Saved"), MEDIC, value -> true);
            assertTrue(sentComments.isEmpty());
        });
        assertEquals(List.of("Saved"), sentComments);
    }

    @Test
    public void createUsesAuthenticatedMedicAndReturnsCreatedAggregate() throws Exception {
        final Patient patient = new Patient(PATIENT_ID);
        final Medic medic = new Medic(MEDIC_ID);
        final Set<UUID> folders = givenExamFolders();
        final Map<UUID, Exam> exams = givenExamStore();
        when(medicDao.findById(MEDIC_ID)).thenReturn(Optional.of(medic));
        when(patientDao.findById(PATIENT_ID)).thenReturn(Optional.of(patient));
        final CreateExamCommand command = new CreateExamCommand(
                PATIENT_ID, null, null, " Blood analysis ", " LAB ", Collections.emptyList());

        final Exam result = examService.create(command, MEDIC);

        assertEquals(1, exams.size());
        assertEquals(2, folders.size());
        Exam stored = exams.get(result.getId());
        assertNotNull(stored);
        assertEquals(PATIENT_ID, stored.getPatient().getId());
        assertEquals(MEDIC_ID, stored.getMedic().getId());
        assertNull(stored.getAppointment());
        assertEquals("Blood analysis", stored.getDescription());
        assertEquals("LAB", stored.getType());
        assertEquals(ExamStatus.PENDING_PATIENT, stored.getStatus());
        assertEquals(Set.of(stored.getOrderFolderId(), stored.getResultFolderId()), folders);
        assertNotNull(ExamServiceImpl.class
                .getMethod("create", CreateExamCommand.class, AuthenticatedActor.class)
                .getAnnotation(Transactional.class));
    }

    @Test
    public void createSendsSavedOrderFilesOnlyAfterCommit() {
        final User patientUser = new User();
        patientUser.setEmail("patient@example.com");
        patientUser.setLocale("en");
        givenExamFolders();
        final Map<UUID, Exam> exams = givenExamStore();
        when(medicDao.findById(MEDIC_ID)).thenReturn(Optional.of(new Medic(MEDIC_ID)));
        when(patientDao.findById(PATIENT_ID)).thenReturn(Optional.of(new Patient(PATIENT_ID)));
        when(examDao.findById(any(UUID.class))).thenAnswer(invocation -> {
            Exam saved = exams.get(invocation.getArgument(0));
            saved.getPatient().setUser(patientUser);
            return Optional.of(saved);
        });
        final UUID stagedId = UUID.randomUUID();
        final byte[] bytes = {1, 2, 3};
        when(fileService.findById(stagedId)).thenReturn(Optional.of(new File("order.pdf", bytes)));
        when(fileService.create(any(UUID.class), eq("order.pdf"), any(byte[].class))).thenAnswer(invocation ->
                new File(UUID.randomUUID(), invocation.getArgument(0), invocation.getArgument(1),
                        invocation.getArgument(2), null, null));

        final List<File> sent = new ArrayList<>();
        doAnswer(invocation -> {
            sent.addAll(invocation.<List<File>>getArgument(2));
            return null;
        }).when(emailService).sendExamRequestEmail(eq("patient@example.com"), any(Exam.class), anyList(), eq("en"));

        final CreateExamCommand command = new CreateExamCommand(
                PATIENT_ID, null, null, "Blood analysis", "LAB", List.of(stagedId));
        final Exam created = transaction().execute(status -> {
            Exam saved = examService.create(command, MEDIC);
            assertTrue(sent.isEmpty());
            return saved;
        });

        assertEquals(1, sent.size());
        final File attachment = sent.get(0);
        assertEquals(created.getOrderFolderId(), attachment.getFolderId());
        assertEquals("order.pdf", attachment.getFilename());
        assertArrayEquals(bytes, attachment.getFile());
    }

    @Test
    public void createRejectsAppointmentOwnedByAnotherMedicBeforeWritingAnything() {
        final Set<UUID> folders = givenExamFolders();
        final Map<UUID, Exam> exams = givenExamStore();
        final UUID appointmentId = UUID.randomUUID();
        final Appointment appointment = appointment(UUID.randomUUID(), PATIENT_ID);
        when(medicDao.findById(MEDIC_ID)).thenReturn(Optional.of(new Medic(MEDIC_ID)));
        when(appointmentService.findById(appointmentId)).thenReturn(Optional.of(appointment));
        final CreateExamCommand command = new CreateExamCommand(
                PATIENT_ID, MEDIC_ID, appointmentId, "Blood analysis", "LAB", Collections.emptyList());

        assertThrows(ForbiddenOperationException.class, () -> examService.create(command, MEDIC));

        assertTrue(exams.isEmpty());
        assertTrue(folders.isEmpty());
    }

    @Test
    public void createRejectsPatientThatDoesNotMatchAppointment() {
        final Set<UUID> folders = givenExamFolders();
        final Map<UUID, Exam> exams = givenExamStore();
        final UUID appointmentId = UUID.randomUUID();
        when(medicDao.findById(MEDIC_ID)).thenReturn(Optional.of(new Medic(MEDIC_ID)));
        when(appointmentService.findById(appointmentId)).thenReturn(Optional.of(appointment(MEDIC_ID, PATIENT_ID)));
        final CreateExamCommand command = new CreateExamCommand(
                UUID.randomUUID(), MEDIC_ID, appointmentId, "Blood analysis", "LAB", Collections.emptyList());

        assertThrows(ConflictException.class, () -> examService.create(command, MEDIC));
        assertTrue(exams.isEmpty());
        assertTrue(folders.isEmpty());
    }

    @Test
    public void patientResultUploadStoresAttachmentAndMakesItAvailableForReview() throws Exception {
        final UUID examId = UUID.randomUUID();
        final UUID resultFolderId = UUID.randomUUID();
        final UUID stagedFileId = UUID.randomUUID();
        final byte[] bytes = "%PDF-1.7".getBytes();
        final Exam existing = exam(examId, resultFolderId, ExamStatus.PENDING_PATIENT);
        final File staged = new File(stagedFileId, UUID.randomUUID(), "result.pdf", bytes, null, null);
        final Map<UUID, Exam> exams = givenExamStore(existing);
        final Map<UUID, File> staging = new HashMap<>(Map.of(stagedFileId, staged));
        when(fileService.findById(stagedFileId)).thenAnswer(invocation ->
                Optional.ofNullable(staging.get(invocation.getArgument(0))));
        when(fileService.create(eq(resultFolderId), anyList())).thenAnswer(invocation -> {
            List<File> files = invocation.getArgument(1);
            List<File> stored = files.stream().map(file -> new File(UUID.randomUUID(), resultFolderId,
                    file.getFilename(), file.getFile(), null, null)).toList();
            existing.setResultFiles(stored);
            return stored;
        });
        lenient().doAnswer(invocation -> {
            List<UUID> ids = invocation.getArgument(0);
            ids.forEach(staging::remove);
            return null;
        }).when(fileService).discardStagedFiles(anyList());

        Exam result = examService.update(new UpdateExamCommand(examId, null, List.of(stagedFileId), null),
                PATIENT, revision -> true);

        assertEquals(examId, result.getId());
        Exam stored = exams.get(examId);
        assertEquals(ExamStatus.PENDING_DOCTOR, stored.getStatus());
        assertEquals(ExamStatus.PENDING_DOCTOR, result.getStatus());
        assertEquals(1, stored.getResultFiles().size());
        File attachment = stored.getResultFiles().get(0);
        assertEquals(attachment.getId(), result.getResultFiles().get(0).getId());
        assertEquals("result.pdf", attachment.getFilename());
        assertEquals(resultFolderId, attachment.getFolderId());
        assertArrayEquals(bytes, attachment.getFile());
        assertTrue(staging.isEmpty());
        assertNotNull(ExamServiceImpl.class
                .getMethod("update", UpdateExamCommand.class, AuthenticatedActor.class, java.util.function.Predicate.class)
                .getAnnotation(Transactional.class));
    }

    @Test
    public void patientCannotReplaceResultsAfterTransitionToDoctor() {
        final UUID examId = UUID.randomUUID();
        final Exam existing = exam(examId, UUID.randomUUID(), ExamStatus.PENDING_DOCTOR);
        final Map<UUID, Exam> exams = givenExamStore(existing);
        File attachment = new File(UUID.randomUUID(), existing.getResultFolderId(), "result.pdf",
                "%PDF-1.7".getBytes(), null, null);
        existing.setResultFiles(List.of(attachment));
        lenient().doAnswer(invocation -> {
            UUID id = invocation.getArgument(0);
            existing.setResultFiles(existing.getResultFiles().stream()
                    .filter(file -> !file.getId().equals(id)).toList());
            return null;
        }).when(fileService).delete(any(UUID.class));

        assertThrows(ConflictException.class,
                () -> examService.update(new UpdateExamCommand(examId, null, List.of(), null), PATIENT, revision -> true));
        assertEquals(List.of(attachment), exams.get(examId).getResultFiles());
        assertEquals(ExamStatus.PENDING_DOCTOR, exams.get(examId).getStatus());
    }

    @Test
    public void medicCommentCompletesExamAndReturnsUpdatedAggregate() {
        final UUID examId = UUID.randomUUID();
        final UUID resultFolderId = UUID.randomUUID();
        final Exam existing = exam(examId, resultFolderId, ExamStatus.PENDING_DOCTOR);
        final Map<UUID, Exam> exams = givenExamStore(existing);
        when(fileDao.existsAnyInFolder(resultFolderId)).thenReturn(true);

        final Exam result = examService.update(
                new UpdateExamCommand(examId, ExamStatus.COMPLETED, null, " Everything is normal "), MEDIC, revision -> true);

        assertEquals(examId, result.getId());
        assertEquals(ExamStatus.COMPLETED, result.getStatus());
        assertEquals("Everything is normal", result.getResultResponse());
        assertEquals(ExamStatus.COMPLETED, exams.get(examId).getStatus());
        assertEquals("Everything is normal", exams.get(examId).getResultResponse());
    }

    @Test
    public void medicCannotRequestStatusInconsistentWithComment() {
        final UUID examId = UUID.randomUUID();
        final UUID resultFolderId = UUID.randomUUID();
        final Exam existing = exam(examId, resultFolderId, ExamStatus.PENDING_DOCTOR);
        final Map<UUID, Exam> exams = givenExamStore(existing);
        when(fileDao.existsAnyInFolder(resultFolderId)).thenReturn(true);

        assertThrows(ConflictException.class, () -> examService.update(
                new UpdateExamCommand(examId, ExamStatus.PENDING_DOCTOR, null, "Normal results"), MEDIC, revision -> true));
        assertEquals(ExamStatus.PENDING_DOCTOR, exams.get(examId).getStatus());
        assertNull(exams.get(examId).getResultResponse());
    }

    private TransactionTemplate transaction() {
        return new TransactionTemplate(new AbstractPlatformTransactionManager() {
            @Override protected Object doGetTransaction() { return new Object(); }
            @Override protected void doBegin(Object transaction, TransactionDefinition definition) { }
            @Override protected void doCommit(DefaultTransactionStatus status) { }
            @Override protected void doRollback(DefaultTransactionStatus status) { }
        });
    }

    private Set<UUID> givenExamFolders() {
        Set<UUID> folders = new HashSet<>();
        lenient().when(fileService.createFolder()).thenAnswer(invocation -> {
            UUID id = UUID.randomUUID();
            folders.add(id);
            return id;
        });
        return folders;
    }

    private Map<UUID, Exam> givenExamStore(Exam... initial) {
        Map<UUID, Exam> exams = new HashMap<>();
        for (Exam exam : initial) {
            exams.put(exam.getId(), exam);
        }
        lenient().when(examDao.findById(any(UUID.class))).thenAnswer(invocation ->
                Optional.ofNullable(exams.get(invocation.getArgument(0))));
        lenient().when(examDao.findByIdForUpdate(any(UUID.class))).thenAnswer(invocation ->
                Optional.ofNullable(exams.get(invocation.getArgument(0))));
        lenient().when(examDao.create(any(UUID.class), any(UUID.class), nullable(UUID.class), anyString(), anyString(),
                        any(UUID.class), any(UUID.class))).thenAnswer(invocation -> {
            UUID patientId = invocation.getArgument(0);
            UUID medicId = invocation.getArgument(1);
            UUID appointmentId = invocation.getArgument(2);
            Exam saved = new Exam();
            saved.setId(UUID.randomUUID());
            saved.setPatient(new Patient(patientId));
            saved.setMedic(new Medic(medicId));
            if (appointmentId != null) {
                Appointment linked = appointment(medicId, patientId);
                linked.setId(appointmentId);
                saved.setAppointment(linked);
            }
            saved.setDescription(invocation.getArgument(3));
            saved.setType(invocation.getArgument(4));
            saved.setOrderFolderId(invocation.getArgument(5));
            saved.setResultFolderId(invocation.getArgument(6));
            saved.setStatus(ExamStatus.PENDING_PATIENT);
            exams.put(saved.getId(), saved);
            return saved;
        });
        lenient().when(examDao.update(any(UUID.class), anyString(), anyString(), nullable(String.class)))
                .thenAnswer(invocation -> {
                    Exam saved = exams.get(invocation.getArgument(0));
                    saved.setDescription(invocation.getArgument(1));
                    saved.setType(invocation.getArgument(2));
                    saved.setResultResponse(invocation.getArgument(3));
                    return saved;
                });
        lenient().doAnswer(invocation -> {
            exams.get(invocation.getArgument(0)).setStatus(invocation.getArgument(1));
            return null;
        }).when(examDao).updateStatus(any(UUID.class), any(ExamStatus.class));
        return exams;
    }

    private Appointment appointment(final UUID medicId, final UUID patientId) {
        final Appointment appointment = new Appointment();
        appointment.setMedic(new Medic(medicId));
        appointment.setPatient(new Patient(patientId));
        return appointment;
    }

    private Exam exam(final UUID examId, final UUID resultFolderId, final ExamStatus status) {
        final Exam exam = new Exam();
        exam.setId(examId);
        exam.setMedic(new Medic(MEDIC_ID));
        exam.setPatient(new Patient(PATIENT_ID));
        exam.setDescription("Blood analysis");
        exam.setType("LAB");
        exam.setResultFolderId(resultFolderId);
        exam.setResultFiles(Collections.emptyList());
        exam.setStatus(status);
        return exam;
    }
}
