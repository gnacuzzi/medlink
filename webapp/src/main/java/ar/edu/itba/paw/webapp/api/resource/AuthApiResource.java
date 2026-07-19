package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.webapp.api.dto.CurrentUserDto;
import ar.edu.itba.paw.webapp.api.dto.TokenRequestDto;
import ar.edu.itba.paw.webapp.api.dto.TokenResponseDto;
import ar.edu.itba.paw.webapp.api.exception.ApiValidationException;
import ar.edu.itba.paw.webapp.auth.ApiTokenService;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;

import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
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
import java.util.Optional;
import java.util.Set;

@Path("/")
@Controller
@Produces(MediaType.APPLICATION_JSON)
public class AuthApiResource {

    private final AuthenticationManager authenticationManager;
    private final ApiTokenService apiTokenService;
    private final UserService userService;
    private final PatientService patientService;
    private final MedicService medicService;
    private final Validator validator;

    @Context
    private UriInfo uriInfo;

    @Context
    private SecurityContext securityContext;

    public AuthApiResource(final AuthenticationManager authenticationManager,
                           final ApiTokenService apiTokenService,
                           final UserService userService,
                           final PatientService patientService,
                           final MedicService medicService,
                           final Validator validator) {
        this.authenticationManager = authenticationManager;
        this.apiTokenService = apiTokenService;
        this.userService = userService;
        this.patientService = patientService;
        this.medicService = medicService;
        this.validator = validator;
    }

    @POST
    @Path("token")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createToken(final TokenRequestDto requestDto) {
        validate(requestDto);

        try {
            final Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(requestDto.getEmail(), requestDto.getPassword())
            );

            final PawUserDetails principal = (PawUserDetails) authentication.getPrincipal();
            final String token = apiTokenService.issue(principal);

            return Response.ok(new TokenResponseDto(token, "Bearer", apiTokenService.getExpirationSeconds()))
                    .header(HttpHeaders.CACHE_CONTROL, "no-store")
                    .build();
        } catch (BadCredentialsException e) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .header(HttpHeaders.WWW_AUTHENTICATE, "Bearer")
                    .header(HttpHeaders.CACHE_CONTROL, "no-store")
                    .build();
        }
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

    @GET
    @Path("me")
    public Response getCurrentUser() {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof PawUserDetails)) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }

        final PawUserDetails principal = (PawUserDetails) authentication.getPrincipal();
        final Optional<User> userOpt = userService.findByEmail(principal.getUsername());

        if (!userOpt.isPresent()) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }

        final User user = userOpt.get();
        final CurrentUserDto dto = new CurrentUserDto();
        dto.setEmail(user.getEmail());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());

        final CurrentUserDto.Links links = new CurrentUserDto.Links();
        links.setSelf(uriInfo.getBaseUriBuilder().path("me").build());

        if (principal.isPatient()) {
            final Patient patient = patientService.findByUserId(user.getId()).orElse(null);
            if (patient == null) {
                return Response.status(Response.Status.UNAUTHORIZED).build();
            }
            dto.setId(patient.getId().toString());
            dto.setRole("PATIENT");
            links.setResource(uriInfo.getBaseUriBuilder().path("patients").path(patient.getId().toString()).build());
        } else if (principal.isMedic()) {
            final Medic medic = medicService.findByUserId(user.getId()).orElse(null);
            if (medic == null) {
                return Response.status(Response.Status.UNAUTHORIZED).build();
            }
            dto.setId(medic.getId().toString());
            dto.setRole("MEDIC");
            links.setResource(uriInfo.getBaseUriBuilder().path("medics").path(medic.getId().toString()).build());
        } else {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }

        dto.setLinks(links);
        return Response.ok(dto).build();
    }
}
