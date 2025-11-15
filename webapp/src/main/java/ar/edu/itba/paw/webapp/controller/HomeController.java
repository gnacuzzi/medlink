package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.model.*;
import ar.edu.itba.paw.model.exceptions.PageNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Collections;
import java.util.UUID;

@Controller
@RequestMapping("/")
public class HomeController {

    private final static Logger LOGGER = LoggerFactory.getLogger(HomeController.class);
    private final ExamService examService;

    private final AppointmentService appointmentService;

    @Autowired
    public HomeController(final ExamService examService,
            final AppointmentService appointmentService) {
        this.examService = examService;
        this.appointmentService = appointmentService;
    }

    @GetMapping({ "", "/" })
    public ModelAndView index(
            @ModelAttribute("isPatient") Boolean isPatient,
            @ModelAttribute("isMedic") Boolean isMedic,
            @ModelAttribute("Patient") Patient currentPatient,
            @ModelAttribute("Medic") Medic currentMedic) {
        
        LOGGER.info("Loading home page");
        
        final ModelAndView mav = new ModelAndView("index");

        // Set active navigation based on current page
        mav.addObject("activeNav", "home");

        if (Boolean.TRUE.equals(isMedic)) {
            final UUID currentMedicId = currentMedic.getId();
            
            LOGGER.info("Loading medic dashboard for {} (ID: {})", currentMedic.getFirstName(), currentMedicId);

            // Count unique patients for this medic using the service method
            long doctorPatientsCount = appointmentService.countUniquePatientsByMedic(currentMedicId);
            
            LOGGER.info("Medic {} has {} unique patients", currentMedicId, doctorPatientsCount);
            mav.addObject("doctorPatientsCount", doctorPatientsCount);

            // Get first 5 pending exams
            List<Exam> pendingExams = examService.findPendingObservationsExamsByMedic(currentMedicId, 1, 5).getItems();
            long totalPendingExams = examService.countPendingObservationsExamsByMedic(currentMedicId);

            LOGGER.info("Found {} pending exams for medic {} (showing 3)", totalPendingExams, currentMedicId);
            
            mav.addObject("pendingExams", pendingExams);
            mav.addObject("pendingExamsCount", totalPendingExams);

            // Get first 5 pending appointments
            LocalDateTime now = LocalDateTime.now();
            PaginatedResult<Appointment> pendingAppointmentsResult = appointmentService.findAll(currentMedicId,
                    null, now, null, false, 1, 3);
            
            LOGGER.info("Found {} pending appointments for medic {} (showing 3)", 
                       pendingAppointmentsResult.getTotalItems(), currentMedicId);
            
            mav.addObject("pendingAppointments", pendingAppointmentsResult.getItems());
            mav.addObject("pendingAppointmentsCount", pendingAppointmentsResult.getTotalItems());

        } else if (Boolean.TRUE.equals(isPatient)) {
            final UUID currentPatientId = currentPatient.getId();

            LOGGER.info("Patient authenticated: ID={}, User ID={}", currentPatientId,
                    currentPatient.getUser().getId());

            // Count unique medics for this patient using the service method
            long patientMedicsCount = appointmentService.countUniqueMedicsByPatient(currentPatientId);
            mav.addObject("patientMedicsCount", patientMedicsCount);

            LOGGER.info("Patient medics count: {}", patientMedicsCount);

            // Get first 3 pending exams for this patient
            PaginatedResult<Exam> pendingPatientExamsResult = examService.findPendingExamsByPatient(currentPatientId, 1, 3);
            List<Exam> pendingPatientExams = pendingPatientExamsResult.getItems();
            long totalPendingPatientExams = pendingPatientExamsResult.getTotalItems();

            LOGGER.info("Found {} pending exams for patient {} (showing 3)", totalPendingPatientExams, currentPatientId);

            mav.addObject("pendingPatientExams", pendingPatientExams);
            mav.addObject("pendingPatientExamsCount", totalPendingPatientExams);

            // Get first 5 pending appointments for this patient
            LocalDateTime now = LocalDateTime.now();
            PaginatedResult<Appointment> pendingPatientAppointmentsResult = appointmentService.findAll(null,
                    currentPatientId, now, null, false, 1, 3);
            List<Appointment> pendingPatientAppointments = pendingPatientAppointmentsResult.getItems();
            mav.addObject("pendingPatientAppointments", pendingPatientAppointments);
            mav.addObject("pendingPatientAppointmentsCount", pendingPatientAppointmentsResult.getTotalItems());

            LOGGER.info("Found {} pending appointments for patient {} (showing 3)",
                    pendingPatientAppointmentsResult.getTotalItems(), currentPatientId);

        } else {
            LOGGER.info("User accessing home page without specific role or profile - showing default content");
            
            mav.addObject("pendingExams", Collections.emptyList());
            mav.addObject("pendingExamsCount", 0);
            mav.addObject("pendingAppointmentsCount", 0);
            mav.addObject("pendingAppointments", Collections.emptyList());
            mav.addObject("patientExams", Collections.emptyList());
            mav.addObject("recentExams", Collections.emptyList());
            mav.addObject("pendingPatientExams", Collections.emptyList());
        }
        return mav;
    }

    @GetMapping("/{path:[^.]*}")
    public ModelAndView handleInvalidPath(@PathVariable String path) {
        LOGGER.warn("Invalid path accessed: /{}", path);
        throw new PageNotFoundException();
    }

    @GetMapping("/{section:[a-zA-Z]+}/{path:[^.]*}")
    public ModelAndView handleInvalidTwoLevelPath(@PathVariable String section, @PathVariable String path) {
        LOGGER.warn("Invalid two-level path accessed: /{}/{}", section, path);
        throw new PageNotFoundException();
    }

    @GetMapping("/{level1:[a-zA-Z]+}/{level2:[a-zA-Z]+}/{path:[^.]*}")
    public ModelAndView handleInvalidThreeLevelPath(@PathVariable String level1, @PathVariable String level2,
            @PathVariable String path) {
        LOGGER.warn("Invalid three-level path accessed: /{}/{}/{}", level1, level2, path);
        throw new PageNotFoundException();
    }

}