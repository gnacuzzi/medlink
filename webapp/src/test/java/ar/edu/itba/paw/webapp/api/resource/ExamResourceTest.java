package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.CreateExamCommand;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.UpdateExamCommand;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.ExamStatus;
import ar.edu.itba.paw.webapp.api.dto.CreateExamDto;
import ar.edu.itba.paw.webapp.api.dto.UpdateExamDto;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;
import java.lang.reflect.Field;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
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
        when(uriInfo.getBaseUriBuilder()).thenReturn(UriBuilder.fromUri("http://localhost/api/"));
        lenient().when(uriInfo.getRequestUriBuilder()).thenAnswer(invocation ->
                UriBuilder.fromUri("http://localhost/api/exams"));
        authenticate(MEDIC_ID, "ROLE_MEDIC");
    }

    @After
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    public void createOnlyMapsHttpDtoAndDelegatesOneUseCase() {
        final UUID appointmentId = UUID.randomUUID();
        final UUID fileId = UUID.randomUUID();
        final CreateExamDto dto = new CreateExamDto();
        dto.setAppointmentId(appointmentId.toString());
        dto.setMedicId(MEDIC_ID.toString());
        dto.setDescription("Blood analysis");
        dto.setType("LAB");
        dto.setOrderFileIds(List.of(fileId.toString()));
        final Exam created = exam(UUID.randomUUID());
        when(examService.create(any(CreateExamCommand.class), any(AuthenticatedActor.class))).thenReturn(created);

        final Response response = resource.createExam(dto);

        assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());
        final ArgumentCaptor<CreateExamCommand> command = ArgumentCaptor.forClass(CreateExamCommand.class);
        final ArgumentCaptor<AuthenticatedActor> actor = ArgumentCaptor.forClass(AuthenticatedActor.class);
        verify(examService).create(command.capture(), actor.capture());
        assertEquals(appointmentId, command.getValue().getAppointmentId());
        assertEquals(List.of(fileId), command.getValue().getOrderFileIds());
        assertEquals(MEDIC_ID, actor.getValue().getRoleId());
        assertEquals(AuthenticatedActor.Role.MEDIC, actor.getValue().getRole());
    }

    @Test
    public void updateOnlyMapsHttpDtoAndDelegatesOneUseCase() {
        authenticate(PATIENT_ID, "ROLE_PATIENT");
        final UUID examId = UUID.randomUUID();
        final UUID fileId = UUID.randomUUID();
        final UpdateExamDto dto = new UpdateExamDto();
        dto.setResultFileIds(List.of(fileId.toString()));
        when(examService.update(any(UpdateExamCommand.class), any(AuthenticatedActor.class)))
                .thenReturn(exam(examId));

        final Response response = resource.updateExam(examId.toString(), dto);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        final ArgumentCaptor<UpdateExamCommand> command = ArgumentCaptor.forClass(UpdateExamCommand.class);
        final ArgumentCaptor<AuthenticatedActor> actor = ArgumentCaptor.forClass(AuthenticatedActor.class);
        verify(examService).update(command.capture(), actor.capture());
        assertEquals(examId, command.getValue().getExamId());
        assertEquals(List.of(fileId), command.getValue().getResultFileIds());
        assertEquals(AuthenticatedActor.Role.PATIENT, actor.getValue().getRole());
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
