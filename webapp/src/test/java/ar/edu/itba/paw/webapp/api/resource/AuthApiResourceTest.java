package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AuthenticationService;
import ar.edu.itba.paw.interfaces.AuthenticationTokens;
import ar.edu.itba.paw.webapp.api.dto.TokenRequestDto;
import ar.edu.itba.paw.webapp.api.dto.TokenResponseDto;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.Response;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.verify;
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
    public void loginDelegatesToAuthenticationUseCase() {
        // 1. Precondiciones
        final TokenRequestDto request = new TokenRequestDto();
        request.setEmail("medic@example.com");
        request.setPassword("secret");
        when(authenticationService.authenticate("medic@example.com", "secret")).thenReturn(tokens());

        // 2. Una única invocación al resource bajo prueba
        final Response response = resource.createToken(request);

        // 3. Postcondiciones
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertEquals("no-store", response.getHeaderString(HttpHeaders.CACHE_CONTROL));
        assertTrue(response.getEntity() instanceof TokenResponseDto);
        verify(authenticationService).authenticate("medic@example.com", "secret");
    }

    @Test
    public void refreshDelegatesToRotationUseCase() {
        // 1. Precondiciones
        final TokenRequestDto request = new TokenRequestDto();
        request.setRefreshToken("old-refresh");
        when(authenticationService.refresh("old-refresh")).thenReturn(tokens());

        // 2. Una única invocación al resource bajo prueba
        final Response response = resource.createToken(request);

        // 3. Postcondiciones
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(authenticationService).refresh("old-refresh");
    }

    private AuthenticationTokens tokens() {
        return new AuthenticationTokens("access", "new-refresh", "Bearer", 900);
    }
}
