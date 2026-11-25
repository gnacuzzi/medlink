package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AuthenticationService;
import ar.edu.itba.paw.model.exceptions.InvalidCredentialsException;
import ar.edu.itba.paw.webapp.api.VndMediaType;
import ar.edu.itba.paw.webapp.api.dto.RefreshTokenRequestDto;
import ar.edu.itba.paw.webapp.api.provider.ApiProblemResponses;
import ar.edu.itba.paw.webapp.api.provider.TokenResponses;
import org.springframework.stereotype.Controller;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Path("tokens")
@Controller
@Produces(MediaType.APPLICATION_JSON)
public class AuthApiResource {

    private final AuthenticationService authenticationService;

    public AuthApiResource(final AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createToken(@HeaderParam(HttpHeaders.AUTHORIZATION) final String authorization) {
        try {
            final String credentials = decodeBasic(authorization);
            final int separator = credentials.indexOf(':');
            if (separator <= 0 || separator == credentials.length() - 1) {
                throw new InvalidCredentialsException();
            }
            return TokenResponses.issued(authenticationService.authenticate(
                    credentials.substring(0, separator), credentials.substring(separator + 1)));
        } catch (InvalidCredentialsException e) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .type(ApiProblemResponses.PROBLEM_JSON)
                    .entity(ApiProblemResponses.body(401, e.getMessage(), null))
                    .header(HttpHeaders.WWW_AUTHENTICATE, "Basic realm=\"Medlink\", charset=\"UTF-8\"")
                    .header(HttpHeaders.CACHE_CONTROL, "no-store")
                    .build();
        }
    }

    @POST
    @Consumes(VndMediaType.REFRESH_TOKEN_REQUEST_V1)
    public Response refreshToken(@NotNull @Valid final RefreshTokenRequestDto request) {
        return TokenResponses.issued(authenticationService.refresh(request.getRefreshToken()));
    }

    private static String decodeBasic(final String authorization) {
        if (authorization == null || !authorization.regionMatches(true, 0, "Basic ", 0, 6)) {
            throw new InvalidCredentialsException();
        }
        try {
            final byte[] bytes = Base64.getDecoder().decode(authorization.substring(6).trim());
            return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
        } catch (IllegalArgumentException | CharacterCodingException e) {
            throw new InvalidCredentialsException();
        }
    }
}
