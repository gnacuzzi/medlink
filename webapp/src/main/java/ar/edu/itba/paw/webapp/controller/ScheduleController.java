package ar.edu.itba.paw.webapp.controller;

import java.time.DayOfWeek;
import java.util.List;
import java.util.UUID;

import javax.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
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
import ar.edu.itba.paw.webapp.form.ScheduleForm;
import ar.edu.itba.paw.interfaces.ScheduleService;

@Controller
@RequestMapping("/schedules")
public class ScheduleController {

    private final ScheduleService scheduleService;
    private final MessageSource messageSource;
    private final static Logger LOGGER = LoggerFactory.getLogger(ScheduleController.class);

    @Autowired
    public ScheduleController(final ScheduleService scheduleService, final MessageSource messageSource) {
        this.scheduleService = scheduleService;
        this.messageSource = messageSource;
    }

    @GetMapping({ "", "/" })
    public ModelAndView getSchedules(
            @ModelAttribute("Medic") Medic currentMedic) {
        final ModelAndView mav = new ModelAndView("schedules");

        LOGGER.info("Retrieving schedules for medic ID: {}", currentMedic.getId());

        List<Schedule> schedules = scheduleService.getMedicSchedules(currentMedic.getId());
        LOGGER.info("Successfully retrieved {} schedules for medic ID: {}", schedules.size(), currentMedic.getId());

        mav.addObject("schedules", schedules);
        mav.addObject("medic", currentMedic);
        return mav;
    }

    @GetMapping("/create")
    public ModelAndView requestScheduleForm(final ScheduleForm form,
            @ModelAttribute("Medic") Medic currentMedic) {

        LOGGER.info("Loading schedule creation form for medic ID: {}", currentMedic.getId());

        List<Schedule> schedules = scheduleService.getMedicSchedules(currentMedic.getId());
        LOGGER.info("Loaded {} existing schedules for medic ID: {}", schedules.size(), currentMedic.getId());

        ModelAndView mav = new ModelAndView("create-schedule-form");
        mav.addObject("schedules", schedules);

        return mav;
    }

    @PostMapping("/create")
    public ModelAndView createSchedule(@Valid @ModelAttribute("scheduleForm") final ScheduleForm form,
            final BindingResult errors,
            final RedirectAttributes redirectAttributes,
            @ModelAttribute("Medic") Medic currentMedic) {

        if (errors.hasErrors()) {
            LOGGER.warn("Schedule creation form has validation errors: {}", errors.getAllErrors());
            return requestScheduleForm(form, currentMedic);
        }

        LOGGER.info("Creating schedule for medic ID: {} with {} weekdays", currentMedic.getId(),
                form.getWeekdays() != null ? form.getWeekdays().size() : 0);

        // Check for schedule overlaps with existing schedules
        String validationError = validateScheduleOverlaps(currentMedic.getId(), form);
        if (validationError != null) {
            LOGGER.warn("Schedule overlap detected for medic ID: {}", currentMedic.getId());
            final ModelAndView mav = requestScheduleForm(form, currentMedic);
            String errorMessage = messageSource.getMessage(validationError, null, LocaleContextHolder.getLocale());
            mav.addObject("error", errorMessage);
            return mav;
        }//todo: sacar esto es logica de negocios

        // Create schedule for each selected weekday
        for (DayOfWeek day : form.getWeekdays()) {
            scheduleService.createSchedule(
                    currentMedic.getId(),
                    day,
                    form.getStartTime(),
                    form.getEndTime());
            LOGGER.info("Created schedule for medic ID: {} on {} from {} to {}",
                    currentMedic.getId(), day, form.getStartTime(), form.getEndTime());
        }

        LOGGER.info("Successfully created {} schedules for medic ID: {}", form.getWeekdays().size(),
                currentMedic.getId());
        String successMessage = messageSource.getMessage("schedule.create.success", null,
                LocaleContextHolder.getLocale());
        redirectAttributes.addFlashAttribute("success", successMessage);
        return new ModelAndView("redirect:create");
    }

    @DeleteMapping("/{id}")
    public ModelAndView deleteSchedule(@PathVariable final UUID id,
            @RequestParam(value = "from", defaultValue = "schedules") final String from,
            final RedirectAttributes redirectAttributes) {

        LOGGER.info("Attempting to delete schedule with ID: {} from page: {}", id, from);

        scheduleService.deleteSchedule(id);
        LOGGER.info("Successfully deleted schedule with ID: {}", id);

        redirectAttributes.addFlashAttribute("successMessageCode", "schedule.delete.success");

        // Redirect based on the source page
        if ("create".equals(from)) {
            return new ModelAndView("redirect:create");
        } else {
            return new ModelAndView("redirect:/schedules");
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
    }//todo: esto es logica de negocio, deberia ir en services

    private boolean isTimeOverlap(java.time.LocalTime start1, java.time.LocalTime end1,
            java.time.LocalTime start2, java.time.LocalTime end2) {
        return start1.isBefore(end2) && start2.isBefore(end1);
    }
}
