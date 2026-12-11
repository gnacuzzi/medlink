package ar.edu.itba.paw.webapp.config;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.PrescriptionService;
import ar.edu.itba.paw.interfaces.RequestPrescriptionService;
import ar.edu.itba.paw.interfaces.ScheduleService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.webapp.api.provider.ApiProblemResponses;
import ar.edu.itba.paw.webapp.auth.ApiTokenService;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class WebAuthConfigTest {

    private static final UUID FILE_ID = UUID.fromString("30000000-0000-0000-0000-000000000001");
    private static final UUID SCHEDULE_ID = UUID.fromString("40000000-0000-0000-0000-000000000001");

    private AnnotationConfigApplicationContext context;
    private ApiTokenService tokenService;
    private FileService fileService;
    private Filter securityFilter;

    @Before
    public void setUp() {
        context = new AnnotationConfigApplicationContext();
        context.register(TestDependencies.class, WebAuthConfig.class);
        context.refresh();
        tokenService = context.getBean(ApiTokenService.class);
        fileService = context.getBean(FileService.class);
        securityFilter = context.getBean("springSecurityFilterChain", Filter.class);
    }

    @After
    public void tearDown() {
        context.close();
    }

    @Test
    public void missingAuthenticationReturns401ProblemAndBearerChallenge() throws Exception {
        final MockHttpServletResponse response = perform(HttpMethod.GET, "/api/exams", null, endpoint());

        assertEquals(401, response.getStatus());
        assertEquals("Bearer", response.getHeader("WWW-Authenticate"));
        assertTrue(response.getContentType().startsWith(ApiProblemResponses.PROBLEM_JSON));
        assertTrue(response.getContentAsString().contains("\"status\":401"));
    }

    @Test
    public void authenticatedWrongRoleReturns403WithoutBearerChallenge() throws Exception {
        when(tokenService.parseAccessToken("admin-token")).thenReturn(authentication("ROLE_ADMIN"));

        final MockHttpServletResponse response = perform(
                HttpMethod.POST, "/api/files", "admin-token", endpoint());

        assertEquals(403, response.getStatus());
        assertFalse(response.containsHeader("WWW-Authenticate"));
        assertTrue(response.getContentAsString().contains("\"status\":403"));
    }

    @Test
    public void patientCanReachFileCreationEndpoint() throws Exception {
        when(tokenService.parseAccessToken("patient-token")).thenReturn(authentication("ROLE_PATIENT"));
        final MockHttpServletResponse response = perform(
                HttpMethod.POST, "/api/files", "patient-token", endpoint());

        assertEquals(204, response.getStatus());
        assertEquals("reached", response.getHeader("X-Test-Endpoint"));
    }

    @Test
    public void patientCannotDeleteScheduleIntervals() throws Exception {
        when(tokenService.parseAccessToken("patient-token")).thenReturn(authentication("ROLE_PATIENT"));
        final MockHttpServletResponse response = perform(
                HttpMethod.DELETE, "/api/schedules/" + SCHEDULE_ID, "patient-token", endpoint());

        assertEquals(403, response.getStatus());
        assertFalse(response.containsHeader("X-Test-Endpoint"));
    }

    @Test
    public void medicCanReachScheduleIntervalDeletion() throws Exception {
        when(tokenService.parseAccessToken("medic-token")).thenReturn(authentication("ROLE_MEDIC"));
        final MockHttpServletResponse response = perform(HttpMethod.DELETE, "/api/schedules/" + SCHEDULE_ID, "medic-token", endpoint());

        assertEquals(204, response.getStatus());
        assertEquals("reached", response.getHeader("X-Test-Endpoint"));
    }

    @Test
    public void anonymousUserCanReachTokenIssuance() throws Exception {
        final MockHttpServletResponse response = perform(HttpMethod.POST, "/api/tokens", null, endpoint());

        assertEquals(204, response.getStatus());
        assertEquals("reached", response.getHeader("X-Test-Endpoint"));
    }

    @Test
    public void anonymousUserCanReachPasswordResetEndpoint() throws Exception {
        final MockHttpServletResponse response = perform(HttpMethod.PATCH, "/api/users", null, endpoint());

        assertEquals(204, response.getStatus());
        assertEquals("reached", response.getHeader("X-Test-Endpoint"));
    }

    @Test
    public void patientCannotDownloadAFileRejectedByOwnershipCheck() throws Exception {
        when(tokenService.parseAccessToken("patient-token")).thenReturn(authentication("ROLE_PATIENT"));
        when(fileService.canAccess(eq(FILE_ID), any())).thenReturn(false);
        final MockHttpServletResponse response = perform(
                HttpMethod.GET, "/api/files/" + FILE_ID + "/content", "patient-token", endpoint());

        assertEquals(403, response.getStatus());
        assertFalse(response.containsHeader("X-Test-Endpoint"));
        when(fileService.canAccess(eq(FILE_ID), any())).thenReturn(true);
        final MockHttpServletResponse allowed = perform(
                HttpMethod.GET, "/api/files/" + FILE_ID + "/content", "patient-token", endpoint());

        assertEquals(204, allowed.getStatus());
        assertEquals("reached", allowed.getHeader("X-Test-Endpoint"));
    }

    private FilterChain endpoint() {
        return (request, response) -> {
            HttpServletResponse http = (HttpServletResponse) response;
            http.setStatus(204);
            http.setHeader("X-Test-Endpoint", "reached");
        };
    }

    private MockHttpServletResponse perform(final HttpMethod method,
                                            final String path,
                                            final String token,
                                            final FilterChain downstream) throws Exception {
        final MockHttpServletRequest request = new MockHttpServletRequest(method.name(), path);
        request.setRequestURI(path);
        request.setServletPath(path);
        if (token != null) {
            request.addHeader("Authorization", "Bearer " + token);
        }
        final MockHttpServletResponse response = new MockHttpServletResponse();
        securityFilter.doFilter(request, response, downstream);
        return response;
    }

    private Authentication authentication(final String role) {
        final PawUserDetails principal = new PawUserDetails(
                UUID.fromString("10000000-0000-0000-0000-000000000001"),
                "actor@example.com",
                "",
                List.of(new SimpleGrantedAuthority(role))
        );
        return new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
    }

    @Configuration
    static class TestDependencies {

        @Bean @Primary
        ApiTokenService apiTokenService() { return mock(ApiTokenService.class); }

        @Bean UserService userService() { return mock(UserService.class); }
        @Bean ExamService examService() { return mock(ExamService.class); }
        @Bean AppointmentService appointmentService() { return mock(AppointmentService.class); }
        @Bean PatientService patientService() { return mock(PatientService.class); }
        @Bean MedicService medicService() { return mock(MedicService.class); }
        @Bean PrescriptionService prescriptionService() { return mock(PrescriptionService.class); }
        @Bean RequestPrescriptionService requestPrescriptionService() { return mock(RequestPrescriptionService.class); }
        @Bean ScheduleService scheduleService() { return mock(ScheduleService.class); }
        @Bean FileService fileService() { return mock(FileService.class); }
    }
}
