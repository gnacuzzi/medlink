package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AuthenticationService;
import ar.edu.itba.paw.interfaces.AuthenticationTokens;
import ar.edu.itba.paw.webapp.api.dto.TokenRequestDto;
import ar.edu.itba.paw.webapp.api.dto.TokenResponseDto;
import org.springframework.stereotype.Controller;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/")
@Controller
@Produces(MediaType.APPLICATION_JSON)
public class AuthApiResource {

    private final AuthenticationService authenticationService;

    public AuthApiResource(final AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @POST
    @Path("token")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createToken(@NotNull @Valid final TokenRequestDto requestDto) {
        final AuthenticationTokens tokens = hasText(requestDto.getRefreshToken())
                ? authenticationService.refresh(requestDto.getRefreshToken())
                : authenticationService.authenticate(requestDto.getEmail(), requestDto.getPassword());
        return tokens(tokens);
    }

    private Response tokens(final AuthenticationTokens tokens) {
        final TokenResponseDto body = new TokenResponseDto(
                tokens.getAccessToken(),
                tokens.getRefreshToken(),
                tokens.getTokenType(),
                tokens.getExpiresIn());
        return Response.ok(body)
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .build();
    }

    private boolean hasText(final String value) {
        return value != null && !value.trim().isEmpty();
    }

}
