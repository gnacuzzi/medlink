package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.PasswordResetConfirmationService;
import ar.edu.itba.paw.interfaces.PasswordResetService;
import ar.edu.itba.paw.webapp.api.VndMediaType;
import ar.edu.itba.paw.webapp.api.dto.PasswordResetConfirmationDto;
import ar.edu.itba.paw.webapp.api.dto.PasswordResetRequestDto;
import ar.edu.itba.paw.webapp.api.provider.TokenResponses;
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

    private final PasswordResetService passwordResetService;
    private final PasswordResetConfirmationService confirmationService;

    public PasswordResetResource(final PasswordResetService passwordResetService,
                                 final PasswordResetConfirmationService confirmationService) {
        this.passwordResetService = passwordResetService;
        this.confirmationService = confirmationService;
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
        return confirmationService.confirmResetAndSignIn(request.getToken(), request.getPassword())
                .map(TokenResponses::issued)
                .orElseGet(() -> Response.noContent().header(HttpHeaders.CACHE_CONTROL, "no-store").build());
    }
}
