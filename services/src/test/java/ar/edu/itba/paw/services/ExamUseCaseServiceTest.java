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
import ar.edu.itba.paw.model.exceptions.ConflictException;
import ar.edu.itba.paw.model.exceptions.ForbiddenOperationException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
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
    public void createUsesAuthenticatedMedicAndReturnsCreatedAggregate() throws Exception {
        final UUID orderFolderId = UUID.randomUUID();
        final UUID resultFolderId = UUID.randomUUID();
        final Patient patient = new Patient(PATIENT_ID);
        final Medic medic = new Medic(MEDIC_ID);
        final Exam created = exam(UUID.randomUUID(), resultFolderId, ExamStatus.PENDING_PATIENT);
        created.setOrderFolderId(orderFolderId);
        when(medicDao.findById(MEDIC_ID)).thenReturn(Optional.of(medic));
        when(patientDao.findById(PATIENT_ID)).thenReturn(Optional.of(patient));
        when(fileService.createFolder()).thenReturn(orderFolderId, resultFolderId);
        when(examDao.create(PATIENT_ID, MEDIC_ID, null, "Blood analysis", "LAB",
                orderFolderId, resultFolderId)).thenReturn(created);
        when(examDao.findById(created.getId())).thenReturn(Optional.of(created));
        final CreateExamCommand command = new CreateExamCommand(
                PATIENT_ID, null, null, " Blood analysis ", " LAB ", Collections.emptyList());

        final Exam result = examService.create(command, MEDIC);

        assertSame(created, result);
        verify(examDao).create(PATIENT_ID, MEDIC_ID, null, "Blood analysis", "LAB",
                orderFolderId, resultFolderId);
        assertNotNull(ExamServiceImpl.class
                .getMethod("create", CreateExamCommand.class, AuthenticatedActor.class)
                .getAnnotation(Transactional.class));
    }

    @Test
    public void createRejectsAppointmentOwnedByAnotherMedicBeforeWritingAnything() {
        final UUID appointmentId = UUID.randomUUID();
        final Appointment appointment = appointment(UUID.randomUUID(), PATIENT_ID);
        when(medicDao.findById(MEDIC_ID)).thenReturn(Optional.of(new Medic(MEDIC_ID)));
        when(appointmentService.findById(appointmentId)).thenReturn(Optional.of(appointment));
        final CreateExamCommand command = new CreateExamCommand(
                PATIENT_ID, MEDIC_ID, appointmentId, "Blood analysis", "LAB", Collections.emptyList());

        assertThrows(ForbiddenOperationException.class, () -> examService.create(command, MEDIC));

        verify(examDao, never()).create(any(), any(), any(), anyString(), anyString(), any(), any());
        verify(fileService, never()).createFolder();
    }

    @Test
    public void createRejectsPatientThatDoesNotMatchAppointment() {
        final UUID appointmentId = UUID.randomUUID();
        when(medicDao.findById(MEDIC_ID)).thenReturn(Optional.of(new Medic(MEDIC_ID)));
        when(appointmentService.findById(appointmentId)).thenReturn(Optional.of(appointment(MEDIC_ID, PATIENT_ID)));
        final CreateExamCommand command = new CreateExamCommand(
                UUID.randomUUID(), MEDIC_ID, appointmentId, "Blood analysis", "LAB", Collections.emptyList());

        assertThrows(ConflictException.class, () -> examService.create(command, MEDIC));
        verify(fileService, never()).createFolder();
    }

    @Test
    public void patientResultUploadIsOneTransactionalUseCase() throws Exception {
        final UUID examId = UUID.randomUUID();
        final UUID resultFolderId = UUID.randomUUID();
        final UUID stagedFileId = UUID.randomUUID();
        final byte[] bytes = "%PDF-1.7".getBytes();
        final Exam existing = exam(examId, resultFolderId, ExamStatus.PENDING_PATIENT);
        final File staged = new File(stagedFileId, UUID.randomUUID(), "result.pdf", bytes, null, null);
        when(examDao.findById(examId)).thenReturn(Optional.of(existing));
        when(fileService.findById(stagedFileId)).thenReturn(Optional.of(staged));
        when(fileService.create(eq(resultFolderId), anyList())).thenReturn(Collections.emptyList());

        examService.update(new UpdateExamCommand(examId, null, List.of(stagedFileId), null), PATIENT);

        final ArgumentCaptor<List<File>> files = ArgumentCaptor.forClass(List.class);
        verify(fileService).create(eq(resultFolderId), files.capture());
        assertEquals("result.pdf", files.getValue().get(0).getFilename());
        verify(fileService).discardStagedFiles(List.of(stagedFileId));
        verify(examDao).updateStatus(examId, ExamStatus.PENDING_DOCTOR);
        assertNotNull(ExamServiceImpl.class
                .getMethod("update", UpdateExamCommand.class, AuthenticatedActor.class)
                .getAnnotation(Transactional.class));
    }

    @Test
    public void patientCannotReplaceResultsAfterTransitionToDoctor() {
        final UUID examId = UUID.randomUUID();
        final Exam existing = exam(examId, UUID.randomUUID(), ExamStatus.PENDING_DOCTOR);
        when(examDao.findById(examId)).thenReturn(Optional.of(existing));

        assertThrows(ConflictException.class,
                () -> examService.update(new UpdateExamCommand(examId, null, List.of(), null), PATIENT));
        verify(fileService, never()).delete(any());
    }

    @Test
    public void medicCommentCompletesExamAndReturnsUpdatedAggregate() {
        final UUID examId = UUID.randomUUID();
        final UUID resultFolderId = UUID.randomUUID();
        final Exam existing = exam(examId, resultFolderId, ExamStatus.PENDING_DOCTOR);
        final Exam updated = exam(examId, resultFolderId, ExamStatus.COMPLETED);
        updated.setResultResponse("Everything is normal");
        when(examDao.findById(examId)).thenReturn(Optional.of(existing), Optional.of(updated), Optional.of(updated));
        when(fileDao.existsAnyInFolder(resultFolderId)).thenReturn(true);
        when(examDao.update(examId, existing.getDescription(), existing.getType(), "Everything is normal"))
                .thenReturn(updated);

        final Exam result = examService.update(
                new UpdateExamCommand(examId, ExamStatus.COMPLETED, null, " Everything is normal "), MEDIC);

        assertSame(updated, result);
        verify(examDao).updateStatus(examId, ExamStatus.COMPLETED);
    }

    @Test
    public void medicCannotRequestStatusInconsistentWithComment() {
        final UUID examId = UUID.randomUUID();
        final UUID resultFolderId = UUID.randomUUID();
        final Exam existing = exam(examId, resultFolderId, ExamStatus.PENDING_DOCTOR);
        when(examDao.findById(examId)).thenReturn(Optional.of(existing));
        when(fileDao.existsAnyInFolder(resultFolderId)).thenReturn(true);

        assertThrows(ConflictException.class, () -> examService.update(
                new UpdateExamCommand(examId, ExamStatus.PENDING_DOCTOR, null, "Normal results"), MEDIC));
        verify(examDao, never()).updateStatus(any(), any());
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
