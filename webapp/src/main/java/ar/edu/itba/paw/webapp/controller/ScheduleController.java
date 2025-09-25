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
                throw new PageNotFoundException();
            }

            UUID medicId = pawUserDetails.getRoleId();

            if (medicId == null) {
                throw new MedicNotFoundException("Medic with ID " + medicId + " not found");
            }

            Medic medic = medicService.findById(medicId);

            if (medic == null) {
                throw new MedicNotFoundException("Medic with ID " + medicId + " not found");
            }

            List<Schedule> schedules = scheduleService.getMedicSchedules(medicId);
            mav.addObject("schedules", schedules);
            mav.addObject("medic", medic);
            return mav;
        } catch (Exception e) {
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
            return new ModelAndView("redirect:/login");
        }

        PawUserDetails userDetails = (PawUserDetails) auth.getPrincipal();
        
        if (!userDetails.isMedic()) {
            return new ModelAndView("redirect:/403");
        }

        UUID medicId = userDetails.getRoleId();
        List<Schedule> schedules = scheduleService.getMedicSchedules(medicId);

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
            return requestScheduleForm(form);
        }
        
        if (auth == null) {
            throw new PageNotFoundException();
        }
        
        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
        
        if (!pawUserDetails.isMedic()) {
            throw new PageNotFoundException();
        }

        UUID medicId = pawUserDetails.getRoleId();
        if (medicId == null) {
            throw new MedicNotFoundException("Medic with ID " + medicId + " not found");
        }

        try {
            if (form.getWeekdays() == null || form.getWeekdays().isEmpty()) {
                errors.rejectValue("weekdays", "scheduleForm.weekday.required");
            }
            if (form.getStartTime() == null) {
                errors.rejectValue("startTime", "scheduleForm.startTime.required");
            }
            if (form.getEndTime() == null) {
                errors.rejectValue("endTime", "scheduleForm.endTime.required");
            }
            
            if (form.getStartTime() != null && form.getEndTime() != null) {
                if (form.getStartTime().isAfter(form.getEndTime()) || form.getStartTime().equals(form.getEndTime())) {
                    errors.rejectValue("endTime", "schedule.validation.end.after.start");
                }
                
                long durationMinutes = java.time.Duration.between(form.getStartTime(), form.getEndTime()).toMinutes();
                if (durationMinutes < 30) {
                    errors.rejectValue("endTime", "schedule.validation.min.duration");
                }
                
                if (form.getStartTime().getHour() < 6) {
                    errors.rejectValue("startTime", "schedule.validation.time.range");
                }
                if (form.getEndTime().getHour() > 22 || (form.getEndTime().getHour() == 22 && form.getEndTime().getMinute() > 0)) {
                    errors.rejectValue("endTime", "schedule.validation.time.range");
                }
                
                long durationHours = java.time.Duration.between(form.getStartTime(), form.getEndTime()).toHours();
                if (durationHours > 12) {
                    errors.rejectValue("endTime", "schedule.validation.max.duration");
                }
            }
            
            if (errors.hasErrors()) {
                return requestScheduleForm(form);
            }
            
            String validationError = validateScheduleOverlaps(medicId, form);
            if (validationError != null) {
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
            }

            String successMessage = messageSource.getMessage("schedule.create.success", null, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("success", successMessage);
            return new ModelAndView("redirect:/schedules/create");
        } catch (Exception e) {
            final ModelAndView mav = requestScheduleForm(form);
            String errorMessage = messageSource.getMessage("schedule.create.error", 
                new Object[]{e.getMessage()}, LocaleContextHolder.getLocale());
            mav.addObject("error", errorMessage);
            LOGGER.error("Error creating schedule for medic ID {}: {}", medicId.toString(), e.getMessage());
            return mav;
        }
    }

    @DeleteMapping("/{id}")
    public ModelAndView deleteSchedule(@PathVariable final UUID id,
            @RequestParam(value = "from", defaultValue = "schedules") final String from,
            final RedirectAttributes redirectAttributes) {
        try {
            scheduleService.deleteSchedule(id);
            redirectAttributes.addFlashAttribute("successMessageCode", "schedule.delete.success");

            // Redirect based on the source page
            if ("create".equals(from)) {
                return new ModelAndView("redirect:/schedules/create");
            } else {
                return new ModelAndView("redirect:/schedules");
            }
        } catch (Exception e) {
            String errorMessage = messageSource.getMessage("schedule.delete.error", 
                new Object[]{e.getMessage()}, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("error", errorMessage);
            LOGGER.error("Error deleting schedule for ID {}: {}", id, e.getMessage());

            // Redirect based on the source page
            if ("create".equals(from)) {
                return new ModelAndView("redirect:/schedules/create");
            } else {
                return new ModelAndView("redirect:/schedules");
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
