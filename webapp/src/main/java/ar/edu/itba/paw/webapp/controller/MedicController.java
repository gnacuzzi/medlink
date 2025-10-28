package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.MedicService;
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
import java.util.UUID;

@Controller
@RequestMapping("/medics")
public class MedicController {

    private final static Logger LOGGER = LoggerFactory.getLogger(MedicController.class);
    private final MedicService medicService;
    private final ExamService examService;
    private final AppointmentService appointmentService;
    private final PrescriptionService prescriptionService;

    @Autowired
    public MedicController(final MedicService medicService,
            final ExamService examService,
            final AppointmentService appointmentService,
            final PrescriptionService prescriptionService) {
        this.medicService = medicService;
        this.examService = examService;
        this.appointmentService = appointmentService;
        this.prescriptionService = prescriptionService;
    }

    // GET /medics
    @GetMapping({ "", "/" })
    public ModelAndView getMedicByPatient(
            @RequestParam(value = "specialty", required = false) String specialty,
            @RequestParam(value = "licenseNumber", required = false) String licenseNumber,
            @RequestParam(value = "page", defaultValue = "1") final int page,
            @RequestParam(value = "size", defaultValue = "10") final int size,
            @ModelAttribute("Patient") Patient currentPatient) {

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

        if (currentPatient == null) {
            LOGGER.error("Patient profile not found for authenticated user");
            mav.addObject("error", "Patient profile not found for current user");
            mav.addObject("medicsbypatient", java.util.Collections.emptyList());
            return mav;
        }

        LOGGER.info("Found patient profile for user {}, patient ID: {} - fetching associated medics",
                currentPatient.getEmail(), currentPatient.getId());

        PaginatedResult<Medic> paginatedMedics = appointmentService.findMedicsByPatient(
                currentPatient.getId(), specialty, licenseNumber, page, size);

        if (licenseNumber != null && !licenseNumber.isEmpty() && paginatedMedics.getItems().isEmpty()) {
            LOGGER.warn("No medic found with license number: {} for patient ID: {}", licenseNumber,
                    currentPatient.getId());
            mav.addObject("error", "Medic not found with license number: " + licenseNumber);
        }

        LOGGER.info(
                "Successfully retrieved {} medics for patient ID: {} with specialty '{}' and license '{}' (page {} of {}, total: {})",
                paginatedMedics.getItems().size(), currentPatient.getId(), specialty, licenseNumber,
                paginatedMedics.getCurrentPage(), paginatedMedics.getTotalPages(), paginatedMedics.getTotalItems());

        mav.addObject("paginatedResult", paginatedMedics);
        mav.addObject("medicsbypatient", paginatedMedics.getItems());

        if (licenseNumber != null)
            mav.addObject("licenseNumber", licenseNumber);
        if (specialty != null)
            mav.addObject("specialty", specialty);

        mav.addObject("currentPage", paginatedMedics.getCurrentPage());
        mav.addObject("totalPages", paginatedMedics.getTotalPages());
        mav.addObject("totalItems", paginatedMedics.getTotalItems());
        mav.addObject("pageSize", paginatedMedics.getPageSize());
        mav.addObject("hasNext", paginatedMedics.hasNext());
        mav.addObject("hasPrevious", paginatedMedics.hasPrevious());

        return mav;
    }

    @GetMapping("/{id}")
    public ModelAndView getMedicById(@PathVariable final UUID id,
            @RequestParam(value = "examPage", defaultValue = "1") final int examPage,
            @RequestParam(value = "examSize", defaultValue = "5") final int examSize,
            @RequestParam(value = "page", defaultValue = "1") final int page,
            @RequestParam(value = "size", defaultValue = "5") final int size,
            @RequestParam(value = "prescriptionPage", defaultValue = "1") final int prescriptionPage,
            @RequestParam(value = "prescriptionSize", defaultValue = "5") final int prescriptionSize,
            @RequestParam(value = "showPastAppointments", defaultValue = "false") final boolean showPastAppointments,
            @ModelAttribute("Patient") Patient currentPatient,
            @ModelAttribute("RoleId") UUID currentRoleId) {

        LOGGER.info("Loading medic details for ID: {}, examPage: {}, examSize: {}, page: {}, size: {}, prescriptionPage: {}, prescriptionSize: {}, showPastAppointments: {}",
                id, examPage, examSize, page, size, prescriptionPage, prescriptionSize, showPastAppointments);

        final ModelAndView mav = new ModelAndView("medic");

        mav.addObject("showPastAppointments", showPastAppointments);

        final Medic medic = medicService.findById(id);
        if (medic == null) {
            LOGGER.warn("Medic not found for ID: {} (requested by user: {})", id, currentPatient.getEmail());
            throw new PageNotFoundException();
        }

        LOGGER.info("Successfully found medic: {} {} (ID: {}, license: {})",
                medic.getFirstName(), medic.getLastName(), id, medic.getLicenseNumber());
        mav.addObject("medic", medic);

        final PaginatedResult<Exam> paginatedExams = examService.findAllPaginated(null, currentRoleId, null, examPage, examSize, id);

        LOGGER.info("Retrieved {} exams for medic ID: {} (page {} of {}, total: {})",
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

        // Get prescriptions for this medic and current patient
        final PaginatedResult<Prescription> paginatedPrescriptions = prescriptionService.findAllPaginated(
                null, currentRoleId, null, prescriptionPage, prescriptionSize, id);

        LOGGER.info("Retrieved {} prescriptions for medic ID: {} and patient ID: {} (page {} of {}, total: {})",
                paginatedPrescriptions.getItems().size(), id, currentRoleId,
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

        LocalDateTime fromDate = showPastAppointments ? null : LocalDateTime.now();
        LocalDateTime toDate = showPastAppointments ? LocalDateTime.now() : null;
        boolean isDescending = showPastAppointments;

        LOGGER.info("Loading {} appointments for medic ID: {} with date filter from: {} to: {}",
                showPastAppointments ? "past" : "upcoming", id, fromDate, toDate);

        final PaginatedResult<Appointment> paginatedAppointments = appointmentService.findAll(
                id, currentRoleId, fromDate, toDate, isDescending, page, size);

        LOGGER.info("Retrieved {} appointments for medic ID: {}",
                paginatedAppointments.getItems().size(), id);

        mav.addObject("paginatedAppointments", paginatedAppointments);
        mav.addObject("appointments", paginatedAppointments.getItems());

        mav.addObject("currentPageAppointments", paginatedAppointments.getCurrentPage());
        mav.addObject("totalPagesAppointments", paginatedAppointments.getTotalPages());
        mav.addObject("totalItemsAppointments", paginatedAppointments.getTotalItems());
        mav.addObject("pageSizeAppointments", paginatedAppointments.getPageSize());
        mav.addObject("hasNextAppointments", paginatedAppointments.hasNext());
        mav.addObject("hasPreviousAppointments", paginatedAppointments.hasPrevious());

        return mav;
    }

}
