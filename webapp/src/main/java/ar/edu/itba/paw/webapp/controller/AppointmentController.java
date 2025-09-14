package ar.edu.itba.paw.webapp.controller;

import java.time.LocalDateTime;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.model.Appointment;

@Controller
@RequestMapping("/appointments")
public class AppointmentController {

    private final static Logger LOGGER = LoggerFactory.getLogger(AppointmentController.class);

    private final AppointmentService appointmentService;

    @Autowired
    public AppointmentController(final AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping("/{id}")
    public ModelAndView getAppointmentById(@PathVariable final UUID id) {
        final ModelAndView mav = new ModelAndView("appointment");
        final Appointment appointment = appointmentService.findById(id);
        mav.addObject("appointment", appointment);
        LOGGER.info("Retrieved appointment with ID: {}", id);
        return mav;
    }

}
