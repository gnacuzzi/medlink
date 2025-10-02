package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.*;
import ar.edu.itba.paw.model.exceptions.PageNotFoundException;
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

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/medics")
public class MedicController {

    private final static Logger LOGGER = LoggerFactory.getLogger(MedicController.class);
    private final MedicService medicService;
    private final PatientService patientService;
    private final ExamService examService;
    private final AppointmentService appointmentService;

    @Autowired
    public MedicController(final MedicService medicService,
                           final PatientService patientService,
                           final ExamService examService,
                          final AppointmentService appointmentService) {
        this.medicService = medicService;
        this.patientService = patientService;
        this.examService = examService;
        this.appointmentService = appointmentService;
    }

    // GET /medics
    @GetMapping({ "", "/" }) //todo: borrar si es que no hacemos la cartilla
    public ModelAndView getMedics(
            @RequestParam(value = "specialty", required = false) String specialty,
            @RequestParam(value = "licenseNumber", required = false) String licenseNumber,
            @RequestParam(value = "page", defaultValue = "1") final int page,
            @RequestParam(value = "size", defaultValue = "10") final int size) {

        LOGGER.info("Loading medics list with filters - specialty: {}, licenseNumber: {}, page: {}, size: {}", 
                   specialty, licenseNumber, page, size);

        final ModelAndView mav = new ModelAndView("medics");

        specialty = specialty != null ? specialty.trim() : null;
        licenseNumber = licenseNumber != null ? licenseNumber.trim() : null;

        if (specialty != null && specialty.isEmpty()) {
            specialty = null;
            LOGGER.info("Empty specialty parameter normalized to null");
        }
        if (licenseNumber != null && licenseNumber.isEmpty()) {
            licenseNumber = null;
            LOGGER.info("Empty licenseNumber parameter normalized to null");
        }

        try {
            PaginatedResult<Medic> paginatedMedics = medicService.findAllPaginated(null, specialty, licenseNumber, page,
                    size);

            if (licenseNumber != null && !licenseNumber.isEmpty() && paginatedMedics.getItems().isEmpty()) {
                LOGGER.warn("No medic found with license number: {}", licenseNumber);
                mav.addObject("error", "Medic not found with license number: " + licenseNumber);
            }

            LOGGER.info("Successfully retrieved {} medics with specialty '{}' and license number '{}' (page {} of {}, total: {})",
                    paginatedMedics.getItems().size(), specialty, licenseNumber, 
                    paginatedMedics.getCurrentPage(), paginatedMedics.getTotalPages(), paginatedMedics.getTotalItems());

            mav.addObject("paginatedResult", paginatedMedics);
            mav.addObject("medics", paginatedMedics.getItems());

            if (licenseNumber != null)
                mav.addObject("licenseNumber", licenseNumber);
            if (specialty != null)
                mav.addObject("specialty", specialty);

            // Agregar información de paginación al modelo
            mav.addObject("currentPage", paginatedMedics.getCurrentPage());
            mav.addObject("totalPages", paginatedMedics.getTotalPages());
            mav.addObject("totalItems", paginatedMedics.getTotalItems());
            mav.addObject("pageSize", paginatedMedics.getPageSize());
            mav.addObject("hasNext", paginatedMedics.hasNext());
            mav.addObject("hasPrevious", paginatedMedics.hasPrevious());

        } catch (Exception e) {
            LOGGER.error("Error retrieving paginated medics with specialty '{}' and license '{}': {}", 
                        specialty, licenseNumber, e.getMessage(), e);
            mav.addObject("error", "Error retrieving medics: " + e.getMessage());
            mav.addObject("medics", java.util.Collections.emptyList());
        }

        return mav;
    }

    @GetMapping("/{id}")
    public ModelAndView getMedicById(@PathVariable final UUID id,
            @RequestParam(value = "page", defaultValue = "1") final int page,
            @RequestParam(value = "size", defaultValue = "5") final int size) {
        
        LOGGER.info("Loading medic details for ID: {}, page: {}, size: {}", id, page, size);
        
        final ModelAndView mav = new ModelAndView("medic");

        // Determinar si el usuario es paciente
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isPatient = false;
        String currentUsername = "anonymous";
        
        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            currentUsername = auth.getName();
            isPatient = auth.getAuthorities().stream()
                    .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_PATIENT"));
            LOGGER.info("User {} accessing medic details, role: {}", currentUsername, isPatient ? "patient" : "medic");
        } else {
            LOGGER.warn("Unauthenticated or anonymous user attempting to access medic details for ID: {}", id);
        }
        
        mav.addObject("isPatient", isPatient);

        final Medic medic = medicService.findById(id);
        if (medic == null) {
            LOGGER.warn("Medic not found for ID: {} (requested by user: {})", id, currentUsername);
            throw new PageNotFoundException();
        }
        
        LOGGER.info("Successfully found medic: {} {} (ID: {}, license: {})", 
                   medic.getFirstName(), medic.getLastName(), id, medic.getLicenseNumber());
        mav.addObject("medic", medic);

        try {
            // Load exams
            final PaginatedResult<Exam> paginatedExams = examService.findAllPaginated(null, null, null, page, size, id);
            
            LOGGER.info("Retrieved {} exams for medic ID: {} (page {} of {}, total: {})", 
                       paginatedExams.getItems().size(), id, 
                       paginatedExams.getCurrentPage(), paginatedExams.getTotalPages(), 
                       paginatedExams.getTotalItems());

            mav.addObject("paginatedExams", paginatedExams);
            mav.addObject("exams", paginatedExams.getItems());

            mav.addObject("currentPage", paginatedExams.getCurrentPage());
            mav.addObject("totalPages", paginatedExams.getTotalPages());
            mav.addObject("totalItems", paginatedExams.getTotalItems());
            mav.addObject("pageSize", paginatedExams.getPageSize());
            mav.addObject("hasNext", paginatedExams.hasNext());
            mav.addObject("hasPrevious", paginatedExams.hasPrevious());

            // Add appointments for this medic
            final PaginatedResult<Appointment> paginatedAppointments = appointmentService.findAll(
                id, null, null, null, false, 1, 5);
            
            LOGGER.info("Retrieved {} appointments for medic ID: {}", 
                       paginatedAppointments.getItems().size(), id);
            
            mav.addObject("paginatedAppointments", paginatedAppointments);
            mav.addObject("appointments", paginatedAppointments.getItems());

        } catch (Exception e) {
            LOGGER.error("Error retrieving exams and appointments for medic ID {}: {}", id, e.getMessage(), e);
            mav.addObject("error", "Error retrieving exams: " + e.getMessage());
            mav.addObject("exams", List.of());
            mav.addObject("appointments", List.of());
        }

        return mav;
    }

    @GetMapping("/by-patient")
    public ModelAndView getMedicByPatient(
            @RequestParam(value = "specialty", required = false) String specialty,
            @RequestParam(value = "licenseNumber", required = false) String licenseNumber,
            @RequestParam(value = "page", defaultValue = "1") final int page,
            @RequestParam(value = "size", defaultValue = "10") final int size) {

        LOGGER.info("Loading medics by patient with filters - specialty: {}, licenseNumber: {}, page: {}, size: {}", 
                   specialty, licenseNumber, page, size);

        final ModelAndView mav = new ModelAndView("medics-by-patient");

        specialty = specialty != null ? specialty.trim() : null;
        licenseNumber = licenseNumber != null ? licenseNumber.trim() : null;

        if (specialty != null && specialty.isEmpty()) {
            specialty = null;
            LOGGER.info("Empty specialty parameter normalized to null");
        }
        if (licenseNumber != null && licenseNumber.isEmpty()) {
            licenseNumber = null;
            LOGGER.info("Empty licenseNumber parameter normalized to null");
        }

        final Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            LOGGER.warn("Unauthenticated access attempt to medics by patient endpoint");
            mav.addObject("error", "User not authenticated");
            mav.addObject("medicsbypatient", java.util.Collections.emptyList());
            return mav;
        }

        LOGGER.info("Authenticated user {} accessing medics by patient", auth.getName());

        try {
            final Patient currentPatient = patientService.findByEmail(auth.getName());
            if (currentPatient == null) {
                LOGGER.error("Patient profile not found for authenticated user: {}", auth.getName());
                mav.addObject("error", "Patient profile not found for current user");
                mav.addObject("", java.util.Collections.emptyList());
                return mav;
            }
            
            LOGGER.info("Found patient profile for user {}, patient ID: {} - fetching associated medics", 
                       auth.getName(), currentPatient.getId());

            PaginatedResult<Medic> paginatedMedics = appointmentService.findMedicsByPatient(
                    currentPatient.getId(), specialty, licenseNumber, page, size);

            if (licenseNumber != null && !licenseNumber.isEmpty() && paginatedMedics.getItems().isEmpty()) {
                LOGGER.warn("No medic found with license number: {} for patient ID: {}", licenseNumber, currentPatient.getId());
                mav.addObject("error", "Medic not found with license number: " + licenseNumber);
            }

            LOGGER.info("Successfully retrieved {} medics for patient ID: {} with specialty '{}' and license '{}' (page {} of {}, total: {})",
                    paginatedMedics.getItems().size(), currentPatient.getId(), specialty, licenseNumber, 
                    paginatedMedics.getCurrentPage(), paginatedMedics.getTotalPages(), paginatedMedics.getTotalItems());

            mav.addObject("paginatedResult", paginatedMedics);
            mav.addObject("medicsbypatient", paginatedMedics.getItems());

            if (licenseNumber != null)
                mav.addObject("licenseNumber", licenseNumber);
            if (specialty != null)
                mav.addObject("specialty", specialty);

            // Agregar información de paginación al modelo
            mav.addObject("currentPage", paginatedMedics.getCurrentPage());
            mav.addObject("totalPages", paginatedMedics.getTotalPages());
            mav.addObject("totalItems", paginatedMedics.getTotalItems());
            mav.addObject("pageSize", paginatedMedics.getPageSize());
            mav.addObject("hasNext", paginatedMedics.hasNext());
            mav.addObject("hasPrevious", paginatedMedics.hasPrevious());

        } catch (Exception e) {
            LOGGER.error("Error retrieving medics by patient with specialty '{}' and license '{}': {}", 
                        specialty, licenseNumber, e.getMessage(), e);
            mav.addObject("error", "Error retrieving medics: " + e.getMessage());
            mav.addObject("medicsbypatient", java.util.Collections.emptyList());
        }

        return mav;
    }

}
