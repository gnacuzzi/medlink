package ar.edu.itba.paw.webapp.controller;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Schedule;
import ar.edu.itba.paw.model.exceptions.MedicNotFoundException;
import ar.edu.itba.paw.model.exceptions.PageNotFoundException;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import ar.edu.itba.paw.webapp.form.ScheduleForm;
import ar.edu.itba.paw.interfaces.ScheduleService;
import ar.edu.itba.paw.interfaces.MedicService;

@Controller
@RequestMapping("/schedules")
public class ScheduleController {

    private final ScheduleService scheduleService;
    private final MedicService medicService;
    private final MessageSource messageSource;
    private final static Logger LOGGER = LoggerFactory.getLogger(ScheduleController.class);

    @Autowired
    public ScheduleController(final ScheduleService scheduleService, final MedicService medicService, final MessageSource messageSource) {
        this.scheduleService = scheduleService;
        this.medicService = medicService;
        this.messageSource = messageSource;
    }

    @GetMapping({ "", "/" })
    public ModelAndView getSchedules() {
        final ModelAndView mav = new ModelAndView("schedules");

        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
            
            if (!pawUserDetails.isMedic()) {
                LOGGER.warn("Non-medic user {} attempted to access schedules page", pawUserDetails.getUsername());
                throw new PageNotFoundException();
            }

            UUID medicId = pawUserDetails.getRoleId();
            LOGGER.info("Retrieving schedules for medic ID: {}", medicId);

            if (medicId == null) {
                LOGGER.error("Medic ID is null for authenticated user: {}", pawUserDetails.getUsername());
                throw new MedicNotFoundException("Medic with ID " + medicId + " not found");
            }

            Medic medic = medicService.findById(medicId);

            if (medic == null) {
                LOGGER.error("Medic not found in database for ID: {}", medicId);
                throw new MedicNotFoundException("Medic with ID " + medicId + " not found");
            }

            List<Schedule> schedules = scheduleService.getMedicSchedules(medicId);
            LOGGER.info("Successfully retrieved {} schedules for medic ID: {}", schedules.size(), medicId);
            
            mav.addObject("schedules", schedules);
            mav.addObject("medic", medic);
            return mav;
        } catch (Exception e) {
            LOGGER.error("Error retrieving schedules: {}", e.getMessage(), e);
            String errorMessage = messageSource.getMessage("schedule.retrieve.error", 
                new Object[]{e.getMessage()}, LocaleContextHolder.getLocale());
            mav.addObject("error", errorMessage);
            mav.addObject("schedules", List.of());
            return mav;
        }
    }

        @GetMapping("/create")
    public ModelAndView requestScheduleForm(final ScheduleForm form) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        if (auth == null || !(auth.getPrincipal() instanceof PawUserDetails)) {
            LOGGER.warn("Unauthenticated access attempt to schedule creation form");
            return new ModelAndView("redirect:/login");
        }

        PawUserDetails userDetails = (PawUserDetails) auth.getPrincipal();
        
        if (!userDetails.isMedic()) {
            LOGGER.warn("Non-medic user {} attempted to access schedule creation form", userDetails.getUsername());
            return new ModelAndView("redirect:/403");
        }

        UUID medicId = userDetails.getRoleId();
        LOGGER.info("Loading schedule creation form for medic ID: {}", medicId);
        
        List<Schedule> schedules = scheduleService.getMedicSchedules(medicId);
        LOGGER.info("Loaded {} existing schedules for medic ID: {}", schedules.size(), medicId);

        ModelAndView mav = new ModelAndView("create-schedule-form");
        mav.addObject("schedules", schedules);
        
        return mav;
    }

    @PostMapping("/create")
    public ModelAndView createSchedule(@ModelAttribute("scheduleForm") final ScheduleForm form,
            final BindingResult errors,
            final RedirectAttributes redirectAttributes) {
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if(errors.hasErrors()){
            LOGGER.warn("Schedule creation form has validation errors: {}", errors.getAllErrors());
            return requestScheduleForm(form);
        }
        
        if (auth == null) {
            LOGGER.error("Authentication is null during schedule creation attempt");
            throw new PageNotFoundException();
        }
        
        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
        
        if (!pawUserDetails.isMedic()) {
            LOGGER.warn("Non-medic user {} attempted to create schedule", pawUserDetails.getUsername());
            throw new PageNotFoundException();
        }

        UUID medicId = pawUserDetails.getRoleId();
        if (medicId == null) {
            LOGGER.error("Medic ID is null for user {} during schedule creation", pawUserDetails.getUsername());
            throw new MedicNotFoundException("Medic with ID " + medicId + " not found");
        }

        LOGGER.info("Creating schedule for medic ID: {} with {} weekdays", medicId, 
                    form.getWeekdays() != null ? form.getWeekdays().size() : 0);

        try {
            if (form.getWeekdays() == null || form.getWeekdays().isEmpty()) {
                LOGGER.warn("No weekdays selected for schedule creation by medic ID: {}", medicId);
                errors.rejectValue("weekdays", "scheduleForm.weekday.required");
            }
            if (form.getStartTime() == null) {
                LOGGER.warn("Start time is null for schedule creation by medic ID: {}", medicId);
                errors.rejectValue("startTime", "scheduleForm.startTime.required");
            }
            if (form.getEndTime() == null) {
                LOGGER.warn("End time is null for schedule creation by medic ID: {}", medicId);
                errors.rejectValue("endTime", "scheduleForm.endTime.required");
            }
            
            if (form.getStartTime() != null && form.getEndTime() != null) {
                if (form.getStartTime().isAfter(form.getEndTime()) || form.getStartTime().equals(form.getEndTime())) {
                    LOGGER.warn("Invalid time range: start time {} is not before end time {} for medic ID: {}", 
                               form.getStartTime(), form.getEndTime(), medicId);
                    errors.rejectValue("endTime", "schedule.validation.end.after.start");
                }
                
                long durationMinutes = java.time.Duration.between(form.getStartTime(), form.getEndTime()).toMinutes();
                if (durationMinutes < 30) {
                    LOGGER.warn("Schedule duration too short: {} minutes for medic ID: {}", durationMinutes, medicId);
                    errors.rejectValue("endTime", "schedule.validation.min.duration");
                }
                
                if (form.getStartTime().getHour() < 6) {
                    LOGGER.warn("Start time {} is too early (before 6 AM) for medic ID: {}", form.getStartTime(), medicId);
                    errors.rejectValue("startTime", "schedule.validation.time.range");
                }
                if (form.getEndTime().getHour() > 22 || (form.getEndTime().getHour() == 22 && form.getEndTime().getMinute() > 0)) {
                    LOGGER.warn("End time {} is too late (after 10 PM) for medic ID: {}", form.getEndTime(), medicId);
                    errors.rejectValue("endTime", "schedule.validation.time.range");
                }
                
                long durationHours = java.time.Duration.between(form.getStartTime(), form.getEndTime()).toHours();
                if (durationHours > 12) {
                    LOGGER.warn("Schedule duration too long: {} hours for medic ID: {}", durationHours, medicId);
                    errors.rejectValue("endTime", "schedule.validation.max.duration");
                }
            }
            
            if (errors.hasErrors()) {
                LOGGER.warn("Schedule validation failed for medic ID: {} with {} errors", medicId, errors.getErrorCount());
                return requestScheduleForm(form);
            }
            
            String validationError = validateScheduleOverlaps(medicId, form);
            if (validationError != null) {
                LOGGER.warn("Schedule overlap detected for medic ID: {}", medicId);
                final ModelAndView mav = requestScheduleForm(form);
                String errorMessage = messageSource.getMessage(validationError, null, LocaleContextHolder.getLocale());
                mav.addObject("error", errorMessage);
                return mav;
            }
            
            // Create schedule for each selected weekday
            for (DayOfWeek day : form.getWeekdays()) {
                scheduleService.createSchedule(
                        medicId,
                        day,
                        form.getStartTime(),
                        form.getEndTime());
                LOGGER.info("Created schedule for medic ID: {} on {} from {} to {}", 
                           medicId, day, form.getStartTime(), form.getEndTime());
            }

            LOGGER.info("Successfully created {} schedules for medic ID: {}", form.getWeekdays().size(), medicId);
            String successMessage = messageSource.getMessage("schedule.create.success", null, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("success", successMessage);
            return new ModelAndView("redirect:create");
        } catch (Exception e) {
            final ModelAndView mav = requestScheduleForm(form);
            String errorMessage = messageSource.getMessage("schedule.create.error", 
                new Object[]{e.getMessage()}, LocaleContextHolder.getLocale());
            mav.addObject("error", errorMessage);
            LOGGER.error("Error creating schedule for medic ID {}: {}", medicId, e.getMessage(), e);
            return mav;
        }
    }

    @DeleteMapping("/{id}")
    public ModelAndView deleteSchedule(@PathVariable final UUID id,
            @RequestParam(value = "from", defaultValue = "schedules") final String from,
            final RedirectAttributes redirectAttributes) {
        
        LOGGER.info("Attempting to delete schedule with ID: {} from page: {}", id, from);
        
        try {
            scheduleService.deleteSchedule(id);
            LOGGER.info("Successfully deleted schedule with ID: {}", id);
            
            redirectAttributes.addFlashAttribute("successMessageCode", "schedule.delete.success");

            // Redirect based on the source page
            if ("create".equals(from)) {
                return new ModelAndView("redirect:create");
            } else {
                return new ModelAndView("redirect:");
            }
        } catch (Exception e) {
            LOGGER.error("Error deleting schedule with ID {}: {}", id, e.getMessage(), e);
            
            String errorMessage = messageSource.getMessage("schedule.delete.error", 
                new Object[]{e.getMessage()}, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("error", errorMessage);

            // Redirect based on the source page
            if ("create".equals(from)) {
                return new ModelAndView("redirect:create");
            } else {
                return new ModelAndView("redirect:");
            }
        }
    }

    private String validateScheduleOverlaps(UUID medicId, ScheduleForm form) {
        List<Schedule> existingSchedules = scheduleService.getMedicSchedules(medicId);
        
        for (DayOfWeek day : form.getWeekdays()) {
            for (Schedule existingSchedule : existingSchedules) {
                if (existingSchedule.getWeekday() == day) {
                    if (isTimeOverlap(form.getStartTime(), form.getEndTime(),
                                    existingSchedule.getStartTime(), existingSchedule.getEndTime())) {
                        return "schedule.validation.overlap";
                    }
                }
            }
        }
        
        return null; 
    }
    
    private boolean isTimeOverlap(java.time.LocalTime start1, java.time.LocalTime end1,
                                 java.time.LocalTime start2, java.time.LocalTime end2) {
        return start1.isBefore(end2) && start2.isBefore(end1);
    }
}
