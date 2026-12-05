package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.CreateExamCommand;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.UpdateExamCommand;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.ExamStatus;
import ar.edu.itba.paw.webapp.api.dto.CreateExamDto;
import ar.edu.itba.paw.webapp.api.dto.UpdateExamDto;
import ar.edu.itba.paw.model.exceptions.FieldValidationException;
import ar.edu.itba.paw.webapp.api.provider.ApiThrowableMapper;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.List;
import java.util.UUID;

import static ar.edu.itba.paw.webapp.api.resource.ResourceResponses.actorIs;
import static ar.edu.itba.paw.webapp.api.resource.ResourceResponses.json;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class ExamResourceTest {

    private static final UUID MEDIC_ID = UUID.randomUUID();
    private static final UUID PATIENT_ID = UUID.randomUUID();

    @Mock private ExamService examService;
    @Mock private UriInfo uriInfo;
    private ExamResource resource;

    @Before
    public void setUp() throws Exception {
        resource = new ExamResource(examService);
        final Field uriInfoField = ExamResource.class.getDeclaredField("uriInfo");
        uriInfoField.setAccessible(true);
        uriInfoField.set(resource, uriInfo);
        when(uriInfo.getBaseUriBuilder()).thenAnswer(invocation -> UriBuilder.fromUri("http://localhost/api/"));
        lenient().when(uriInfo.getRequestUriBuilder()).thenAnswer(invocation ->
                UriBuilder.fromUri("http://localhost/api/exams"));
        authenticate(MEDIC_ID, "ROLE_MEDIC");
    }

    @After
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    public void createReturnsLocationAndExamForMappedRequest() {
        final UUID appointmentId = UUID.randomUUID();
        final UUID fileId = UUID.randomUUID();
        final CreateExamDto dto = new CreateExamDto();
        dto.setAppointmentId(appointmentId.toString());
        dto.setMedicId(MEDIC_ID.toString());
        dto.setDescription("Blood analysis");
        dto.setType("LAB");
        dto.setOrderFileIds(List.of(fileId.toString()));
        final Exam created = exam(UUID.randomUUID());
        created.setDescription("Blood analysis");
        created.setType("LAB");
        when(examService.create(argThat((CreateExamCommand command) -> command != null
                        && appointmentId.equals(command.getAppointmentId()) && MEDIC_ID.equals(command.getMedicId())
                        && "Blood analysis".equals(command.getDescription()) && "LAB".equals(command.getType())
                        && List.of(fileId).equals(command.getOrderFileIds())),
                actorIs(MEDIC_ID, AuthenticatedActor.Role.MEDIC))).thenReturn(created);

        final Response response = resource.createExam(dto);

        assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());
        assertEquals("http://localhost/api/exams/" + created.getId(), response.getLocation().toString());
        final String body = json(response.getEntity());
        assertTrue(body.contains("\"description\":\"Blood analysis\""));
        assertTrue(body.contains("\"type\":\"LAB\""));
    }

    @Test
    public void updateReturnsExamAwaitingReviewAfterResultUpload() {
        authenticate(PATIENT_ID, "ROLE_PATIENT");
        final UUID examId = UUID.randomUUID();
        final UUID fileId = UUID.randomUUID();
        final UpdateExamDto dto = new UpdateExamDto();
        dto.setResultFileIds(List.of(fileId.toString()));
        final Exam updated = exam(examId);
        updated.setStatus(ExamStatus.PENDING_DOCTOR);
        when(examService.update(argThat((UpdateExamCommand command) -> command != null
                        && examId.equals(command.getExamId()) && List.of(fileId).equals(command.getResultFileIds())),
                actorIs(PATIENT_ID, AuthenticatedActor.Role.PATIENT), org.mockito.ArgumentMatchers.any())).thenReturn(updated);

        final Response response = resource.updateExam(examId.toString(), dto, "\"old\"");

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        final String body = json(response.getEntity());
        assertTrue(body.contains("\"id\":\"" + examId + "\""));
        assertTrue(body.contains("\"status\":\"PENDING_DOCTOR\""));
    }

    @Test
    public void createReportsLegacyStorageLimitOnDescription() {
        final CreateExamDto dto = new CreateExamDto();
        dto.setAppointmentId(UUID.randomUUID().toString());
        dto.setType("LAB");
        dto.setDescription("x".repeat(256));
        when(examService.create(any(CreateExamCommand.class), any(AuthenticatedActor.class)))
                .thenThrow(new FieldValidationException("The text exceeds the 255-character storage limit.",
                        Map.of("description", "examTextExceedsStorageLimit"), null));

        final FieldValidationException exception = assertThrows(FieldValidationException.class, () -> resource.createExam(dto));
        final Response response = new ApiThrowableMapper().toResponse(exception);

        assertEquals(422, response.getStatus());
        assertEquals("examTextExceedsStorageLimit", exception.getFieldErrors().get("description"));
    }

    @Test
    public void updateReportsLegacyStorageLimitOnObservation() {
        final UpdateExamDto dto = new UpdateExamDto();
        dto.setResultComment("x".repeat(256));
        when(examService.update(any(UpdateExamCommand.class), any(AuthenticatedActor.class), any()))
                .thenThrow(new FieldValidationException("The text exceeds the 255-character storage limit.",
                        Map.of("resultComment", "examTextExceedsStorageLimit"), null));

        final FieldValidationException exception = assertThrows(FieldValidationException.class,
                () -> resource.updateExam(UUID.randomUUID().toString(), dto, "\"old\""));
        final Response response = new ApiThrowableMapper().toResponse(exception);

        assertEquals(422, response.getStatus());
        assertEquals("examTextExceedsStorageLimit", exception.getFieldErrors().get("resultComment"));
    }

    private void authenticate(final UUID roleId, final String authority) {
        final PawUserDetails principal = new PawUserDetails(
                roleId, "actor@example.com", "", List.of(new SimpleGrantedAuthority(authority)));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    private Exam exam(final UUID id) {
        final Exam exam = new Exam();
        exam.setId(id);
        exam.setStatus(ExamStatus.PENDING_PATIENT);
        return exam;
    }
}
