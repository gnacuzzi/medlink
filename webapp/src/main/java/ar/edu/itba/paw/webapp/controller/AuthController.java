package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PasswordResetService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.form.MedicForm;
import ar.edu.itba.paw.webapp.form.PatientForm;
import ar.edu.itba.paw.webapp.form.RequestNewPasswordForm;
import ar.edu.itba.paw.webapp.form.SetNewPasswordForm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.UUID;

@Controller
@RequestMapping("/")
public class AuthController {

    private final static Logger LOGGER = LoggerFactory.getLogger(AuthController.class);

    private final PasswordResetService passwordResetService;
    private final AuthenticationManager authenticationManager;
    private final PatientService patientService;
    private final MedicService medicService;

    @Autowired
    public AuthController(final PasswordResetService passwordResetService,
                          final PatientService patientService,
                          final MedicService medicService,
                          final AuthenticationManager authenticationManager) {
        this.passwordResetService = passwordResetService;
        this.authenticationManager = authenticationManager;
        this.patientService = patientService;
        this.medicService = medicService;
    }

    @RequestMapping(value = "/request-new-password", method = RequestMethod.GET)
    public ModelAndView requestNewPasswordForm(@ModelAttribute("requestNewPasswordForm") final RequestNewPasswordForm form) {
        return new ModelAndView("request-new-password");
    }

    @RequestMapping(value = "/request-new-password", method = RequestMethod.POST)
    public ModelAndView requestNewPassword(@Valid @ModelAttribute("requestNewPasswordForm") final RequestNewPasswordForm form,
                                          final BindingResult bindingResult) {
        LOGGER.info("POST /request-new-password called for email: {}", form.getEmail());
        
        if (bindingResult.hasErrors()) {
            LOGGER.warn("Form validation errors for password reset request: {}", bindingResult.getAllErrors());
            return requestNewPasswordForm(form);
        }

        
        passwordResetService.requestReset(form.getEmail());
        LOGGER.info("Password reset service call completed for email: {}", form.getEmail());
    

        // Always show success message to prevent email enumeration
        LOGGER.info("Returning success response for password reset request: {}", form.getEmail());
        ModelAndView mav = new ModelAndView("request-new-password");
        mav.addObject("success", true);
        return mav;
    }

    @RequestMapping(value = "/reset-password", method = RequestMethod.GET)
    public ModelAndView resetPasswordForm(@RequestParam("token") String token,
                                         @ModelAttribute("setNewPasswordForm") final SetNewPasswordForm form) {
        LOGGER.info("GET /reset-password called with token: {}...", token != null && token.length() > 8 ? token.substring(0, 8) : "invalid");

        // Validate token exists and is not expired
        UUID userId = passwordResetService.validateToken(token);
        if (userId == null) {
            LOGGER.warn("Invalid or expired token provided: {}...", token != null && token.length() > 8 ? token.substring(0, 8) : "invalid");
            ModelAndView mav = new ModelAndView("reset-password");
            mav.addObject("tokenError", true);
            return mav;
        }

        LOGGER.info("Valid token confirmed for user: {}", userId);
        form.setToken(token);
        return new ModelAndView("reset-password");
    }

    @RequestMapping(value = "/reset-password", method = RequestMethod.POST)
    public ModelAndView resetPassword(@Valid @ModelAttribute("setNewPasswordForm") final SetNewPasswordForm form,
                                     final BindingResult bindingResult) {

        LOGGER.info("POST /reset-password called with token from form: [{}] (len={})",
                    form.getToken(), form.getToken() != null ? form.getToken().length() : -1);
        
        if (bindingResult.hasErrors()) {
            LOGGER.warn("Form validation errors for password reset: {}", bindingResult.getAllErrors());
            return new ModelAndView("reset-password");
        }

        boolean resetSuccess = passwordResetService.confirmReset(form.getToken(), form.getPassword());
        
        ModelAndView mav = new ModelAndView("reset-password");
        
        if (resetSuccess) {
            LOGGER.info("Password successfully reset via controller for token: {}...", 
                       form.getToken() != null && form.getToken().length() > 8 ? form.getToken().substring(0, 8) : "null");
            mav.addObject("success", true);
        } else {
            LOGGER.warn("Failed to reset password in controller - invalid or expired token");
            mav.addObject("tokenError", true);
        }
        
        return mav;
    }

    @RequestMapping("/login")
    public ModelAndView loginForm() {
        LOGGER.info("Login form requested");
        return new ModelAndView("login");
    }

    @GetMapping("/register/patient")
    public ModelAndView createPatient(@ModelAttribute("patientForm") final PatientForm form) {
        LOGGER.info("Patient registration form requested");
        return new ModelAndView("patient-form");
    }

    @PostMapping("/register/patient")
    public ModelAndView createPatient(
            @Valid @ModelAttribute("patientForm") final PatientForm form,
            final BindingResult errors,
            final HttpServletRequest request) {

        LOGGER.info("Patient registration attempt for email: {}", form.getEmail());

        if (errors.hasErrors()) {
            LOGGER.warn("Patient registration failed due to validation errors for email: {}, errors: {}",
                    form.getEmail(), errors.getFieldErrors().size());
            return createPatient(form);
        }

        Patient patient = patientService.createOrUpdatePatient(
                form.getIdNumber(),
                form.getFirstName(),
                form.getLastName(),
                form.getDateOfBirth(),
                form.getEmail(),
                form.getMobile(),
                form.getCoverageName(),
                form.getCoveragePlan(),
                form.getAffiliateNumber(),
                form.getPassword(),
                request.getLocale().getLanguage());

        LOGGER.info("Patient successfully registered: {} {} (ID: {}, email: {})",
                patient.getFirstName(), patient.getLastName(), patient.getId(), patient.getUser().getEmail());

        autoLogin(form.getEmail(), form.getPassword(), request);

        LOGGER.info("Auto-login successful for newly registered patient: {}", form.getEmail());

        return new ModelAndView("redirect:/");
    }

    @GetMapping("/register/medic")
    public ModelAndView createMedic(@ModelAttribute("medicForm") final MedicForm form) {
        LOGGER.info("Medic registration form requested");
        return new ModelAndView("medic-form");
    }

    @PostMapping("/register/medic")
    public ModelAndView createMedic(
            @Valid @ModelAttribute("medicForm") final MedicForm form,
            final BindingResult errors,
            final HttpServletRequest request) {

        LOGGER.info("Medic registration attempt for email: {}, license: {}", form.getEmail(), form.getLicenseNumber());
        LOGGER.info("Office data - Address: {}, City: {}, PostalCode: {}, Country: {}",
                form.getAddress(), form.getCity(), form.getPostalCode(), form.getCountry());

        if (errors.hasErrors()) {
            LOGGER.warn("Medic registration failed due to validation errors for email: {}, errors: {}",
                    form.getEmail(), errors.getFieldErrors().size());
            return createMedic(form);
        }

        Medic medic = medicService.createOrUpdateMedic(
                form.getIdNumber(),
                form.getFirstName(),
                form.getLastName(),
                form.getDateOfBirth(),
                form.getEmail(),
                form.getMobile(),
                form.getLicenseNumber(),
                form.getSpecialty(),
                form.getPassword(),
                request.getLocale().getLanguage(),
                form.getFirstName(),
                form.getAddress(),
                form.getCity(),
                form.getPostalCode(),
                form.getCountry());

        LOGGER.info("Medic successfully registered: {} {} (ID: {}, email: {}, license: {})",
                medic.getFirstName(), medic.getLastName(), medic.getId(),
                medic.getUser().getEmail(), medic.getLicenseNumber());
        LOGGER.info("Saved office data - Name: {}, Address: {}, City: {}, PostalCode: {}, Country: {}",
                medic.getName(), medic.getAddress(), medic.getCity(), medic.getPostalCode(), medic.getCountry());

        autoLogin(form.getEmail(), form.getPassword(), request);

        LOGGER.info("Auto-login successful for newly registered medic: {}", form.getEmail());

        return new ModelAndView("redirect:/");
    }

    private void autoLogin(String email, String password, HttpServletRequest request) {
        LOGGER.info("Attempting auto-login for user: {}", email);

        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(email, password);
        token.setDetails(new WebAuthenticationDetails(request));

        Authentication authentication = authenticationManager.authenticate(token);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        if (request.getSession(false) == null) {
            request.getSession(true);
        }
        LOGGER.info("Auto-login successful for user: {}", email);
    }
}
