package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.dto.CreateFullPatientRequestDto;
import ar.edu.itba.paw.model.dto.ExamDto;
import ar.edu.itba.paw.model.dto.PaginatedResult;
import ar.edu.itba.paw.model.dto.PatientDto;
import ar.edu.itba.paw.webapp.form.PatientForm;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.UUID;

import javax.validation.Valid;

@Controller
@RequestMapping("/patients")
public class PatientController {

    private final static Logger LOGGER = LoggerFactory.getLogger(PatientController.class);

    private final PatientService patientService;
    private final ExamService examService;

    @Autowired
    public PatientController(final PatientService patientService, final ExamService examService) {
        this.patientService = patientService;
        this.examService = examService;
    }

    // GET /patients
    @GetMapping({ "", "/" })
    public ModelAndView getPatients(
            @RequestParam(value = "medicEmail", required = false) final String medicEmail,
            @RequestParam(value = "affiliateNumber", required = false) final String affiliateNumber,
            @RequestParam(value = "coverageName", required = false) final String coverageName) {
        
        final ModelAndView mav = new ModelAndView("patients");
        
        try {
            final List<PatientDto> patients = patientService.findAll(affiliateNumber, null, coverageName, medicEmail);
            
            mav.addObject("patients", patients);
            
            if (medicEmail != null && !medicEmail.trim().isEmpty()) {
                mav.addObject("medicEmail", medicEmail);
            }
            if (affiliateNumber != null && !affiliateNumber.trim().isEmpty()) {
                mav.addObject("affiliateNumber", affiliateNumber);
            }
            if (coverageName != null && !coverageName.trim().isEmpty()) {
                mav.addObject("coverageName", coverageName);
            }
            LOGGER.info("Retrieved {} patients with medicEmail '{}', affiliateNumber '{}', coverageName '{}'",
                        patients.size(), medicEmail, affiliateNumber, coverageName);
            
        } catch (Exception e) {
            mav.addObject("error", "Error retrieving patients: " + e.getMessage());
            mav.addObject("patients", List.of());
            LOGGER.error("Error retrieving patients", e);
        }
        
        return mav;
    }
    
    // GET /patients/{id}
    @GetMapping("/{id}")
    public ModelAndView getPatientById(@PathVariable final UUID id,
            @RequestParam(value = "page", defaultValue = "1") final int page,
            @RequestParam(value = "size", defaultValue = "10") final int size) {
        final ModelAndView mav = new ModelAndView("patient");
        final PatientDto patient = patientService.findById(id);
        if (patient == null) {
            mav.addObject("error", "Patient not found with id: " + id);
        } else {
            mav.addObject("patient", patient);
            
            try {
                final PaginatedResult<ExamDto> paginatedExams = examService.findAllPaginated(null, id, null, page, size);
                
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
        }
        return mav;
    }
    
    @GetMapping({ "/create", "/create/" })
    public ModelAndView index(@ModelAttribute("patientForm") final PatientForm form) {
        return new ModelAndView("patient-form");
    }

    // POST /patients
    @PostMapping({ "/create", "/create/" })
    public ModelAndView createPatient(
        @Valid @ModelAttribute("patientForm") final PatientForm form, final BindingResult errors) {
            if(errors.hasErrors()) {
                return index(form);
            }

            final CreateFullPatientRequestDto patientRequest = new CreateFullPatientRequestDto(
                form.getIdNumber(),
                form.getFirstName(),
                form.getLastName(),
                form.getDateOfBirth(),
                form.getEmail(),
                form.getMobile(),
                form.getCoverageName(),
                form.getCoveragePlan(),
                form.getAffiliateNumber()
            );

            patientService.createOrUpdatePatient(patientRequest);

        final ModelAndView mav = new ModelAndView("redirect:/");
        mav.addObject("success", "Patient created successfully");
        return mav;
    }
}
