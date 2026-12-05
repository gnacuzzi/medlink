package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.exceptions.ConflictException;
import ar.edu.itba.paw.model.exceptions.FieldValidationException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceException;
import java.sql.SQLException;
import java.util.Map;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ClinicalWriteErrorsTest {

    @Mock private EntityManager em;
    @InjectMocks private AppointmentJpaDao appointments;
    @InjectMocks private ExamJpaDao exams;

    @Test
    public void translatesForeignKeyFailureDuringAppointmentDeletion() {
        UUID appointmentId = UUID.randomUUID();
        when(em.find(Appointment.class, appointmentId)).thenReturn(new Appointment());
        doThrow(sqlFailure("23503")).when(em).flush();

        ConflictException error = assertThrows(ConflictException.class, () -> appointments.delete(appointmentId));

        assertEquals(Map.of("form", "appointmentHasLinkedRecords"), error.getFieldErrors());
    }

    @Test
    public void translatesDescriptionTruncationDuringExamCreation() {
        doThrow(sqlFailure("22001")).when(em).flush();

        FieldValidationException error = assertThrows(FieldValidationException.class,
                () -> exams.create(UUID.randomUUID(), UUID.randomUUID(), null, "x".repeat(256),
                        "LAB", UUID.randomUUID(), UUID.randomUUID()));

        assertEquals(Map.of("description", "examTextExceedsStorageLimit"), error.getFieldErrors());
    }

    @Test
    public void translatesObservationTruncationDuringExamUpdate() {
        Exam exam = new Exam();
        exam.setResultResponse("ñ".repeat(256));
        doThrow(sqlFailure("22001")).when(em).flush();

        FieldValidationException error = assertThrows(FieldValidationException.class, () -> exams.refreshAfterUpdate(exam));

        assertEquals(Map.of("resultComment", "examTextExceedsStorageLimit"), error.getFieldErrors());
    }

    @Test
    public void preservesUnrelatedFailuresDuringExamUpdate() {
        Exam exam = new Exam();
        exam.setResultResponse("x".repeat(256));
        PersistenceException failure = sqlFailure("23502");
        doThrow(failure).when(em).flush();

        assertSame(failure, assertThrows(PersistenceException.class, () -> exams.refreshAfterUpdate(exam)));
    }

    private PersistenceException sqlFailure(final String state) {
        return new PersistenceException(new SQLException("Write failed", state));
    }
}
