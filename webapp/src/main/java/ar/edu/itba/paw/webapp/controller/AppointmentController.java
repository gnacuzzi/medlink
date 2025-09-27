package ar.edu.itba.paw.webapp.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.ScheduleService;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.Schedule;
import ar.edu.itba.paw.model.exceptions.InvalidPathException;
import ar.edu.itba.paw.model.exceptions.MedicNotFoundException;
import ar.edu.itba.paw.model.exceptions.PatientNotFoundException;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import ar.edu.itba.paw.webapp.form.AppointmentForm;
import ar.edu.itba.paw.webapp.dto.TimeSlotDto;

@Controller
@RequestMapping("/appointments")
public class AppointmentController {

    private final static Logger LOGGER = LoggerFactory.getLogger(AppointmentController.class);

    private final AppointmentService appointmentService;
    private final MedicService medicService;
    private final PatientService patientService;
    private final ScheduleService scheduleService;

    @Autowired
    public AppointmentController(final AppointmentService appointmentService, final MedicService medicService,
            final PatientService patientService, final ScheduleService scheduleService) {
        this.appointmentService = appointmentService;
        this.medicService = medicService;
        this.patientService = patientService;
        this.scheduleService = scheduleService;
    }

    @GetMapping({ "", "/" })
    public ModelAndView getAppointments(
            @RequestParam(value = "medicId", required = false) final UUID medicId,
            @RequestParam(value = "patientId", required = false) final UUID patientId,
            @RequestParam(value = "page", defaultValue = "1") final int page,
            @RequestParam(value = "size", defaultValue = "10") final int size) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
        UUID roleId = pawUserDetails.getRoleId();
        boolean isPatient = pawUserDetails.isPatient();

        final ModelAndView mav = new ModelAndView(isPatient ? "patient-appointments" : "medic-appointments");
        
        // Set active navigation
        mav.addObject("activeNav", "appointments");

        try {
            PaginatedResult<Appointment> paginatedAppointments;

            if (isPatient) {
                paginatedAppointments = appointmentService.findAll(medicId, roleId, null, null, page, size);
            } else {
                paginatedAppointments = appointmentService.findAll(roleId, patientId, null, null, page, size);
            }

            mav.addObject("paginatedResult", paginatedAppointments);
            mav.addObject("appointments", paginatedAppointments.getItems());
            mav.addObject("currentPage", paginatedAppointments.getCurrentPage());
            mav.addObject("totalPages", paginatedAppointments.getTotalPages());
            mav.addObject("totalItems", paginatedAppointments.getTotalItems());
            mav.addObject("pageSize", paginatedAppointments.getPageSize());
            mav.addObject("hasNext", paginatedAppointments.hasNext());
            mav.addObject("hasPrevious", paginatedAppointments.hasPrevious());

            LOGGER.info("Retrieved {} appointments for {} ID: {} (page {}/{})",
                    paginatedAppointments.getItems().size(), isPatient ? "patient" : "medic", roleId, page,
                    paginatedAppointments.getTotalPages());
        } catch (Exception e) {
            mav.addObject("appointments", java.util.Collections.emptyList());
            LOGGER.error("Error retrieving appointments", e);
        }

        return mav;
    }

    @GetMapping("/{id:[0-9a-fA-F\\-]{36}}")
    public ModelAndView getAppointmentById(@PathVariable final UUID id) {
        final ModelAndView mav = new ModelAndView("appointment");
        final Appointment appointment = appointmentService.findById(id);
        mav.addObject("appointment", appointment);

        // Get user role for sidebar navigation
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
        boolean isPatient = pawUserDetails.isPatient();
        mav.addObject("isPatient", isPatient);

        LOGGER.info("Retrieved appointment with ID: {}", id);
        return mav;
    }

    @GetMapping("/create")
    public ModelAndView createGenericAppointmentForm(final AppointmentForm form) {
        final ModelAndView mav = new ModelAndView("create-generic-appointment-form");

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
        
        UUID roleId = pawUserDetails.getRoleId();
        boolean isPatient = pawUserDetails.isPatient();
        
        mav.addObject("isPatient", isPatient);
        mav.addObject("currentRoleId", roleId);
        
        // Si es paciente, cargar lista de médicos
        if (isPatient) {
            try {
                List<Medic> availableMedics = medicService.findAll(null, null, null);
                mav.addObject("availableMedics", availableMedics);
                LOGGER.info("Loaded {} medics for patient appointment creation", availableMedics.size());
            } catch (Exception e) {
                LOGGER.error("Error loading medics", e);
                mav.addObject("availableMedics", new ArrayList<>());
            }
        } else {
            // Si es médico, cargar lista de pacientes
            try {
                List<Patient> availablePatients = patientService.findAll(null, null, null, null);
                mav.addObject("availablePatients", availablePatients);
                LOGGER.info("Loaded {} patients for medic appointment creation", availablePatients.size());
            } catch (Exception e) {
                LOGGER.error("Error loading patients", e);
                mav.addObject("availablePatients", new ArrayList<>());
            }
        }
        
        if (form != null) {
            mav.addObject("appointmentForm", form);
        } else {
            mav.addObject("appointmentForm", new AppointmentForm());
        }

        return mav;
    }

    @PostMapping("/create")
    public ModelAndView createGenericAppointment(
            @Valid @ModelAttribute("appointmentForm") final AppointmentForm form, 
            final BindingResult errors,
            final RedirectAttributes redirectAttributes) {
        try {
            if (errors.hasErrors()) {
                return createGenericAppointmentForm(form);
            }

            final Appointment appointment = appointmentService.create(
                    form.getMedicId(),
                    form.getPatientId(),
                    form.getAppointmentAt(),
                    form.getReason());

            redirectAttributes.addFlashAttribute("successMessageCode", "appointment.create.success");
            LOGGER.info("Generic appointment created successfully: Medic {}, Patient {}", 
                form.getMedicId(), form.getPatientId());
            return new ModelAndView("redirect:/appointments/" + appointment.getId().toString());
        } catch (Exception e) {
            LOGGER.error("Error creating appointment", e);
            redirectAttributes.addFlashAttribute("error", "Error creating appointment: " + e.getMessage());
            return createGenericAppointmentForm(form);
        }
    }

    @GetMapping("/create/{otherRoleId}")
    public ModelAndView requestAppointmentForm(@PathVariable final UUID otherRoleId,
            final AppointmentForm form, final BindingResult errors) {
        final ModelAndView mav = new ModelAndView("create-appointment-form");

        if (otherRoleId == null) {
            throw new InvalidPathException("Medic ID and patient ID cannot be null");
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());

        UUID roleId = pawUserDetails.getRoleId();
        boolean isPatient = pawUserDetails.isPatient();

        UUID medicId = isPatient ? otherRoleId : roleId;
        UUID patientId = isPatient ? roleId : otherRoleId;

        Medic medic = medicService.findById(medicId);
        if (medic == null) {
            throw new MedicNotFoundException("Medic with ID " + medicId + " not found");
        }
        mav.addObject("medic", medic);

        Patient patient = patientService.findById(patientId);
        if (patient == null) {
            throw new PatientNotFoundException("Patient with ID " + patientId + " not found");
        }
        mav.addObject("patient", patient);

        if (form != null) {
            form.setMedicId(medicId);
            form.setPatientId(patientId);
            mav.addObject("appointmentForm", form);
        }

        mav.addObject("otherRoleId", otherRoleId);
        mav.addObject("isPatient", isPatient);
        mav.addObject("errors", errors);

        List<LocalDate> availableDates = getAvailableDates();
        mav.addObject("availableDates", 
            availableDates.stream()
                .map(this::toUtilDate)
                .toList()
        );
        mav.addObject("medicSchedules", getMedicSchedulesForDisplay(medicId));
        
        Map<String, List<TimeSlotDto>> allSlots = new LinkedHashMap<>();
        for (LocalDate date : availableDates) {
            String dateKey = date.toString(); // yyyy-MM-dd format
            List<TimeSlotDto> slots = generateAvailableSlots(medicId, date);
            allSlots.put(dateKey, slots);
        }
        mav.addObject("availableSlots", allSlots);

        return mav;
    }

    @PostMapping("/create/{otherRoleId}")
    public ModelAndView createAppointment(@PathVariable final UUID otherRoleId,
            @Valid @ModelAttribute("appointmentForm") final AppointmentForm form, final BindingResult errors,
            final RedirectAttributes redirectAttributes) {
        try {
            if (errors.hasErrors()) {
                return requestAppointmentForm(otherRoleId, form, errors);
            }

            final Appointment appointment = appointmentService.create(
                    form.getMedicId(),
                    form.getPatientId(),
                    form.getAppointmentAt(),
                    form.getReason());

            redirectAttributes.addFlashAttribute("successMessageCode", "appointment.create.success");
            LOGGER.info("Appointment created successfully for patient ID {}", form.getPatientId());
            return new ModelAndView("redirect:/appointments/" + appointment.getId().toString());
        } catch (Exception e) {
            LOGGER.error("Error creating appointment for patient ID {}: {}", form.getPatientId(), e.getMessage());
            
            final ModelAndView errorMav = requestAppointmentForm(otherRoleId, form, errors);
            errorMav.addObject("error", "Error creating appointment: " + e.getMessage());
            return errorMav;
        }
    }

    // Helper method to generate available time slots for a medic on a specific date
    private List<TimeSlotDto> generateAvailableSlots(UUID medicId, LocalDate date) {
        try {
            DayOfWeek weekday = date.getDayOfWeek();

            // Get medic's schedules for this weekday
            List<Schedule> schedules = scheduleService.getMedicSchedules(medicId);
            List<Schedule> daySchedules = schedules.stream()
                    .filter(s -> s.getWeekday() == weekday)
                    .toList();

            if (daySchedules.isEmpty()) {
                return new ArrayList<>(); // No schedules for this day
            }

            // Get existing appointments for this date
            List<Appointment> existingAppointments = appointmentService.getMedicAppointmentsByDate(medicId, date);

            // Get medic's appointment duration
            Medic medic = medicService.findById(medicId);
            if (medic == null || medic.getAppointmentDuration() == null) {
                return new ArrayList<>();
            }

            int durationMinutes = medic.getAppointmentDuration().toSecondOfDay() / 60;

            // Generate time slots efficiently - only in free time between appointments
            List<TimeSlotDto> slots = new ArrayList<>();

            for (Schedule schedule : daySchedules) {
                LocalTime scheduleStart = schedule.getStartTime();
                LocalTime scheduleEnd = schedule.getEndTime();
                
                // Convert existing appointments to time periods for this schedule
                List<TimePeriod> occupiedPeriods = new ArrayList<>();
                for (Appointment appointment : existingAppointments) {
                    LocalTime aptTime = appointment.getAppointmentAt().toLocalTime();
                    
                    // Only consider appointments within this schedule period
                    if (aptTime.isBefore(scheduleEnd) && aptTime.plusMinutes(60).isAfter(scheduleStart)) {
                        int appointmentDurationMinutes = appointment.getDuration() != null 
                            ? appointment.getDuration().toSecondOfDay() / 60 
                            : durationMinutes;
                        
                        LocalTime aptStart = aptTime.isBefore(scheduleStart) ? scheduleStart : aptTime;
                        LocalTime aptEnd = aptTime.plusMinutes(appointmentDurationMinutes);
                        aptEnd = aptEnd.isAfter(scheduleEnd) ? scheduleEnd : aptEnd;
                        
                        if (aptStart.isBefore(aptEnd)) {
                            occupiedPeriods.add(new TimePeriod(aptStart, aptEnd));
                        }
                    }
                }
                
                // Sort occupied periods by start time
                occupiedPeriods.sort((a, b) -> a.start.compareTo(b.start));
                
                // Generate slots in free periods
                LocalTime currentTime = scheduleStart;
                
                for (TimePeriod occupied : occupiedPeriods) {
                    // Generate slots before this occupied period
                    while (currentTime.plusMinutes(durationMinutes).compareTo(occupied.start) <= 0) {
                        LocalTime slotEnd = currentTime.plusMinutes(durationMinutes);
                        slots.add(new TimeSlotDto(currentTime, slotEnd, true, null));
                        currentTime = currentTime.plusMinutes(durationMinutes);
                    }
                    
                    // Skip to after the occupied period
                    currentTime = occupied.end.isAfter(currentTime) ? occupied.end : currentTime;
                }
                
                // Generate remaining slots after the last occupied period
                while (currentTime.plusMinutes(durationMinutes).compareTo(scheduleEnd) <= 0) {
                    LocalTime slotEnd = currentTime.plusMinutes(durationMinutes);
                    slots.add(new TimeSlotDto(currentTime, slotEnd, true, null));
                    currentTime = currentTime.plusMinutes(durationMinutes);
                }
            }

            return slots;

        } catch (Exception e) {
            LOGGER.error("Error generating available slots for medic {} on date {}: {}", medicId, date, e.getMessage());
            return new ArrayList<>();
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

    // Helper class to represent time periods for slot calculation
    private static class TimePeriod {
        public final LocalTime start;
        public final LocalTime end;
        
        public TimePeriod(LocalTime start, LocalTime end) {
            this.start = start;
            this.end = end;
        }
    }

}
