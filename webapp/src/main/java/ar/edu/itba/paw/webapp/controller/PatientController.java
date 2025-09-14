package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;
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

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/patients")
public class PatientController {

    private final static Logger LOGGER = LoggerFactory.getLogger(PatientController.class);

    private final PatientService patientService;
    private final ExamService examService;
    private final AppointmentService appointmentService;

    @Autowired
    public PatientController(final PatientService patientService, final ExamService examService,
            final AppointmentService appointmentService) {
        this.patientService = patientService;
        this.examService = examService;
        this.appointmentService = appointmentService;
    }

    // GET /patients
    @GetMapping({ "", "/" })
    public ModelAndView getPatients(
            @RequestParam(value = "medicEmail", required = false) final String medicEmail,
            @RequestParam(value = "affiliateNumber", required = false) final String affiliateNumber,
            @RequestParam(value = "coverageName", required = false) final String coverageName,
            @RequestParam(value = "search", required = false) final String searchQuery,
            @RequestParam(value = "page", defaultValue = "1") final int page,
            @RequestParam(value = "size", defaultValue = "5") final int size) {

        final ModelAndView mav = new ModelAndView("patients");

        mav.addObject("name", "World");
        try {
            PaginatedResult<Patient> paginatedPatients;

            if (searchQuery != null && !searchQuery.trim().isEmpty()) {
                final List<Patient> allPatients = patientService.findAll(null, null, null, null);
                List<Patient> filteredPatients = allPatients.stream()
                        .filter(p -> p.getFirstName().toLowerCase().contains(searchQuery.toLowerCase()) ||
                                p.getLastName().toLowerCase().contains(searchQuery.toLowerCase()) ||
                                p.getEmail().toLowerCase().contains(searchQuery.toLowerCase()))
                        .collect(Collectors.toList());

                int totalItems = filteredPatients.size();
                int totalPages = (int) Math.ceil((double) totalItems / size);
                int startIndex = (page - 1) * size;
                int endIndex = Math.min(startIndex + size, totalItems);

                List<Patient> pageItems = totalItems > 0 && startIndex < totalItems
                        ? filteredPatients.subList(startIndex, endIndex)
                        : Collections.emptyList();

                paginatedPatients = new PaginatedResult<>(pageItems, totalItems, size, page, totalPages);
            } else {
                paginatedPatients = patientService.findAllPaginated(null, null, null, null, page, size);
            }

            mav.addObject("paginatedResult", paginatedPatients);
            mav.addObject("patients", paginatedPatients.getItems());
            mav.addObject("searchQuery", searchQuery);

            mav.addObject("currentPage", paginatedPatients.getCurrentPage());
            mav.addObject("totalPages", paginatedPatients.getTotalPages());
            mav.addObject("totalItems", paginatedPatients.getTotalItems());
            mav.addObject("pageSize", paginatedPatients.getPageSize());
            mav.addObject("hasNext", paginatedPatients.hasNext());
            mav.addObject("hasPrevious", paginatedPatients.hasPrevious());

        } catch (Exception e) {
            mav.addObject("patients", Collections.emptyList());
        }

        return mav;
    }

    // GET /patients/{id}
    @GetMapping("/{id}")
    public ModelAndView getPatientById(@PathVariable final UUID id,
            @RequestParam(value = "page", defaultValue = "1") final int page,
            @RequestParam(value = "size", defaultValue = "5") final int size) {
        final ModelAndView mav = new ModelAndView("patient");
        final Patient patient = patientService.findById(id);
        if (patient == null) {
            throw new PageNotFoundException();
        }

        mav.addObject("patient", patient);

        try {
            final PaginatedResult<Exam> paginatedExams = examService.findAllPaginated(null, id, null, page, size);

            mav.addObject("paginatedExams", paginatedExams);
            mav.addObject("exams", paginatedExams.getItems());

            mav.addObject("currentPage", paginatedExams.getCurrentPage());
            mav.addObject("totalPages", paginatedExams.getTotalPages());
            mav.addObject("totalItems", paginatedExams.getTotalItems());
            mav.addObject("pageSize", paginatedExams.getPageSize());
            mav.addObject("hasNext", paginatedExams.hasNext());
            mav.addObject("hasPrevious", paginatedExams.hasPrevious());

        } catch (Exception e) {
            mav.addObject("error", "Error retrieving exams: " + e.getMessage());
            mav.addObject("exams", List.of());
        }

        return mav;
    }

    @GetMapping("/{id}/appointments")
    public ModelAndView getPatientAppointments(@PathVariable final UUID id,
            @RequestParam(value = "page", defaultValue = "1") final int page,
            @RequestParam(value = "size", defaultValue = "10") final int size) {
        final ModelAndView mav = new ModelAndView("patient-appointments");

        try {
            PaginatedResult<Appointment> paginatedAppointments = appointmentService.findAll(null, id, null, null, page,
                    size);

            mav.addObject("appointments", paginatedAppointments.getItems());
            mav.addObject("currentPage", paginatedAppointments.getCurrentPage());
            mav.addObject("totalPages", paginatedAppointments.getTotalPages());
            mav.addObject("totalItems", paginatedAppointments.getTotalItems());
            mav.addObject("pageSize", paginatedAppointments.getPageSize());
            mav.addObject("hasNext", paginatedAppointments.hasNext());
            mav.addObject("hasPrevious", paginatedAppointments.hasPrevious());

            LOGGER.info("Retrieved {} appointments for patient ID: {} (page {}/{})",
                    paginatedAppointments.getItems().size(), id, page, paginatedAppointments.getTotalPages());
        } catch (Exception e) {
            mav.addObject("appointments", java.util.Collections.emptyList());
            LOGGER.error("Error retrieving appointments", e);
        }

        return mav;
    }

}
