package ar.edu.itba.paw.webapp.api;

import ar.edu.itba.paw.interfaces.AuthenticationService;
import ar.edu.itba.paw.interfaces.AuthenticationTokens;
import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PasswordResetService;
import ar.edu.itba.paw.model.exceptions.StaleResourceException;
import ar.edu.itba.paw.webapp.api.dto.ApiErrorDto;
import ar.edu.itba.paw.webapp.api.dto.ApiDescriptorDto;
import ar.edu.itba.paw.webapp.api.provider.ApiProblemResponseFilter;
import ar.edu.itba.paw.webapp.api.provider.ApiProblemResponses;
import ar.edu.itba.paw.webapp.api.provider.ApiThrowableMapper;
import ar.edu.itba.paw.webapp.api.resource.ApiRootResource;
import ar.edu.itba.paw.webapp.api.resource.AuthApiResource;
import ar.edu.itba.paw.webapp.api.resource.MedicResource;
import ar.edu.itba.paw.webapp.api.resource.PasswordResetResource;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.glassfish.jersey.internal.MapPropertiesDelegate;
import org.glassfish.jersey.server.ApplicationHandler;
import org.glassfish.jersey.server.ContainerRequest;
import org.glassfish.jersey.server.ContainerResponse;
import org.glassfish.jersey.server.ResourceConfig;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Contract tests that cross Jersey routing and content negotiation. */
public class ApiEndpointContractTest {

    private static final URI BASE_URI = URI.create("http://localhost/api/");
    private static final UUID MEDIC_ID = UUID.fromString("2c71bb6e-e700-4d51-8c5d-66641341744c");

    private ApplicationHandler application;
    private MedicService medicService;

    @Before
    public void setUp() {
        medicService = mock(MedicService.class);
        final AuthenticationService authenticationService = mock(AuthenticationService.class);
        final PasswordResetService passwordResetService = mock(PasswordResetService.class);
        when(passwordResetService.confirmReset("opaque-token", "new-password"))
                .thenReturn("patient@example.com");
        when(authenticationService.authenticate("patient@example.com", "new-password"))
                .thenReturn(new AuthenticationTokens("access", "refresh", "Bearer", 900));
        when(authenticationService.refresh("old-refresh"))
                .thenReturn(new AuthenticationTokens("new-access", "new-refresh", "Bearer", 900));
        final ResourceConfig config = new ResourceConfig()
                .register(ApiRootResource.class)
                .register(new AuthApiResource(authenticationService))
                .register(new PasswordResetResource(passwordResetService, authenticationService))
                .register(new MedicResource(medicService, mock(AppointmentService.class)))
                .register(ApiThrowableMapper.class)
                .register(ApiProblemResponseFilter.class);
        application = new ApplicationHandler(config);
    }

    @After
    public void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    public void patchWithoutIfMatchReturnsProblem428() throws Exception {
        authenticateMedic();

        assertProblem(patchMedic(null), 428);
    }

    @Test
    public void patchWithAnObsoleteIfMatchReturnsProblem412() throws Exception {
        authenticateMedic();
        when(medicService.update(any(), any(), any())).thenAnswer(invocation -> {
            final Predicate<LocalDateTime> matches = invocation.getArgument(2);
            if (!matches.test(LocalDateTime.of(2026, 11, 25, 10, 0))) {
                throw new StaleResourceException();
            }
            throw new AssertionError("An obsolete ETag was accepted");
        });

        assertProblem(patchMedic("\"old-tag\""), 412);
    }

    private void authenticateMedic() {
        final PawUserDetails principal = new PawUserDetails(MEDIC_ID, "medic@example.com", "",
                List.of(new SimpleGrantedAuthority("ROLE_MEDIC")));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    private ContainerResponse patchMedic(final String ifMatch) throws Exception {
        final ContainerRequest request = new ContainerRequest(BASE_URI, BASE_URI.resolve("medics/" + MEDIC_ID),
                "PATCH", null, new MapPropertiesDelegate());
        request.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON);
        if (ifMatch != null) {
            request.header("If-Match", ifMatch);
        }
        request.setEntityStream(new ByteArrayInputStream("{\"specialty\":\"Cardiología\"}"
                .getBytes(StandardCharsets.UTF_8)));
        return application.apply(request).get(5, TimeUnit.SECONDS);
    }

    @Test
    public void rootNegotiatesTheVersionedVendorRepresentation() throws Exception {
        final ContainerResponse response = request("", "GET", VndMediaType.API_V1, null, null);

        assertEquals(200, response.getStatus());
        assertEquals(VndMediaType.API_V1, response.getMediaType().toString());
        assertTrue(response.getEntity() instanceof ApiDescriptorDto);
    }

    @Test
    public void unsupportedAcceptReturnsAProblem406() throws Exception {
        assertProblem(request("", "GET", MediaType.APPLICATION_XML, null, null), 406);
    }

    @Test
    public void unsupportedRequestMediaTypeReturnsAProblem415() throws Exception {
        assertProblem(request("tokens", "POST", MediaType.APPLICATION_JSON,
                MediaType.TEXT_PLAIN, "{}"), 415);
    }

    @Test
    public void tokenCollectionRoutesBasicLoginWithoutARequestBody() throws Exception {
        final String basic = java.util.Base64.getEncoder().encodeToString(
                "patient@example.com:new-password".getBytes(StandardCharsets.UTF_8));
        final ContainerRequest request = new ContainerRequest(BASE_URI, BASE_URI.resolve("tokens"),
                "POST", null, new MapPropertiesDelegate());
        request.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON);
        request.header(HttpHeaders.AUTHORIZATION, "Basic " + basic);

        final ContainerResponse response = application.apply(request).get(5, TimeUnit.SECONDS);

        assertEquals(200, response.getStatus());
        assertEquals("access", response.getHeaderString("X-Access-Token"));
        assertEquals("refresh", response.getHeaderString("X-Refresh-Token"));
        assertEquals("no-store", response.getHeaderString(HttpHeaders.CACHE_CONTROL));
    }

    @Test
    public void tokenCollectionRoutesRefreshByItsMediaType() throws Exception {
        final ContainerResponse response = request("tokens", "POST", MediaType.APPLICATION_JSON,
                VndMediaType.REFRESH_TOKEN_REQUEST_V1, "{\"refreshToken\":\"old-refresh\"}");

        assertEquals(200, response.getStatus());
        assertEquals("new-access", response.getHeaderString("X-Access-Token"));
        assertEquals("new-refresh", response.getHeaderString("X-Refresh-Token"));
        assertEquals("no-store", response.getHeaderString(HttpHeaders.CACHE_CONTROL));
    }

    @Test
    public void plainJsonWithRefreshTokenDoesNotSwitchTheLoginContract() throws Exception {
        final ContainerResponse response = request("tokens", "POST", MediaType.APPLICATION_JSON,
                MediaType.APPLICATION_JSON, "{\"refreshToken\":\"old-refresh\"}");

        assertEquals(401, response.getStatus());
        assertTrue(response.getHeaderString(HttpHeaders.WWW_AUTHENTICATE).startsWith("Basic "));
    }

    @Test
    public void unknownApiRouteStaysJsonInsteadOfFallingThroughToTheSpa() throws Exception {
        final ContainerResponse response = request("does-not-exist", "GET",
                MediaType.APPLICATION_JSON, null, null);

        assertProblem(response, 404);
        assertEquals("/api/does-not-exist", ((ApiErrorDto) response.getEntity()).getInstance());
    }

    @Test
    public void unsupportedMethodReturnsAProblem405AndAllowHeader() throws Exception {
        final ContainerResponse response = request("", "DELETE", MediaType.APPLICATION_JSON, null, null);

        assertProblem(response, 405);
        assertTrue(response.getAllowedMethods().contains("GET"));
    }

    @Test
    public void passwordResetIntentIsSelectedByVendorContentType() throws Exception {
        final ContainerResponse requestResponse = request(
                "users",
                "PATCH",
                MediaType.APPLICATION_JSON,
                VndMediaType.PASSWORD_RESET_REQUEST_V1,
                "{\"email\":\"patient@example.com\"}");
        final ContainerResponse confirmationResponse = request(
                "users",
                "PATCH",
                MediaType.APPLICATION_JSON,
                VndMediaType.PASSWORD_RESET_CONFIRMATION_V1,
                "{\"token\":\"opaque-token\",\"password\":\"new-password\",\"repeatPassword\":\"new-password\"}");

        assertEquals(202, requestResponse.getStatus());
        assertEquals(200, confirmationResponse.getStatus());
    }

    private ContainerResponse request(final String path,
                                      final String method,
                                      final String accept,
                                      final String contentType,
                                      final String body) throws Exception {
        final ContainerRequest request = new ContainerRequest(
                BASE_URI,
                BASE_URI.resolve(path),
                method,
                null,
                new MapPropertiesDelegate()
        );
        if (accept != null) {
            request.header(HttpHeaders.ACCEPT, accept);
        }
        if (contentType != null) {
            request.header(HttpHeaders.CONTENT_TYPE, contentType);
        }
        if (body != null) {
            request.setEntityStream(new ByteArrayInputStream(body.getBytes(StandardCharsets.UTF_8)));
        }
        return application.apply(request).get(5, TimeUnit.SECONDS);
    }

    private void assertProblem(final ContainerResponse response, final int status) {
        assertEquals(status, response.getStatus());
        assertEquals(ApiProblemResponses.PROBLEM_JSON, response.getMediaType().toString());
        assertTrue(response.getEntity() instanceof ApiErrorDto);
        final ApiErrorDto body = (ApiErrorDto) response.getEntity();
        assertEquals(status, body.getStatus());
        assertEquals("about:blank", body.getType());
        assertTrue(body.getDetail() != null && !body.getDetail().isBlank());
    }
}
