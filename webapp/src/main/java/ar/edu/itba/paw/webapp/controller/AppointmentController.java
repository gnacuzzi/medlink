package ar.edu.itba.paw.webapp.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import javax.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.ScheduleService;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.Schedule;
import ar.edu.itba.paw.model.User;
import ar.edu.itba.paw.model.exceptions.InvalidPathException;
import ar.edu.itba.paw.model.exceptions.MedicNotFoundException;
import ar.edu.itba.paw.model.exceptions.PatientNotFoundException;
import ar.edu.itba.paw.model.TimeSlotDto;
import ar.edu.itba.paw.webapp.form.AppointmentForm;

@Controller
@RequestMapping("/appointments")
public class AppointmentController {

    private final static Logger LOGGER = LoggerFactory.getLogger(AppointmentController.class);

    private final AppointmentService appointmentService;
    private final MedicService medicService;
    private final PatientService patientService;
    private final ScheduleService scheduleService;
    private final ExamService examService;

    @Autowired
    public AppointmentController(final AppointmentService appointmentService, final MedicService medicService,
            final PatientService patientService, final ScheduleService scheduleService, final ExamService examService) {
        this.appointmentService = appointmentService;
        this.medicService = medicService;
        this.patientService = patientService;
        this.scheduleService = scheduleService;
        this.examService = examService;
    }

    @GetMapping({ "", "/" })
    public ModelAndView getAppointments(
            @RequestParam(value = "page", defaultValue = "1") final int page,
            @RequestParam(value = "size", defaultValue = "10") final int size,
            @RequestParam(value = "past", defaultValue = "false") final boolean past,
            // current session user info from GlobalModel
            @ModelAttribute("isPatient") final Boolean isPatient,
            @ModelAttribute("RoleId") final UUID roleId,
            @ModelAttribute("Patient") final Patient currentPatient,
            @ModelAttribute("Medic") final Medic currentMedic) {

        LOGGER.info("Appointments list request - page: {}, size: {}, past: {}, userRole: {}, roleId: {}",
                page, size, past, Boolean.TRUE.equals(isPatient) ? "patient" : "medic", roleId);

        // Derive medicId / patientId from GlobalModel attributes. No request params
        // used here.
        final UUID medicId = Boolean.TRUE.equals(isPatient) ? null : roleId;
        final UUID patientId = Boolean.TRUE.equals(isPatient) ? roleId : null;

        return getAppointmentsInternal(medicId, patientId, page, size, past, isPatient, roleId);
    }

    private ModelAndView getAppointmentsInternal(
            final UUID medicId,
            final UUID patientId,
            final int page,
            final int size,
            final boolean isPast,
            final Boolean isPatient,
            final UUID roleId) {

        try {
            LOGGER.info("Appointments request - role: {} (ID: {}), requesting {} appointments",
                    isPatient ? "patient" : "medic", roleId, isPast ? "past" : "upcoming");

            String viewName = isPatient ? "patient-appointments" : "medic-appointments";

            final ModelAndView mav = new ModelAndView(viewName);

            // Set active navigation
            mav.addObject("activeNav", "appointments");

            // Add past flag to the model for JSP logic
            mav.addObject("isPast", isPast);

            // Configure date filters based on appointment type
            LocalDateTime fromDate = isPast ? null : LocalDateTime.now();
            LocalDateTime toDate = isPast ? LocalDateTime.now() : null;
            boolean isDescending = isPast;

            LOGGER.info("Querying appointments with date filter - from: {}, to: {}, descending: {}",
                    fromDate, toDate, isDescending);

            PaginatedResult<Appointment> paginatedAppointments;

            if (isPatient) {
                paginatedAppointments = appointmentService.findAll(medicId, roleId, fromDate, toDate, isDescending,
                        page, size);
                LOGGER.info("Patient {} requesting appointments with medicId filter: {}", roleId, medicId);
            } else {
                paginatedAppointments = appointmentService.findAll(roleId, patientId, fromDate, toDate, isDescending,
                        page, size);
                LOGGER.info("Medic {} requesting appointments with patientId filter: {}", roleId, patientId);
            }

            mav.addObject("paginatedResult", paginatedAppointments);
            mav.addObject("appointments", paginatedAppointments.getItems());
            mav.addObject("currentPage", paginatedAppointments.getCurrentPage());
            mav.addObject("totalPages", paginatedAppointments.getTotalPages());
            mav.addObject("totalItems", paginatedAppointments.getTotalItems());
            mav.addObject("pageSize", paginatedAppointments.getPageSize());
            mav.addObject("hasNext", paginatedAppointments.hasNext());
            mav.addObject("hasPrevious", paginatedAppointments.hasPrevious());

            String appointmentType = isPast ? "past appointments" : "upcoming appointments";
            LOGGER.info("Successfully retrieved {} {} for {} {} (page {} of {}, total: {})",
                    paginatedAppointments.getItems().size(), appointmentType,
                    isPatient ? "patient" : "medic", roleId,
                    paginatedAppointments.getCurrentPage(), paginatedAppointments.getTotalPages(),
                    paginatedAppointments.getTotalItems());

            return mav;
        } catch (Exception e) {
            LOGGER.error("Error retrieving appointments - medicId: {}, patientId: {}, page: {}, past: {}: {}",
                    medicId, patientId, page, isPast, e.getMessage(), e);

            final ModelAndView mav = new ModelAndView("appointments");
            mav.addObject("error", "Error retrieving appointments");
            mav.addObject("appointments", java.util.Collections.emptyList());
            return mav;
        }
    }

    @GetMapping("/{id:[0-9a-fA-F\\-]{36}}")
    public ModelAndView getAppointmentById(@PathVariable final UUID id,
            // current session user info from GlobalModel
            @ModelAttribute("isPatient") final Boolean isPatient,
            @ModelAttribute("User") final Optional<User> user) {
        LOGGER.info("Appointment detail request for ID: {}", id);

        try {
            final Appointment appointment = appointmentService.findById(id);

            if (appointment == null) {
                LOGGER.warn("Appointment not found for ID: {}", id);
                return new ModelAndView("redirect:/appointments");
            }

            LOGGER.info("Successfully retrieved appointment {} - patient: {} {}, medic: {} {}, date: {}",
                    id,
                    appointment.getPatient().getFirstName(), appointment.getPatient().getLastName(),
                    appointment.getMedic().getFirstName(), appointment.getMedic().getLastName(),
                    appointment.getAppointmentAt());

            // Get exams associated with this appointment
            final List<Exam> appointmentExams = examService.findAll(id, null, null);
            LOGGER.info("Found {} exams associated with appointment {}", appointmentExams.size(), id);

            final ModelAndView mav = new ModelAndView("appointment");
            mav.addObject("appointment", appointment);
            mav.addObject("appointmentExams", appointmentExams);
            mav.addObject("isPatient", isPatient);

            return mav;
        } catch (Exception e) {
            LOGGER.error("Error retrieving appointment with ID {}: {}", id, e.getMessage(), e);
            return new ModelAndView("redirect:/appointments");
        }
    }

    @GetMapping("/create")
    public ModelAndView selectAppointmentUser(
            @RequestParam(value = "page", defaultValue = "1") final int page,
            @RequestParam(value = "size", defaultValue = "10") final int size,
            @RequestParam(value = "showAll", defaultValue = "false") final boolean showAll,
            // Patient filters
            @RequestParam(value = "affiliateNumber", required = false) final String affiliateNumber,
            @RequestParam(value = "idNumber", required = false) final String idNumber,
            @RequestParam(value = "coverageName", required = false) final String coverageName,
            // Medic filters
            @RequestParam(value = "specialty", required = false) final String specialty,
            @RequestParam(value = "licenseNumber", required = false) final String licenseNumber,
            // current session user info from GlobalModel
            @ModelAttribute("isPatient") final Boolean isPatient,
            @ModelAttribute("RoleId") final UUID roleId,
            @ModelAttribute("Patient") final Patient currentPatient,
            @ModelAttribute("Medic") final Medic currentMedic) {

        LOGGER.info(
                "User selection for appointment creation - page: {}, size: {}, showAll: {}, filters: affiliate={}, id={}, coverage={}, specialty={}, license={}",
                page, size, showAll, affiliateNumber, idNumber, coverageName, specialty, licenseNumber);

        try {
            final ModelAndView mav = new ModelAndView("create-appointment-user");

            LOGGER.info("Appointment creation user selection - user: {}, role: {} (ID: {}), showAll: {}",
                    isPatient ? "patient" : "medic", roleId, showAll);

            mav.addObject("isPatient", isPatient);
            mav.addObject("currentRoleId", roleId);
            mav.addObject("showAll", showAll);

            if (isPatient) {
                // Patient selecting medics
                LOGGER.info("Patient selecting medics with filters - specialty: {}, license: {}",
                        specialty, licenseNumber);

                PaginatedResult<Medic> paginatedMedics;
                if (showAll) {
                    paginatedMedics = medicService.findAllPaginated(null, specialty, licenseNumber, page, size);
                    LOGGER.info("Loading all available medics for patient {}", roleId);
                } else {
                    paginatedMedics = appointmentService.findMedicsByPatient(roleId, specialty, licenseNumber, page,
                            size);
                    LOGGER.info("Loading associated medics for patient {}", roleId);
                }

                mav.addObject("paginatedResult", paginatedMedics);
                mav.addObject("medics", paginatedMedics.getItems());
                mav.addObject("specialty", specialty);
                mav.addObject("licenseNumber", licenseNumber);

                LOGGER.info("Loaded {} medics for patient {} appointment selection (page {} of {}, total: {})",
                        paginatedMedics.getItems().size(), roleId, paginatedMedics.getCurrentPage(),
                        paginatedMedics.getTotalPages(), paginatedMedics.getTotalItems());
            } else {
                // Medic selecting patients
                LOGGER.info("Medic {} selecting patients with filters - affiliate: {}, id: {}, coverage: {}",
                        roleId, affiliateNumber, idNumber, coverageName);

                PaginatedResult<Patient> paginatedPatients;
                if (showAll) {
                    paginatedPatients = patientService.findAllPaginated(
                            affiliateNumber, idNumber, coverageName, null, page, size);
                    LOGGER.info("Loading all available patients for medic {}", roleId);
                } else {
                    paginatedPatients = appointmentService.findPatientsByMedic(
                            roleId, affiliateNumber, idNumber, coverageName, null, page, size);
                    LOGGER.info("Loading associated patients for medic {}", roleId);
                }

                mav.addObject("paginatedResult", paginatedPatients);
                mav.addObject("patients", paginatedPatients.getItems());
                mav.addObject("affiliateNumber", affiliateNumber);
                mav.addObject("idNumber", idNumber);
                mav.addObject("coverageName", coverageName);

                LOGGER.info("Loaded {} patients for medic {} appointment selection (page {} of {}, total: {})",
                        paginatedPatients.getItems().size(), roleId, paginatedPatients.getCurrentPage(),
                        paginatedPatients.getTotalPages(), paginatedPatients.getTotalItems());
            }

            return mav;
        } catch (Exception e) {
            LOGGER.error("Error loading users for appointment selection - page: {}, showAll: {}: {}",
                    page, showAll, e.getMessage(), e);

            final ModelAndView mav = new ModelAndView("create-appointment-user");
            mav.addObject("error", "Error loading users for selection");
            return mav;
        }
    }

    @GetMapping("/create/{otherRoleId}")
    public ModelAndView requestAppointmentForm(@PathVariable final UUID otherRoleId,
            final AppointmentForm form, final BindingResult errors,
            @ModelAttribute("isPatient") final Boolean isPatient,
            @ModelAttribute("User") final Optional<User> user,
            @ModelAttribute("RoleId") final UUID roleId,
            @ModelAttribute("Patient") final Patient currentPatient,
            @ModelAttribute("Medic") final Medic currentMedic) {
        final ModelAndView mav = new ModelAndView("create-appointment-form");

        if (otherRoleId == null) {
            throw new InvalidPathException("Medic ID and patient ID cannot be null");
        }

        final boolean patientFlag = Boolean.TRUE.equals(isPatient);

        Patient patient = null;
        Medic medic = null;

        if (patientFlag) {
            patient = currentPatient;
            medic = medicService.findById(otherRoleId);
            if (medic == null) {
                throw new MedicNotFoundException("Medic with ID " + otherRoleId + " not found");
            }
        } else {
            medic = currentMedic;
            patient = patientService.findById(otherRoleId);
            if (patient == null) {
                throw new PatientNotFoundException("Patient with ID " + otherRoleId + " not found");
            }
        }

        mav.addObject("medic", medic);
        mav.addObject("patient", patient);

        if (form != null) {
            form.setMedicId(medic.getId());
            form.setPatientId(patient.getId());
            mav.addObject("appointmentForm", form);
        }

        mav.addObject("otherRoleId", otherRoleId);
        mav.addObject("isPatient", patientFlag);
        mav.addObject("errors", errors);

        List<LocalDate> availableDates = getAvailableDates();
        mav.addObject("availableDates",
                availableDates.stream()
                        .map(this::toUtilDate)
                        .toList());
        mav.addObject("medicSchedules", getMedicSchedulesForDisplay(medic.getId()));

        // Generate available slots using the service for each date
        Map<String, List<TimeSlotDto>> allSlots = new LinkedHashMap<>();
        for (LocalDate date : availableDates) {
            String dateKey = date.toString(); // yyyy-MM-dd format
            List<TimeSlotDto> slots = appointmentService.getTimeSlotsAvailableByDate(medic.getId(), patient.getId(),
                    date);
            allSlots.put(dateKey, slots);
        }
        mav.addObject("availableSlots", allSlots);

        return mav;
    }

    @PostMapping("/create/{otherRoleId}")
    public ModelAndView createAppointment(@PathVariable final UUID otherRoleId,
            @Valid @ModelAttribute("appointmentForm") final AppointmentForm form, final BindingResult errors,
            final RedirectAttributes redirectAttributes) {

        LOGGER.info("Appointment creation request - otherRoleId: {}, appointmentAt: {}, reason: '{}'",
                otherRoleId, form.getAppointmentAt(), form.getReason());

        try {
            if (errors.hasErrors()) {
                LOGGER.warn("Appointment creation failed due to validation errors - otherRoleId: {}, errors: {}",
                        otherRoleId, errors.getFieldErrors().size());
                return requestAppointmentForm(otherRoleId, form, errors, null, Optional.empty(), null, null, null);
            }

            LOGGER.info("Creating appointment - medicId: {}, patientId: {}, datetime: {}",
                    form.getMedicId(), form.getPatientId(), form.getAppointmentAt());

            final Appointment appointment = appointmentService.create(
                    form.getMedicId(),
                    form.getPatientId(),
                    form.getAppointmentAt(),
                    form.getReason());

            LOGGER.info("Appointment created successfully - ID: {}, medic: {}, patient: {}, datetime: {}",
                    appointment.getId(), form.getMedicId(), form.getPatientId(), form.getAppointmentAt());

            redirectAttributes.addFlashAttribute("successMessageCode", "appointment.create.success");
            return new ModelAndView("redirect:/appointments/" + appointment.getId().toString());
        } catch (Exception e) {
            LOGGER.error("Error creating appointment - medicId: {}, patientId: {}, datetime: {}: {}",
                    form.getMedicId(), form.getPatientId(), form.getAppointmentAt(), e.getMessage(), e);

            final ModelAndView errorMav = requestAppointmentForm(otherRoleId, form, errors, null, Optional.empty(),
                    null, null, null);
            errorMav.addObject("error", "Error creating appointment: " + e.getMessage());
            return errorMav;
        }
    }

    // Helper method to get medic's schedules for display
    private List<Schedule> getMedicSchedulesForDisplay(UUID medicId) {
        try {
            return scheduleService.getMedicSchedules(medicId);
        } catch (Exception e) {
            LOGGER.error("Error getting medic schedules for display: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    // Helper method to get available dates (next 30 days)
    private List<LocalDate> getAvailableDates() {
        List<LocalDate> dates = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (int i = 0; i < 30; i++) {
            dates.add(today.plusDays(i));
        }

        return dates;
    }

    private Date toUtilDate(LocalDate d) {
        return Date.from(d.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    @PostMapping("/{id:[0-9a-fA-F\\-]{36}}/cancel")
    public ModelAndView cancelAppointment(@PathVariable final UUID id,
            final RedirectAttributes redirectAttributes,
            // current session user info from GlobalModel
            @ModelAttribute("isPatient") final Boolean isPatient,
            @ModelAttribute("RoleId") final UUID roleId) {
        LOGGER.info("Appointment cancellation request for ID: {}", id);

        try {
            if (roleId == null) {
                LOGGER.error("User role ID is null when cancelling appointment");
                redirectAttributes.addFlashAttribute("error", "User role not found. Please log in again.");
                return new ModelAndView("redirect:/appointments");
            }

            Appointment appointment = appointmentService.findById(id);
            if (appointment == null) {
                LOGGER.warn("Appointment not found for cancellation - ID: {}", id);
                redirectAttributes.addFlashAttribute("error", "Appointment not found.");
                return new ModelAndView("redirect:/appointments");
            }

            // Check if user can cancel this appointment
            if (!appointmentService.canUserCancelAppointment(id, roleId, Boolean.TRUE.equals(isPatient))) {
                LOGGER.warn("User {} does not have permission to cancel appointment {}", roleId, id);
                redirectAttributes.addFlashAttribute("error", "You don't have permission to cancel this appointment.");
                return new ModelAndView("redirect:/appointments");
            }

            appointmentService.delete(id);
            LOGGER.info("Appointment cancelled successfully - ID: {}", id);

            redirectAttributes.addFlashAttribute("successMessageCode", "appointment.cancel.success");
            return new ModelAndView("redirect:/appointments");

        } catch (Exception e) {
            LOGGER.error("Error cancelling appointment with ID {}: {}", id, e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "Error cancelling appointment: " + e.getMessage());
            return new ModelAndView("redirect:/appointments");
        }
    }

}
