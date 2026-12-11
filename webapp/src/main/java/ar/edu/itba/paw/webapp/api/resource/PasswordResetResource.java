package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AuthenticationService;
import ar.edu.itba.paw.interfaces.AuthenticationTokens;
import ar.edu.itba.paw.interfaces.PasswordResetService;
import ar.edu.itba.paw.webapp.api.VndMediaType;
import ar.edu.itba.paw.webapp.api.dto.PasswordResetConfirmationDto;
import ar.edu.itba.paw.webapp.api.dto.PasswordResetRequestDto;
import ar.edu.itba.paw.webapp.api.dto.TokenResponseDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.PATCH;
import javax.ws.rs.Path;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.Response;

/**
 * Password recovery updates the user resource. The two intents are negotiated through
 * vendor media types, without action verbs in the URI or a user id supplied by the client.
 */
@Path("/users")
@Controller
public class PasswordResetResource {

    private static final Logger LOGGER = LoggerFactory.getLogger(PasswordResetResource.class);

    private final PasswordResetService passwordResetService;
    private final AuthenticationService authenticationService;

    public PasswordResetResource(final PasswordResetService passwordResetService,
                                 final AuthenticationService authenticationService) {
        this.passwordResetService = passwordResetService;
        this.authenticationService = authenticationService;
    }

    @PATCH
    @Consumes(VndMediaType.PASSWORD_RESET_REQUEST_V1)
    public Response requestReset(@NotNull @Valid final PasswordResetRequestDto request) {
        passwordResetService.requestReset(request.getEmail().trim());
        return Response.accepted()
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .build();
    }

    @PATCH
    @Consumes(VndMediaType.PASSWORD_RESET_CONFIRMATION_V1)
    public Response confirmReset(@NotNull @Valid final PasswordResetConfirmationDto request) {
        final String email = passwordResetService.confirmReset(request.getToken(), request.getPassword());

        try {
            final AuthenticationTokens tokens = authenticationService.authenticate(email, request.getPassword());
            return Response.ok(new TokenResponseDto(
                            tokens.getAccessToken(),
                            tokens.getRefreshToken(),
                            tokens.getTokenType(),
                            tokens.getExpiresIn()))
                    .header(HttpHeaders.CACHE_CONTROL, "no-store")
                    .build();
        } catch (RuntimeException exception) {
            // El reset ya fue confirmado y el token consumido. El cliente puede iniciar sesión
            // normalmente con la contraseña nueva aunque la emisión automática haya fallado.
            LOGGER.warn("Password reset completed but automatic authentication failed for {}", email, exception);
            return Response.noContent()
                    .header(HttpHeaders.CACHE_CONTROL, "no-store")
                    .build();
        }
    }
}
