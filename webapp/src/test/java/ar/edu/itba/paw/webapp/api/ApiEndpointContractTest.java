package ar.edu.itba.paw.webapp.api;

import ar.edu.itba.paw.interfaces.AuthenticationService;
import ar.edu.itba.paw.interfaces.AuthenticationTokens;
import ar.edu.itba.paw.interfaces.PasswordResetService;
import ar.edu.itba.paw.webapp.api.dto.ApiErrorDto;
import ar.edu.itba.paw.webapp.api.dto.ApiDescriptorDto;
import ar.edu.itba.paw.webapp.api.provider.ApiProblemResponseFilter;
import ar.edu.itba.paw.webapp.api.provider.ApiProblemResponses;
import ar.edu.itba.paw.webapp.api.provider.ApiThrowableMapper;
import ar.edu.itba.paw.webapp.api.resource.ApiRootResource;
import ar.edu.itba.paw.webapp.api.resource.AuthApiResource;
import ar.edu.itba.paw.webapp.api.resource.PasswordResetResource;
import org.glassfish.jersey.internal.MapPropertiesDelegate;
import org.glassfish.jersey.server.ApplicationHandler;
import org.glassfish.jersey.server.ContainerRequest;
import org.glassfish.jersey.server.ContainerResponse;
import org.glassfish.jersey.server.ResourceConfig;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Contract tests that cross Jersey routing and content negotiation. */
public class ApiEndpointContractTest {

    private static final URI BASE_URI = URI.create("http://localhost/api/");

    private ApplicationHandler application;

    @Before
    public void setUp() {
        final AuthenticationService authenticationService = mock(AuthenticationService.class);
        final PasswordResetService passwordResetService = mock(PasswordResetService.class);
        when(passwordResetService.confirmReset("opaque-token", "new-password"))
                .thenReturn("patient@example.com");
        when(authenticationService.authenticate("patient@example.com", "new-password"))
                .thenReturn(new AuthenticationTokens("access", "refresh", "Bearer", 900));
        final ResourceConfig config = new ResourceConfig()
                .register(ApiRootResource.class)
                .register(new AuthApiResource(authenticationService))
                .register(new PasswordResetResource(passwordResetService, authenticationService))
                .register(ApiThrowableMapper.class)
                .register(ApiProblemResponseFilter.class);
        application = new ApplicationHandler(config);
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
        assertProblem(request("token", "POST", MediaType.APPLICATION_JSON,
                MediaType.TEXT_PLAIN, "{}"), 415);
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
