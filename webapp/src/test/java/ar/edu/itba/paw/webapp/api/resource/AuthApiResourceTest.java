package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AuthenticationService;
import ar.edu.itba.paw.interfaces.AuthenticationTokens;
import ar.edu.itba.paw.webapp.api.dto.RefreshTokenRequestDto;
import ar.edu.itba.paw.webapp.api.dto.TokenResponseDto;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.Response;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class AuthApiResourceTest {

    @Mock
    private AuthenticationService authenticationService;

    private AuthApiResource resource;

    @Before
    public void setUp() {
        resource = new AuthApiResource(authenticationService);
    }

    @Test
    public void loginReturnsTokenPairWithoutCaching() {
        final String credentials = Base64.getEncoder()
                .encodeToString("medic@example.com:señal:secreta".getBytes(StandardCharsets.UTF_8));
        when(authenticationService.authenticate("medic@example.com", "señal:secreta")).thenReturn(tokens());

        final Response response = resource.createToken("Basic " + credentials);

        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertSession(response);
    }

    @Test
    public void refreshReturnsRotatedTokenPairWithoutCaching() {
        // 1. Precondiciones
        final RefreshTokenRequestDto request = new RefreshTokenRequestDto();
        request.setRefreshToken("old-refresh");
        when(authenticationService.refresh("old-refresh")).thenReturn(tokens());

        // 2. Una única invocación al resource bajo prueba
        final Response response = resource.refreshToken(request);

        // 3. Postcondiciones
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertSession(response);
    }

    private void assertSession(Response response) {
        assertEquals("no-store", response.getHeaderString(HttpHeaders.CACHE_CONTROL));
        assertEquals("access", response.getHeaderString("X-Access-Token"));
        assertEquals("new-refresh", response.getHeaderString("X-Refresh-Token"));
        TokenResponseDto body = (TokenResponseDto) response.getEntity();
        assertEquals("Bearer", body.getTokenType());
        assertEquals(900, body.getExpiresIn());
    }

    private AuthenticationTokens tokens() {
        return new AuthenticationTokens("access", "new-refresh", "Bearer", 900);
    }
}
