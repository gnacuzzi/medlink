package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.model.*;
import ar.edu.itba.paw.model.exceptions.PageNotFoundException;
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
import java.time.LocalTime;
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
    private final UserService userService;

    private final AppointmentService appointmentService;
    private final AuthenticationManager authenticationManager;

    @Autowired
    public HomeController(final PatientService patientService,
            final MedicService medicService, final ExamService examService, final UserService userService,
            final AppointmentService appointmentService,
            final AuthenticationManager authenticationManager) {
        this.patientService = patientService;
        this.medicService = medicService;
        this.examService = examService;
        this.userService = userService;
        this.appointmentService = appointmentService;
        this.authenticationManager = authenticationManager;
    }

    @GetMapping({ "", "/" })
    public ModelAndView index(@RequestParam(value = "page", defaultValue = "1") int page,
                             @RequestParam(value = "size", defaultValue = "5") int size,
                             @RequestParam(value = "section", defaultValue = "studies") String section) {
        
        LOGGER.info("Loading home page - page: {}, size: {}, section: {}", page, size, section);
        
        final ModelAndView mav = new ModelAndView("index");

        // Set active navigation based on current page
        mav.addObject("activeNav", "home");

        // todo: esto es innecesario porque ya esta en globalmodel
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isPatient = false;
        boolean isMedic = false;
        boolean isAuthenticated = false;
        Medic currentMedic = null;
        Patient currentPatient = null;

        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            isAuthenticated = true;
            String currentUsername = auth.getName();
            
            isPatient = auth.getAuthorities().stream()
                    .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_PATIENT"));
            isMedic = auth.getAuthorities().stream()
                    .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_MEDIC"));

            LOGGER.info("User {} authenticated - isPatient: {}, isMedic: {}", currentUsername, isPatient, isMedic);

            String email = auth.getName();
            try {
                List<User> users = userService.findAll(email, null, null);
                if (users != null && !users.isEmpty()) {
                    User currentUser = users.getFirst();
                    if (currentUser != null) {
                        LOGGER.info("Found user profile for {}, user ID: {}", email, currentUser.getId());
                        
                        if (isMedic && userService.isMedic(currentUser.getId())) {
                            List<Medic> medics = medicService.findAll(currentUser.getId(), null, null);
                            if (medics != null && !medics.isEmpty()) {
                                currentMedic = medics.getFirst();
                                LOGGER.info("Found medic profile for user {}: {} {} (ID: {})", 
                                           email, currentMedic.getFirstName(), currentMedic.getLastName(), currentMedic.getId());
                            } else {
                                LOGGER.warn("Medic profile not found for user {} despite having MEDIC role", email);
                            }
                        } else if (isPatient && userService.isPatient(currentUser.getId())) {
                            List<Patient> patients = patientService.findAll(null, currentUser.getIdNumber(), null, null);
                            if (patients != null && !patients.isEmpty()) {
                                for (Patient patient : patients) {
                                    if (patient.getUser().getId().equals(currentUser.getId())) {
                                        currentPatient = patient;
                                        LOGGER.info("Found patient profile for user {}: {} {} (ID: {})", 
                                                   email, currentPatient.getFirstName(), currentPatient.getLastName(), currentPatient.getId());
                                        break;
                                    }
                                }
                                if (currentPatient == null) {
                                    LOGGER.warn("Patient profile not found for user {} despite having PATIENT role", email);
                                }
                            } else {
                                LOGGER.warn("No patient records found for user {} despite having PATIENT role", email);
                            }
                        }
                    } else {
                        LOGGER.error("User object is null for authenticated user: {}", email);
                    }
                } else {
                    LOGGER.error("No user found with email: {} despite successful authentication", email);
                }
            } catch (Exception e) {
                LOGGER.error("Error loading user profile for {}: {}", email, e.getMessage(), e);
            }
        } else {
            LOGGER.info("Anonymous user accessing home page");
        }

        mav.addObject("isAuthenticated", isAuthenticated);
        mav.addObject("isPatient", isPatient);
        mav.addObject("isMedic", isMedic);

        try {
            if (isMedic && currentMedic != null) {
                final UUID currentMedicId = currentMedic.getId();
                
                LOGGER.info("Loading medic dashboard for {} (ID: {}), section: {}", currentMedic.getFirstName(), currentMedicId, section);

                // Count unique patients for this medic using the service method
                var allExamsResult = examService.findAllPaginated(null, null, null, 1, 1000, currentMedicId);
                int doctorPatientsCount = (int) allExamsResult.getItems().stream()
                        .map(e -> e.getPatient().getId())
                        .distinct()
                        .count();
                
                LOGGER.info("Medic {} has {} unique patients", currentMedicId, doctorPatientsCount);
                mav.addObject("doctorPatientsCount", doctorPatientsCount);

                // Handle different sections for medic
                if ("studies".equals(section)) {
                    LOGGER.info("Loading studies section for medic {}", currentMedicId);
                    
                    // Get pending exams with pagination using the service method
                    List<Exam> pendingExams = examService.findPendingExamsByMedic(currentMedicId, 1000); // Get all
                                                                                                         // pending
                    long totalPendingExams = pendingExams.size();
                    
                    LOGGER.info("Found {} pending exams for medic {}", totalPendingExams, currentMedicId);
                    
                    // Calculate pagination manually
                    int pageSize = size;
                    int totalPages = (int) Math.ceil((double) totalPendingExams / pageSize);
                    int startIndex = (page - 1) * pageSize;
                    int endIndex = Math.min(startIndex + pageSize, (int) totalPendingExams);

                    List<Exam> paginatedPendingExams = pendingExams.subList(startIndex, endIndex);

                    // Create a custom paginated result
                    PaginatedResult<Exam> pendingExamsResult = new PaginatedResult<>(paginatedPendingExams,
                            (int) totalPendingExams, pageSize, page, totalPages);

                    mav.addObject("pendingExamsResult", pendingExamsResult);
                    mav.addObject("pendingExams", paginatedPendingExams);
                    mav.addObject("pendingExamsCount", totalPendingExams);

                    // Get appointments without pagination for display
                    LocalDateTime now = LocalDateTime.now();
                    PaginatedResult<Appointment> pendingAppointmentsResult = appointmentService.findAll(currentMedicId,
                            null, now, null, false, 1, 5);
                    List<Appointment> pendingAppointments = pendingAppointmentsResult.getItems();
                    
                    LOGGER.info("Found {} pending appointments for medic {} (showing 5)", 
                               pendingAppointmentsResult.getTotalItems(), currentMedicId);
                    
                    mav.addObject("pendingAppointmentsResult", pendingAppointmentsResult);
                    mav.addObject("pendingAppointments", pendingAppointments);
                    mav.addObject("pendingAppointmentsCount", pendingAppointmentsResult.getTotalItems());

                } else if ("appointments".equals(section)) {
                    LOGGER.info("Loading appointments section for medic {}", currentMedicId);
                    
                    // Get appointments with pagination
                    LocalDateTime now = LocalDateTime.now();
                    PaginatedResult<Appointment> pendingAppointmentsResult = appointmentService.findAll(currentMedicId,
                            null, now, null, false, page, size);
                    List<Appointment> pendingAppointments = pendingAppointmentsResult.getItems();
                    
                    LOGGER.info("Retrieved {} appointments for medic {} (page {} of {}, total: {})", 
                               pendingAppointments.size(), currentMedicId, page, 
                               pendingAppointmentsResult.getTotalPages(), pendingAppointmentsResult.getTotalItems());
                    
                    mav.addObject("pendingAppointmentsResult", pendingAppointmentsResult);
                    mav.addObject("pendingAppointments", pendingAppointments);
                    mav.addObject("pendingAppointmentsCount", pendingAppointmentsResult.getTotalItems());

                    // Get studies without pagination for display
                    List<Exam> pendingExams = examService.findPendingExamsByMedic(currentMedicId, 5); // Get first 5
                    LOGGER.info("Found {} pending exams for medic {} (showing 5)", pendingExams.size(), currentMedicId);
                    
                    mav.addObject("pendingExams", pendingExams);
                    mav.addObject("pendingExamsCount", pendingExams.size());
                }

            } else if (isPatient && currentPatient != null) {
                final UUID currentPatientId = currentPatient.getId();

                LOGGER.info("Patient authenticated: ID={}, User ID={}", currentPatientId,
                        currentPatient.getUser().getId());

                // Count unique medics for this patient using the service method
                long patientMedicsCount = examService.countUniqueMedicsByPatient(currentPatientId);
                mav.addObject("patientMedicsCount", patientMedicsCount);

                LOGGER.info("Patient medics count: {}", patientMedicsCount);

                // Handle different sections for patient
                if ("patient-studies".equals(section)) {
                    // Get pending exams for this patient with pagination using the service method
                    List<Exam> pendingPatientExams = examService.findPendingExamsByPatient(currentPatientId, 1000); // Get
                                                                                                                    // all
                                                                                                                    // pending
                    long totalPendingPatientExams = pendingPatientExams.size();

                    LOGGER.info("Found {} pending exams for patient {}", totalPendingPatientExams, currentPatientId);

                    // Calculate pagination for patient exams
                    int pageSize = size;
                    int totalPages = (int) Math.ceil((double) totalPendingPatientExams / pageSize);
                    int startIndex = (page - 1) * pageSize;
                    int endIndex = Math.min(startIndex + pageSize, (int) totalPendingPatientExams);

                    List<Exam> paginatedPendingPatientExams = pendingPatientExams.subList(startIndex, endIndex);

                    // Create a custom paginated result for patient exams
                    PaginatedResult<Exam> pendingPatientExamsResult = new PaginatedResult<>(
                            paginatedPendingPatientExams, (int) totalPendingPatientExams, pageSize, page, totalPages);

                    mav.addObject("pendingPatientExamsResult", pendingPatientExamsResult);
                    mav.addObject("pendingPatientExams", paginatedPendingPatientExams);
                    mav.addObject("pendingPatientExamsCount", totalPendingPatientExams);

                    // Get appointments without pagination for display
                    LocalDateTime now = LocalDateTime.now();
                    PaginatedResult<Appointment> pendingPatientAppointmentsResult = appointmentService.findAll(null,
                            currentPatientId, now, null, false, 1, 5);
                    List<Appointment> pendingPatientAppointments = pendingPatientAppointmentsResult.getItems();
                    mav.addObject("pendingPatientAppointmentsResult", pendingPatientAppointmentsResult);
                    mav.addObject("pendingPatientAppointments", pendingPatientAppointments);
                    mav.addObject("pendingPatientAppointmentsCount", pendingPatientAppointmentsResult.getTotalItems());

                    LOGGER.info("Found {} pending appointments for patient {}",
                            pendingPatientAppointmentsResult.getTotalItems(), currentPatientId);

                } else if ("patient-appointments".equals(section)) {
                    // Get appointments with pagination
                    LocalDateTime now = LocalDateTime.now();
                    PaginatedResult<Appointment> pendingPatientAppointmentsResult = appointmentService.findAll(null,
                            currentPatientId, now, null, false, page, size);
                    List<Appointment> pendingPatientAppointments = pendingPatientAppointmentsResult.getItems();
                    mav.addObject("pendingPatientAppointmentsResult", pendingPatientAppointmentsResult);
                    mav.addObject("pendingPatientAppointments", pendingPatientAppointments);
                    mav.addObject("pendingPatientAppointmentsCount", pendingPatientAppointmentsResult.getTotalItems());

                    // Get studies without pagination for display
                    List<Exam> pendingPatientExams = examService.findPendingExamsByPatient(currentPatientId, 5); // Get
                                                                                                                 // first
                                                                                                                 // 4
                    mav.addObject("pendingPatientExams", pendingPatientExams);
                    mav.addObject("pendingPatientExamsCount", pendingPatientExams.size());

                    LOGGER.info("Found {} pending appointments and {} pending exams for patient {}",
                            pendingPatientAppointmentsResult.getTotalItems(), pendingPatientExams.size(),
                            currentPatientId);
                } else {
                    // Default section - load both studies and appointments
                    LOGGER.info("Loading default section for patient {}", currentPatientId);

                    // Get pending exams for this patient with pagination
                    List<Exam> pendingPatientExams = examService.findPendingExamsByPatient(currentPatientId, 1000);
                    long totalPendingPatientExams = pendingPatientExams.size();

                    // Calculate pagination for patient exams
                    int pageSize = size;
                    int totalPages = (int) Math.ceil((double) totalPendingPatientExams / pageSize);
                    int startIndex = (page - 1) * pageSize;
                    int endIndex = Math.min(startIndex + pageSize, (int) totalPendingPatientExams);

                    List<Exam> paginatedPendingPatientExams = pendingPatientExams.subList(startIndex, endIndex);

                    // Create a custom paginated result for patient exams
                    PaginatedResult<Exam> pendingPatientExamsResult = new PaginatedResult<>(
                            paginatedPendingPatientExams, (int) totalPendingPatientExams, pageSize, page, totalPages);

                    mav.addObject("pendingPatientExamsResult", pendingPatientExamsResult);
                    mav.addObject("pendingPatientExams", paginatedPendingPatientExams);
                    mav.addObject("pendingPatientExamsCount", totalPendingPatientExams);

                    // Get pending appointments for this patient
                    LocalDateTime now = LocalDateTime.now();
                    PaginatedResult<Appointment> pendingPatientAppointmentsResult = appointmentService.findAll(null,
                            currentPatientId, now, null, false, 1, 5);
                    List<Appointment> pendingPatientAppointments = pendingPatientAppointmentsResult.getItems();
                    mav.addObject("pendingPatientAppointmentsResult", pendingPatientAppointmentsResult);
                    mav.addObject("pendingPatientAppointments", pendingPatientAppointments);
                    mav.addObject("pendingPatientAppointmentsCount", pendingPatientAppointmentsResult.getTotalItems());

                    LOGGER.info("Default section - Found {} pending exams and {} pending appointments for patient {}",
                            totalPendingPatientExams, pendingPatientAppointmentsResult.getTotalItems(),
                            currentPatientId);
                }

            } else {
                if (isAuthenticated) {
                    LOGGER.warn("Authenticated user without valid medic or patient profile - isPatient: {}, isMedic: {}, currentMedic: {}, currentPatient: {}", 
                               isPatient, isMedic, currentMedic != null, currentPatient != null);
                } else {
                    LOGGER.info("Anonymous user accessing home page - showing default content");
                }
                
                mav.addObject("pendingExams", Collections.emptyList());
                mav.addObject("pendingExamsCount", 0);
                mav.addObject("pendingAppointmentsCount", 0);
                mav.addObject("pendingAppointments", Collections.emptyList());
                mav.addObject("patientExams", Collections.emptyList());
                mav.addObject("recentExams", Collections.emptyList());
                mav.addObject("pendingPatientExams", Collections.emptyList());
            }
        } catch (Exception e) {
            LOGGER.error("Error loading dashboard content for user {}: {}", 
                        auth != null ? auth.getName() : "anonymous", e.getMessage(), e);
            
            mav.addObject("error", "Error loading dashboard content");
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
        try {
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
        } catch (Exception e) {
            LOGGER.error("Error during patient registration for email {}: {}", form.getEmail(), e.getMessage(), e);
            return createPatient(form);
        }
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

        try {
            
            autoLogin(form.getEmail(), form.getPassword(), request);
            
            LOGGER.info("Auto-login successful for newly registered medic: {}", form.getEmail());

            return new ModelAndView("redirect:/");
        } catch (Exception e) {
            LOGGER.error("Error during medic registration for email {}: {}", form.getEmail(), e.getMessage(), e);
            return createMedic(form);
        }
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
            // todo: tirar una excepcion para manejar el error
        }
    }

}