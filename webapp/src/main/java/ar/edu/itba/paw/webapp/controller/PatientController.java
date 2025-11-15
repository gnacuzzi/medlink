package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.PrescriptionService;
import ar.edu.itba.paw.model.*;
import ar.edu.itba.paw.model.exceptions.PageNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Controller
@RequestMapping("/patients")
public class PatientController {

    private final static Logger LOGGER = LoggerFactory.getLogger(PatientController.class);

    private final PatientService patientService;
    private final ExamService examService;
    private final AppointmentService appointmentService;
    private final PrescriptionService prescriptionService;

    @Autowired
    public PatientController(final PatientService patientService, final ExamService examService,
                             final AppointmentService appointmentService, final PrescriptionService prescriptionService) {
        this.patientService = patientService;
        this.examService = examService;
        this.appointmentService = appointmentService;
        this.prescriptionService = prescriptionService;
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
            @RequestParam(value = "size", defaultValue = "5") final int size,

            @ModelAttribute("Medic") Medic currentMedic
            ) {

        LOGGER.info("Loading patients list with filters - medicEmail: {}, affiliateNumber: {}, coverageName: {}, idNumber: {}, search: {}, page: {}, size: {}", 
                   medicEmail, affiliateNumber, coverageName, idNumber, searchQuery, page, size);

        final ModelAndView mav = new ModelAndView("patients");

        PaginatedResult<Patient> paginatedPatients = appointmentService.findPatientsByMedic(
            currentMedic.getId(), affiliateNumber, idNumber, coverageName, medicEmail, page, size);

        LOGGER.info("Successfully retrieved {} patients for medic ID: {} (page {} of {}, total: {})", 
                   paginatedPatients.getItems().size(), currentMedic.getId(), 
                   paginatedPatients.getCurrentPage(), paginatedPatients.getTotalPages(), 
                   paginatedPatients.getTotalItems());

        mav.addObject("paginatedResult", paginatedPatients);
        mav.addObject("patients", paginatedPatients.getItems());
        mav.addObject("searchQuery", searchQuery);

        mav.addObject("currentPage", paginatedPatients.getCurrentPage());
        mav.addObject("totalPages", paginatedPatients.getTotalPages());
        mav.addObject("totalItems", paginatedPatients.getTotalItems());
        mav.addObject("pageSize", paginatedPatients.getPageSize());
        mav.addObject("hasNext", paginatedPatients.hasNext());
        mav.addObject("hasPrevious", paginatedPatients.hasPrevious());

        return mav;
    }

    // GET /patients/{id}
    @GetMapping("/{id}")
    public ModelAndView getPatientById(@PathVariable final UUID id,
            @RequestParam(value = "examPage", defaultValue = "1") final int examPage,
            @RequestParam(value = "examSize", defaultValue = "5") final int examSize,
            @RequestParam(value = "page", defaultValue = "1") final int page,
            @RequestParam(value = "size", defaultValue = "5") final int size,
            @RequestParam(value = "prescriptionPage", defaultValue = "1") final int prescriptionPage,
            @RequestParam(value = "prescriptionSize", defaultValue = "5") final int prescriptionSize,
            @RequestParam(value = "showPastAppointments", defaultValue = "false") final boolean showPastAppointments,
            @ModelAttribute("isPatient") boolean isPatient,
            @ModelAttribute("Medic") Medic currentMedic,
            @ModelAttribute("RoleId") UUID currentRoleId) {
        
        LOGGER.info("Loading patient details for ID: {}, examPage: {}, examSize: {}, page: {}, size: {}, showPastAppointments: {}", 
                   id, examPage, examSize, page, size, showPastAppointments);
        
        final ModelAndView mav = new ModelAndView("patient");
        
        mav.addObject("showPastAppointments", showPastAppointments);

        final Optional<Patient> patientOpt = patientService.findById(id);
        if (!patientOpt.isPresent()) {
            LOGGER.warn("Patient not found for ID: {} (requested by user: {})", id, currentMedic.getEmail());
            throw new PageNotFoundException();
        }
        final Patient patient = patientOpt.get();

        LOGGER.info("Successfully found patient: {} {} (ID: {})", 
                   patient.getFirstName(), patient.getLastName(), id);
        mav.addObject("patient", patient);

        final PaginatedResult<Exam> paginatedExams = examService.findAllPaginated(null, id, null, null, null, examPage, examSize);
        
        LOGGER.info("Retrieved {} exams for patient ID: {} (page {} of {}, total: {})", 
                   paginatedExams.getItems().size(), id, 
                   paginatedExams.getCurrentPage(), paginatedExams.getTotalPages(), 
                   paginatedExams.getTotalItems());

        mav.addObject("paginatedExams", paginatedExams);
        mav.addObject("exams", paginatedExams.getItems());

        mav.addObject("currentPageExams", paginatedExams.getCurrentPage());
        mav.addObject("totalPagesExams", paginatedExams.getTotalPages());
        mav.addObject("totalItemsExams", paginatedExams.getTotalItems());
        mav.addObject("pageSizeExams", paginatedExams.getPageSize());
        mav.addObject("hasNextExams", paginatedExams.hasNext());
        mav.addObject("hasPreviousExams", paginatedExams.hasPrevious());

            LocalDateTime fromDate = showPastAppointments ? null : LocalDateTime.now();
            LocalDateTime toDate = showPastAppointments ? LocalDateTime.now() : null;
            boolean isDescending = showPastAppointments;
            
            LOGGER.info("Loading {} appointments for patient ID: {} with date filter from: {} to: {}", 
                       showPastAppointments ? "past" : "upcoming", id, fromDate, toDate);
            
            final PaginatedResult<Appointment> paginatedAppointments = appointmentService.findAll(
                currentRoleId, id, fromDate, toDate, isDescending, page, size);

        LOGGER.info("Retrieved {} appointments for patient ID: {} (page {} of {}, total: {})", 
                   paginatedAppointments.getItems().size(), id,
                   paginatedAppointments.getCurrentPage(), paginatedAppointments.getTotalPages(),
                   paginatedAppointments.getTotalItems());
        
        mav.addObject("paginatedAppointments", paginatedAppointments);
        mav.addObject("appointments", paginatedAppointments.getItems());

        // Appointments pagination metadata (distinct keys)
        mav.addObject("currentPageAppointments", paginatedAppointments.getCurrentPage());
        mav.addObject("totalPagesAppointments", paginatedAppointments.getTotalPages());
        mav.addObject("totalItemsAppointments", paginatedAppointments.getTotalItems());
        mav.addObject("pageSizeAppointments", paginatedAppointments.getPageSize());
        mav.addObject("hasNextAppointments", paginatedAppointments.hasNext());
        mav.addObject("hasPreviousAppointments", paginatedAppointments.hasPrevious());

        // Load prescriptions for the patient
        final PaginatedResult<Prescription> paginatedPrescriptions = prescriptionService.findAllPaginated(
                null, id, null, prescriptionPage, prescriptionSize, null);
        
        LOGGER.info("Retrieved {} prescriptions for patient ID: {} (page {} of {}, total: {})", 
                   paginatedPrescriptions.getItems().size(), id, 
                   paginatedPrescriptions.getCurrentPage(), paginatedPrescriptions.getTotalPages(), 
                   paginatedPrescriptions.getTotalItems());

        mav.addObject("paginatedPrescriptions", paginatedPrescriptions);
        mav.addObject("prescriptions", paginatedPrescriptions.getItems());

        mav.addObject("currentPagePrescriptions", paginatedPrescriptions.getCurrentPage());
        mav.addObject("totalPagesPrescriptions", paginatedPrescriptions.getTotalPages());
        mav.addObject("totalItemsPrescriptions", paginatedPrescriptions.getTotalItems());
        mav.addObject("pageSizePrescriptions", paginatedPrescriptions.getPageSize());
        mav.addObject("hasNextPrescriptions", paginatedPrescriptions.hasNext());
        mav.addObject("hasPreviousPrescriptions", paginatedPrescriptions.hasPrevious());

        return mav;
    }

}
