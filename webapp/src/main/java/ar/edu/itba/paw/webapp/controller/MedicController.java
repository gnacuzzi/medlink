package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.exceptions.PageNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.UUID;

@Controller
@RequestMapping("/medics")
public class MedicController {

    private final static Logger LOGGER = LoggerFactory.getLogger(MedicController.class);
    private final MedicService medicService;
    private final AppointmentService appointmentService;

    @Autowired
    public MedicController(final MedicService medicService, final AppointmentService appointmentService) {
        this.medicService = medicService;
        this.appointmentService = appointmentService;
    }

    // GET /medics
    @GetMapping({ "", "/" })
    public ModelAndView getMedics(
            @RequestParam(value = "specialty", required = false) String specialty,
            @RequestParam(value = "licenseNumber", required = false) String licenseNumber,
            @RequestParam(value = "page", defaultValue = "1") final int page,
            @RequestParam(value = "size", defaultValue = "10") final int size) {

        final ModelAndView mav = new ModelAndView("medics");

        specialty = specialty != null ? specialty.trim() : null;
        licenseNumber = licenseNumber != null ? licenseNumber.trim() : null;

        try {
            PaginatedResult<Medic> paginatedMedics = medicService.findAllPaginated(null, specialty, licenseNumber, page,
                    size);

            if (licenseNumber != null && !licenseNumber.isEmpty() && paginatedMedics.getItems().isEmpty()) {
                mav.addObject("error", "Medic not found with license number: " + licenseNumber);
                LOGGER.error("No medic found with license number: {}", licenseNumber);
            }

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

            LOGGER.info("Retrieved {} medics with specialty '{}' and license number '{}' (page {}/{})",
                    paginatedMedics.getItems().size(), specialty, licenseNumber, page, paginatedMedics.getTotalPages());
        } catch (Exception e) {
            mav.addObject("medics", java.util.Collections.emptyList());
            LOGGER.error("Error retrieving paginated medics", e);
        }

        return mav;
    }

    @GetMapping("/{id}")
    public ModelAndView getMedicById(@PathVariable final UUID id) {
        final ModelAndView mav = new ModelAndView("medic");
        final Medic medic = medicService.findById(id);
        if (medic == null) {
            throw new PageNotFoundException();
        }
        mav.addObject("medic", medic);
        return mav;
    }

    @GetMapping("/{id}/appointments")
    public ModelAndView getMedicAppointments(@PathVariable final UUID id,
            @RequestParam(value = "page", defaultValue = "1") final int page,
            @RequestParam(value = "size", defaultValue = "10") final int size) {
        final ModelAndView mav = new ModelAndView("medic-appointments");

        try {
            PaginatedResult<Appointment> paginatedAppointments = appointmentService.findAll(id, null, null, null, page,
                    size);

            mav.addObject("appointments", paginatedAppointments.getItems());
            mav.addObject("currentPage", paginatedAppointments.getCurrentPage());
            mav.addObject("totalPages", paginatedAppointments.getTotalPages());
            mav.addObject("totalItems", paginatedAppointments.getTotalItems());
            mav.addObject("pageSize", paginatedAppointments.getPageSize());
            mav.addObject("hasNext", paginatedAppointments.hasNext());
            mav.addObject("hasPrevious", paginatedAppointments.hasPrevious());

            LOGGER.info("Retrieved {} appointments for medic ID: {} (page {}/{})",
                    paginatedAppointments.getItems().size(), id, page, paginatedAppointments.getTotalPages());
        } catch (Exception e) {
            mav.addObject("appointments", java.util.Collections.emptyList());
            LOGGER.error("Error retrieving appointments", e);
        }

        return mav;
    }
}
