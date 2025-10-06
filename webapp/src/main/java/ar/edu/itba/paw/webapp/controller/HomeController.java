package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.model.*;
import ar.edu.itba.paw.model.exceptions.PageNotFoundException;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.form.MedicForm;
import ar.edu.itba.paw.webapp.form.PatientForm;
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
import java.time.LocalDateTime;
import java.util.List;
import java.util.Collections;
import java.util.UUID;

@Controller
@RequestMapping("/")
public class HomeController {

    private final static Logger LOGGER = LoggerFactory.getLogger(HomeController.class);

    private final PatientService patientService;
    private final MedicService medicService;
    private final ExamService examService;

    private final AppointmentService appointmentService;
    private final AuthenticationManager authenticationManager;

    @Autowired
    public HomeController(final PatientService patientService,
            final MedicService medicService, final ExamService examService,
            final AppointmentService appointmentService,
            final AuthenticationManager authenticationManager) {
        this.patientService = patientService;
        this.medicService = medicService;
        this.examService = examService;
        this.appointmentService = appointmentService;
        this.authenticationManager = authenticationManager;
    }

    @GetMapping({ "", "/" })
    public ModelAndView index(
            @ModelAttribute("isPatient") Boolean isPatient,
            @ModelAttribute("isMedic") Boolean isMedic,
            @ModelAttribute("Patient") Patient currentPatient,
            @ModelAttribute("Medic") Medic currentMedic) {
        
        LOGGER.info("Loading home page");
        
        final ModelAndView mav = new ModelAndView("index");

        // Set active navigation based on current page
        mav.addObject("activeNav", "home");

        if (Boolean.TRUE.equals(isMedic) && currentMedic != null) {
            final UUID currentMedicId = currentMedic.getId();
            
            LOGGER.info("Loading medic dashboard for {} (ID: {})", currentMedic.getFirstName(), currentMedicId);

            // Count unique patients for this medic using the service method
            var allExamsResult = examService.findAllPaginated(null, null, null, 1, 1000, currentMedicId);
            int doctorPatientsCount = (int) allExamsResult.getItems().stream()
                    .map(e -> e.getPatient().getId())
                    .distinct()
                    .count();
            
            LOGGER.info("Medic {} has {} unique patients", currentMedicId, doctorPatientsCount);
            mav.addObject("doctorPatientsCount", doctorPatientsCount);

            // Get first 5 pending exams
            List<Exam> pendingExams = examService.findPendingExamsByMedic(currentMedicId, 3);
            long totalPendingExams = examService.findPendingExamsByMedic(currentMedicId, 1000).size();
            
            LOGGER.info("Found {} pending exams for medic {} (showing 3)", totalPendingExams, currentMedicId);
            
            mav.addObject("pendingExams", pendingExams);
            mav.addObject("pendingExamsCount", totalPendingExams);

            // Get first 5 pending appointments
            LocalDateTime now = LocalDateTime.now();
            PaginatedResult<Appointment> pendingAppointmentsResult = appointmentService.findAll(currentMedicId,
                    null, now, null, false, 1, 3);
            List<Appointment> pendingAppointments = pendingAppointmentsResult.getItems();
            
            LOGGER.info("Found {} pending appointments for medic {} (showing 3)", 
                       pendingAppointmentsResult.getTotalItems(), currentMedicId);
            
            mav.addObject("pendingAppointments", pendingAppointments);
            mav.addObject("pendingAppointmentsCount", pendingAppointmentsResult.getTotalItems());

        } else if (Boolean.TRUE.equals(isPatient) && currentPatient != null) {
            final UUID currentPatientId = currentPatient.getId();

            LOGGER.info("Patient authenticated: ID={}, User ID={}", currentPatientId,
                    currentPatient.getUser().getId());

            // Count unique medics for this patient using the service method
            long patientMedicsCount = examService.countUniqueMedicsByPatient(currentPatientId);
            mav.addObject("patientMedicsCount", patientMedicsCount);

            LOGGER.info("Patient medics count: {}", patientMedicsCount);

            // Get first 5 pending exams for this patient
            List<Exam> pendingPatientExams = examService.findPendingExamsByPatient(currentPatientId, 3);
            long totalPendingPatientExams = examService.findPendingExamsByPatient(currentPatientId, 1000).size();

            LOGGER.info("Found {} pending exams for patient {} (showing 3)", totalPendingPatientExams, currentPatientId);

            mav.addObject("pendingPatientExams", pendingPatientExams);
            mav.addObject("pendingPatientExamsCount", totalPendingPatientExams);

            // Get first 5 pending appointments for this patient
            LocalDateTime now = LocalDateTime.now();
            PaginatedResult<Appointment> pendingPatientAppointmentsResult = appointmentService.findAll(null,
                    currentPatientId, now, null, false, 1, 3);
            List<Appointment> pendingPatientAppointments = pendingPatientAppointmentsResult.getItems();
            mav.addObject("pendingPatientAppointments", pendingPatientAppointments);
            mav.addObject("pendingPatientAppointmentsCount", pendingPatientAppointmentsResult.getTotalItems());

            LOGGER.info("Found {} pending appointments for patient {} (showing 3)",
                    pendingPatientAppointmentsResult.getTotalItems(), currentPatientId);

        } else {
            LOGGER.info("User accessing home page without specific role or profile - showing default content");
            
            mav.addObject("pendingExams", Collections.emptyList());
            mav.addObject("pendingExamsCount", 0);
            mav.addObject("pendingAppointmentsCount", 0);
            mav.addObject("pendingAppointments", Collections.emptyList());
            mav.addObject("patientExams", Collections.emptyList());
            mav.addObject("recentExams", Collections.emptyList());
            mav.addObject("pendingPatientExams", Collections.emptyList());
        }
        return mav;
    }

    @GetMapping("/{path:[^.]*}")
    public ModelAndView handleInvalidPath(@PathVariable String path) {
        LOGGER.warn("Invalid path accessed: /{}", path);
        throw new PageNotFoundException();
    }

    @GetMapping("/{section:[a-zA-Z]+}/{path:[^.]*}")
    public ModelAndView handleInvalidTwoLevelPath(@PathVariable String section, @PathVariable String path) {
        LOGGER.warn("Invalid two-level path accessed: /{}/{}", section, path);
        throw new PageNotFoundException();
    }

    @GetMapping("/{level1:[a-zA-Z]+}/{level2:[a-zA-Z]+}/{path:[^.]*}")
    public ModelAndView handleInvalidThreeLevelPath(@PathVariable String level1, @PathVariable String level2,
            @PathVariable String path) {
        LOGGER.warn("Invalid three-level path accessed: /{}/{}/{}", level1, level2, path);
        throw new PageNotFoundException();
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
        
        try {
            UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(email, password);
            token.setDetails(new WebAuthenticationDetails(request));

            Authentication authentication = authenticationManager.authenticate(token);
            SecurityContextHolder.getContext().setAuthentication(authentication);

            if (request.getSession(false) == null) {
                request.getSession(true);
            }
            
            LOGGER.info("Auto-login successful for user: {}", email);
        } catch (Exception e) {
            LOGGER.error("Auto-login failed for user {}: {}", email, e.getMessage(), e);
            throw new InvalidParameterException("Auto-login failed. Please try logging in manually.");
        }
    }

}