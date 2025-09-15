package ar.edu.itba.paw.webapp.controller;

import java.util.List;
import java.util.UUID;

import javax.validation.Valid;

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
    private final static Logger LOGGER = LoggerFactory.getLogger(ScheduleController.class);

    @Autowired
    public ScheduleController(final ScheduleService scheduleService, final MedicService medicService) {
        this.scheduleService = scheduleService;
        this.medicService = medicService;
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
            mav.addObject("error", "Error retrieving schedules: " + e.getMessage());
            mav.addObject("schedules", List.of());
            return mav;
        }
    }

    @GetMapping("/create")
    public ModelAndView requestScheduleForm(final ScheduleForm form) {
        final ModelAndView mav = new ModelAndView("create-schedule-form");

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

            List<Schedule> schedules = scheduleService.getMedicSchedules(medicId);
            mav.addObject("schedules", schedules);
        } catch (Exception e) {
            mav.addObject("schedules", List.of());
        }

        mav.addObject("scheduleForm", form);
        return mav;
    }

    @PostMapping("/create")
    public ModelAndView createSchedule(@Valid @ModelAttribute("scheduleForm") final ScheduleForm form,
            final BindingResult errors,
            final RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        PawUserDetails pawUserDetails = ((PawUserDetails) auth.getPrincipal());
        if (!pawUserDetails.isMedic()) {
            throw new PageNotFoundException();
        }

        UUID medicId = pawUserDetails.getRoleId();
        if (medicId == null) {
            throw new MedicNotFoundException("Medic with ID " + medicId + " not found");
        }

        try {
            if (errors.hasErrors()) {
                final ModelAndView mav = new ModelAndView("create-schedule-form");
                mav.addObject("scheduleForm", form);
                mav.addObject("errors", errors);

                // Get existing schedules for preview
                List<Schedule> schedules = scheduleService.getMedicSchedules(medicId);
                mav.addObject("schedules", schedules);

                return mav;
            }

            scheduleService.createSchedule(
                    medicId,
                    form.getWeekday(),
                    form.getStartTime(),
                    form.getEndTime());

            redirectAttributes.addFlashAttribute("successMessageCode", "schedule.create.success");
            LOGGER.info("Schedule created successfully for medic ID {}", medicId.toString());
            return new ModelAndView("redirect:/schedules/create");
        } catch (Exception e) {
            final ModelAndView mav = new ModelAndView("create-schedule-form");
            mav.addObject("error", "Error creating schedule: " + e.getMessage());
            mav.addObject("scheduleForm", form);

            // Get existing schedules for preview
            try {
                List<Schedule> schedules = scheduleService.getMedicSchedules(medicId);
                mav.addObject("schedules", schedules);
            } catch (Exception ex) {
                mav.addObject("schedules", List.of());
            }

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
            LOGGER.info("Schedule deleted successfully for ID {}", id);

            // Redirect based on the source page
            if ("create".equals(from)) {
                return new ModelAndView("redirect:/schedules/create");
            } else {
                return new ModelAndView("redirect:/schedules");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting schedule: " + e.getMessage());
            LOGGER.error("Error deleting schedule for ID {}: {}", id, e.getMessage());

            // Redirect based on the source page
            if ("create".equals(from)) {
                return new ModelAndView("redirect:/schedules/create");
            } else {
                return new ModelAndView("redirect:/schedules");
            }
        }
    }
}
