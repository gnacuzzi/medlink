package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.webapp.api.dto.TokenRequestDto;
import ar.edu.itba.paw.webapp.api.dto.TokenResponseDto;
import ar.edu.itba.paw.webapp.api.exception.ApiValidationException;
import ar.edu.itba.paw.webapp.auth.ApiTokenService;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import javax.ws.rs.core.UriInfo;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@Path("/")
@Controller
@Produces(MediaType.APPLICATION_JSON)
public class AuthApiResource {

    private final AuthenticationManager authenticationManager;
    private final ApiTokenService apiTokenService;
    private final Validator validator;

    @Context
    private UriInfo uriInfo;

    @Context
    private SecurityContext securityContext;

    public AuthApiResource(final AuthenticationManager authenticationManager,
                           final ApiTokenService apiTokenService,
                           final Validator validator) {
        this.authenticationManager = authenticationManager;
        this.apiTokenService = apiTokenService;
        this.validator = validator;
    }

    @POST
    @Path("token")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createToken(final TokenRequestDto requestDto) {
        // Renovación: un refresh token válido reemite el par de tokens sin credenciales.
        if (requestDto != null && requestDto.getRefreshToken() != null) {
            final PawUserDetails principal = apiTokenService.parseRefreshToken(requestDto.getRefreshToken());
            if (principal == null) {
                return unauthorized();
            }
            return tokens(principal);
        }

        validate(requestDto);

        try {
            final Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(requestDto.getEmail(), requestDto.getPassword())
            );

            return tokens((PawUserDetails) authentication.getPrincipal());
        } catch (BadCredentialsException e) {
            return unauthorized();
        }
    }

    private Response tokens(final PawUserDetails principal) {
        final TokenResponseDto body = new TokenResponseDto(
                apiTokenService.issueAccessToken(principal),
                apiTokenService.issueRefreshToken(principal),
                "Bearer",
                apiTokenService.getExpirationSeconds());
        return Response.ok(body)
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .build();
    }

    private Response unauthorized() {
        return Response.status(Response.Status.UNAUTHORIZED)
                .header(HttpHeaders.WWW_AUTHENTICATE, "Bearer")
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .build();
    }

    private void validate(final TokenRequestDto requestDto) {
        final Map<String, String> fieldErrors = new LinkedHashMap<>();

        if (requestDto == null) {
            throw new ApiValidationException("Validation failed.", fieldErrors);
        }

        final Set<ConstraintViolation<TokenRequestDto>> violations = validator.validate(requestDto);
        for (ConstraintViolation<TokenRequestDto> violation : violations) {
            fieldErrors.putIfAbsent(violation.getPropertyPath().toString(), violation.getMessage());
        }

        if (!fieldErrors.isEmpty()) {
            throw new ApiValidationException("Validation failed.", fieldErrors);
        }
    }

}
