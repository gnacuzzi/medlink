package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.*;
import ar.edu.itba.paw.model.exceptions.PageNotFoundException;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/patients")
public class PatientController {

    private final static Logger LOGGER = LoggerFactory.getLogger(PatientController.class);

    private final PatientService patientService;
    private final MedicService medicService;
    private final ExamService examService;
    private final AppointmentService appointmentService;

    @Autowired
    public PatientController(final PatientService patientService, final MedicService medicService, final ExamService examService,
                             final AppointmentService appointmentService) {
        this.patientService = patientService;
        this.medicService = medicService;
        this.examService = examService;
        this.appointmentService = appointmentService;
    }

    // GET /patients
    @GetMapping({ "", "/" })
    public ModelAndView getPatients(//by medic
            @RequestParam(value = "medicEmail", required = false) final String medicEmail,
            @RequestParam(value = "affiliateNumber", required = false) final String affiliateNumber,
            @RequestParam(value = "coverageName", required = false) final String coverageName,
            @RequestParam(value = "idNumber", required = false) final String idNumber,
            @RequestParam(value = "search", required = false) final String searchQuery,
            @RequestParam(value = "page", defaultValue = "1") final int page,
            @RequestParam(value = "size", defaultValue = "5") final int size) {

        final ModelAndView mav = new ModelAndView("patients");

        final Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            mav.addObject("error", "User not authenticated");
            mav.addObject("medicsbypatient", java.util.Collections.emptyList());
            return mav;
        }
        final Medic currentMedic = medicService.findByEmail(auth.getName());
        if (currentMedic == null) {
            mav.addObject("error", "Medic profile not found for current user");
            mav.addObject("", java.util.Collections.emptyList());
            return mav;
        }

        try {
            PaginatedResult<Patient> paginatedPatients = appointmentService.findPatientsByMedic(currentMedic.getId(), affiliateNumber, idNumber ,coverageName, medicEmail, page, size);

            mav.addObject("paginatedResult", paginatedPatients);
            mav.addObject("patients", paginatedPatients.getItems());
            mav.addObject("searchQuery", searchQuery);

            mav.addObject("currentPage", paginatedPatients.getCurrentPage());
            mav.addObject("totalPages", paginatedPatients.getTotalPages());
            mav.addObject("totalItems", paginatedPatients.getTotalItems());
            mav.addObject("pageSize", paginatedPatients.getPageSize());
            mav.addObject("hasNext", paginatedPatients.hasNext());
            mav.addObject("hasPrevious", paginatedPatients.hasPrevious());

        } catch (Exception e) {
            mav.addObject("patients", Collections.emptyList());
        }

        return mav;
    }

    // GET /patients/{id}
    @GetMapping("/{id}")
    public ModelAndView getPatientById(@PathVariable final UUID id,
            @RequestParam(value = "page", defaultValue = "1") final int page,
            @RequestParam(value = "size", defaultValue = "5") final int size,
            @RequestParam(value = "showPastAppointments", defaultValue = "false") final boolean showPastAppointments) {
        final ModelAndView mav = new ModelAndView("patient");

        // Determinar si el usuario es paciente
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isPatient = false;
        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            isPatient = auth.getAuthorities().stream()
                    .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_PATIENT"));
        }
        mav.addObject("isPatient", isPatient);
        mav.addObject("showPastAppointments", showPastAppointments);

        final Patient patient = patientService.findById(id);
        if (patient == null) {
            throw new PageNotFoundException();
        }

        mav.addObject("patient", patient);

        try {
            final PaginatedResult<Exam> paginatedExams = examService.findAllPaginated(null, id, null, page, size, null);

            mav.addObject("paginatedExams", paginatedExams);
            mav.addObject("exams", paginatedExams.getItems());

            mav.addObject("currentPage", paginatedExams.getCurrentPage());
            mav.addObject("totalPages", paginatedExams.getTotalPages());
            mav.addObject("totalItems", paginatedExams.getTotalItems());
            mav.addObject("pageSize", paginatedExams.getPageSize());
            mav.addObject("hasNext", paginatedExams.hasNext());
            mav.addObject("hasPrevious", paginatedExams.hasPrevious());

            // Add appointments for this patient with toggle between upcoming/past
            // Configure date filters based on appointment type
            LocalDateTime fromDate = showPastAppointments ? null : LocalDateTime.now();
            LocalDateTime toDate = showPastAppointments ? LocalDateTime.now() : null;
            boolean isDescending = showPastAppointments;
            
            final PaginatedResult<Appointment> paginatedAppointments = appointmentService.findAll(null, id, fromDate, toDate, isDescending, 1, 5);
            mav.addObject("paginatedAppointments", paginatedAppointments);
            mav.addObject("appointments", paginatedAppointments.getItems());

        } catch (Exception e) {
            mav.addObject("error", "Error retrieving exams: " + e.getMessage());
            mav.addObject("exams", List.of());
            mav.addObject("appointments", List.of());
        }

        return mav;
    }

}
