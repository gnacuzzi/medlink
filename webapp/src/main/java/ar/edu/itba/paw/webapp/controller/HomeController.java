package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.exceptions.PageNotFoundException;
import ar.edu.itba.paw.webapp.form.MedicForm;
import ar.edu.itba.paw.webapp.form.PatientForm;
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
import java.util.List;
import java.util.Collections;
import java.util.UUID;
import ar.edu.itba.paw.model.User;

@Controller
@RequestMapping("/")
public class HomeController {
    private final PatientService patientService;
    private final MedicService medicService;
    private final ExamService examService;
    private final UserService userService;
    private final AuthenticationManager authenticationManager;

    @Autowired
    public HomeController(final PatientService patientService,
            final MedicService medicService, final ExamService examService, final UserService userService,
            final AuthenticationManager authenticationManager) {
        this.patientService = patientService;
        this.medicService = medicService;
        this.examService = examService;
        this.userService = userService;
        this.authenticationManager = authenticationManager;
    }

    @GetMapping({ "", "/" })
    public ModelAndView index(@RequestParam(value = "studiesPage", defaultValue = "1") int studiesPage,
                             @RequestParam(value = "appointmentsPage", defaultValue = "1") int appointmentsPage) {
        final ModelAndView mav = new ModelAndView("index");
        
        // Set active navigation based on current page
        mav.addObject("activeNav", "home");

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isPatient = false;
        boolean isMedic = false;
        boolean isAuthenticated = false;
        Medic currentMedic = null;
        Patient currentPatient = null;

        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            isAuthenticated = true;
            isPatient = auth.getAuthorities().stream()
                    .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_PATIENT"));
            isMedic = auth.getAuthorities().stream()
                    .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_MEDIC"));

            String email = auth.getName();
            try {
                List<User> users = userService.findAll(email, null, null);
                if (users != null && !users.isEmpty()) {
                    User currentUser = users.getFirst();
                    if (currentUser != null) {
                        if (isMedic && userService.isMedic(currentUser.getId())) {
                            List<Medic> medics = medicService.findAll(currentUser.getId(), null, null);
                            if (medics != null && !medics.isEmpty()) {
                                currentMedic = medics.getFirst();
                            }
                        } else if (isPatient && userService.isPatient(currentUser.getId())) {
                            List<Patient> patients = patientService.findAll(null, currentUser.getIdNumber(), null,
                                    null);
                            if (patients != null && !patients.isEmpty()) {
                                for (Patient patient : patients) {
                                    if (patient.getUser().getId().equals(currentUser.getId())) {
                                        currentPatient = patient;
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }

        mav.addObject("isAuthenticated", isAuthenticated);
        mav.addObject("isPatient", isPatient);
        mav.addObject("isMedic", isMedic);

        try {
            if (isMedic && currentMedic != null) {
                final UUID currentMedicId = currentMedic.getId();

                // Count unique patients for this medic using the service method
                var allExamsResult = examService.findAllPaginated(null, null, null, 1, 1000, currentMedicId);
                int doctorPatientsCount = (int) allExamsResult.getItems().stream()
                        .map(e -> e.getPatient().getId())
                        .distinct()
                        .count();
                mav.addObject("doctorPatientsCount", doctorPatientsCount);

                // Get pending exams with pagination using the service method
                List<ar.edu.itba.paw.model.Exam> pendingExams = examService.findPendingExamsByMedic(currentMedicId, 1000); // Get all pending
                long totalPendingExams = pendingExams.size();
                
                // Calculate pagination manually
                int pageSize = 4;
                int totalPages = (int) Math.ceil((double) totalPendingExams / pageSize);
                int startIndex = (studiesPage - 1) * pageSize;
                int endIndex = Math.min(startIndex + pageSize, (int) totalPendingExams);
                
                List<ar.edu.itba.paw.model.Exam> paginatedPendingExams = pendingExams.subList(startIndex, endIndex);
                
                // Create a custom paginated result
                ar.edu.itba.paw.model.PaginatedResult<ar.edu.itba.paw.model.Exam> pendingExamsResult = 
                    new ar.edu.itba.paw.model.PaginatedResult<>(paginatedPendingExams, (int) totalPendingExams, pageSize, studiesPage, totalPages);
                
                mav.addObject("pendingExamsResult", pendingExamsResult);
                mav.addObject("pendingExams", paginatedPendingExams);
                mav.addObject("pendingExamsCount", totalPendingExams);

                // For now, we'll set empty appointments until the service is available
                mav.addObject("pendingAppointments", Collections.emptyList());
                mav.addObject("pendingAppointmentsCount", 0);

            } else if (isPatient && currentPatient != null) {
                final UUID currentPatientId = currentPatient.getId();

                // Count unique medics for this patient using the service method
                long patientMedicsCount = examService.countUniqueMedicsByPatient(currentPatientId);
                mav.addObject("patientMedicsCount", patientMedicsCount);

                // Get pending exams for this patient with pagination using the service method
                List<ar.edu.itba.paw.model.Exam> pendingPatientExams = examService.findPendingExamsByPatient(currentPatientId, 1000); // Get all pending
                long totalPendingPatientExams = pendingPatientExams.size();
                
                // Calculate pagination for patient exams
                int pageSize = 4;
                int totalPages = (int) Math.ceil((double) totalPendingPatientExams / pageSize);
                int startIndex = (studiesPage - 1) * pageSize;
                int endIndex = Math.min(startIndex + pageSize, (int) totalPendingPatientExams);
                
                List<ar.edu.itba.paw.model.Exam> paginatedPendingPatientExams = pendingPatientExams.subList(startIndex, endIndex);
                
                // Create a custom paginated result for patient exams
                ar.edu.itba.paw.model.PaginatedResult<ar.edu.itba.paw.model.Exam> pendingPatientExamsResult = 
                    new ar.edu.itba.paw.model.PaginatedResult<>(paginatedPendingPatientExams, (int) totalPendingPatientExams, pageSize, studiesPage, totalPages);
                
                mav.addObject("pendingPatientExamsResult", pendingPatientExamsResult);
                mav.addObject("pendingPatientExams", paginatedPendingPatientExams);
                mav.addObject("pendingPatientExamsCount", totalPendingPatientExams);

                // For now, we'll set empty appointments until the service is available
                mav.addObject("pendingPatientAppointments", Collections.emptyList());
                mav.addObject("pendingPatientAppointmentsCount", 0);

            } else {
                mav.addObject("pendingExams", Collections.emptyList());
                mav.addObject("pendingExamsCount", 0);
                mav.addObject("pendingAppointmentsCount", 0);
                mav.addObject("pendingAppointments", Collections.emptyList());
                mav.addObject("patientExams", Collections.emptyList());
                mav.addObject("recentExams", Collections.emptyList());
                mav.addObject("pendingPatientExams", Collections.emptyList());
            }
        } catch (Exception ignored) {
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
        throw new PageNotFoundException();
    }

    @GetMapping("/{section:[a-zA-Z]+}/{path:[^.]*}")
    public ModelAndView handleInvalidTwoLevelPath(@PathVariable String section, @PathVariable String path) {
        throw new PageNotFoundException();
    }

    @GetMapping("/{level1:[a-zA-Z]+}/{level2:[a-zA-Z]+}/{path:[^.]*}")
    public ModelAndView handleInvalidThreeLevelPath(@PathVariable String level1, @PathVariable String level2,
            @PathVariable String path) {
        throw new PageNotFoundException();
    }

    @RequestMapping("/login")
    public ModelAndView loginForm() {
        return new ModelAndView("login");
    }

    @GetMapping("/register/patient")
    public ModelAndView createPatient(@ModelAttribute("patientForm") final PatientForm form) {
        return new ModelAndView("patient-form");
    }

    @PostMapping("/register/patient")
    public ModelAndView createPatient(
            @Valid @ModelAttribute("patientForm") final PatientForm form,
            final BindingResult errors,
            final HttpServletRequest request) {
        if (errors.hasErrors()) {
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
                form.getPassword());

        autoLogin(form.getEmail(), form.getPassword(), request);

        return new ModelAndView("redirect:/");
    }

    @GetMapping("/register/medic")
    public ModelAndView createMedic(@ModelAttribute("medicForm") final MedicForm form) {
        return new ModelAndView("medic-form");
    }

    @PostMapping("/register/medic")
    public ModelAndView createMedic(
            @Valid @ModelAttribute("medicForm") final MedicForm form,
            final BindingResult errors,
            final HttpServletRequest request) {
        if (errors.hasErrors()) {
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
                form.getPassword());

        autoLogin(form.getEmail(), form.getPassword(), request);

        return new ModelAndView("redirect:/");
    }

    private void autoLogin(String email, String password, HttpServletRequest request) {
        try {
            UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(email, password);
            token.setDetails(new WebAuthenticationDetails(request));

            Authentication authentication = authenticationManager.authenticate(token);
            SecurityContextHolder.getContext().setAuthentication(authentication);

            if (request.getSession(false) == null) {
                request.getSession(true);
            }
        } catch (Exception e) {
            // todo: tirar una excepcion para manejar el error
        }
    }

}