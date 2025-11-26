package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.webapp.dto.LoginDto;
import ar.edu.itba.paw.webapp.dto.PatientDto;
import ar.edu.itba.paw.webapp.dto.PatientRegisterDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;

import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

@Path("auth")
@Controller
public class AuthApiController {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthApiController.class);

    @Context
    private UriInfo uriInfo;

    @Context
    private HttpServletRequest request;

    private final PatientService patientService;
    private final AuthenticationManager authenticationManager;

    @Inject
    public AuthApiController(final PatientService patientService,
                             final AuthenticationManager authenticationManager) {
        this.patientService = patientService;
        this.authenticationManager = authenticationManager;
    }

    @POST
    @Path("login")
    public Response login(@Valid final LoginDto loginDto) {
        LOGGER.info("API login attempt for email: {}", loginDto.getEmail());

        try {
            UsernamePasswordAuthenticationToken token =
                    new UsernamePasswordAuthenticationToken(loginDto.getEmail(), loginDto.getPassword());
            token.setDetails(new WebAuthenticationDetails(request));

            Authentication authentication = authenticationManager.authenticate(token);
            SecurityContextHolder.getContext().setAuthentication(authentication);

            if (request.getSession(false) == null) {
                request.getSession(true);
            }

            LOGGER.info("API login successful for user: {}", loginDto.getEmail());
            return Response.ok().build();

        } catch (Exception e) {
            LOGGER.warn("API login failed for email: {}", loginDto.getEmail(), e);
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
    }

    @POST
    @Path("register/patient")
    public Response registerPatient(@Valid final PatientRegisterDto dto) {
        LOGGER.info("API patient registration attempt for email: {}", dto.getEmail());


        Patient patient = patientService.createOrUpdatePatient(
                dto.getIdNumber(),
                dto.getFirstName(),
                dto.getLastName(),
                dto.getDateOfBirth(),
                dto.getEmail(),
                dto.getMobile(),
                dto.getCoverageName(),
                dto.getCoveragePlan(),
                dto.getAffiliateNumber(),
                dto.getPassword(),
                request.getLocale().getLanguage()
        );

        LOGGER.info("API patient successfully registered: {} {} (ID: {}, email: {})",
                patient.getFirstName(), patient.getLastName(), patient.getId(), patient.getEmail());

        autoLogin(dto.getEmail(), dto.getPassword());

        return Response
                .created(
                        uriInfo.getBaseUriBuilder()
                                .path("patients")
                                .path(patient.getId().toString())
                                .build()
                )
                .entity(PatientDto.fromPatient(patient, uriInfo))
                .build();
    }

    private void autoLogin(String email, String password) {
        LOGGER.info("Attempting auto-login for user: {}", email);

        UsernamePasswordAuthenticationToken token =
                new UsernamePasswordAuthenticationToken(email, password);
        token.setDetails(new WebAuthenticationDetails(request));

        Authentication authentication = authenticationManager.authenticate(token);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        if (request.getSession(false) == null) {
            request.getSession(true);
        }
        LOGGER.info("Auto-login successful for user: {}", email);
    }
}
