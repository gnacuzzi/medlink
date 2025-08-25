package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.Patient;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/patients")
public class PatientController {

    private final PatientService patientService;

    @Autowired
    public PatientController(final PatientService patientService) {
        this.patientService = patientService;
    }

    // GET /patients
    @GetMapping({ "", "/" })
    public ModelAndView getPatients(
            @RequestParam(value = "medicEmail", required = false) final String medicEmail,
            @RequestParam(value = "affiliateNumber", required = false) final String affiliateNumber,
            @RequestParam(value = "coverageName", required = false) final String coverageName) {
        
        final ModelAndView mav = new ModelAndView("patients");
        
        try {
            final List<Patient> patients = patientService.findPatientsFiltered(medicEmail, affiliateNumber, coverageName);
            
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
            
        } catch (Exception e) {
            mav.addObject("error", "Error retrieving patients: " + e.getMessage());
            mav.addObject("patients", List.of());
        }
        
        return mav;
    }
    
    // GET /patients/{id}
    @GetMapping("/{id}")
    public ModelAndView getPatientById(@PathVariable final UUID id) {
        final ModelAndView mav = new ModelAndView("patient");
        final Patient patient = patientService.findById(id);
        if (patient == null) {
            mav.addObject("error", "Patient not found with id: " + id);
        } else {
            mav.addObject("patient", patient);
        }
        return mav;
    }
    
    // POST /patients
    @PostMapping({ "", "/" })
    public ModelAndView createPatient(
            @RequestParam(value = "idNumber", required = true) final String idNumber,
            @RequestParam(value = "firstName", required = true) final String firstName,
            @RequestParam(value = "lastName", required = true) final String lastName,
            @RequestParam(value = "email", required = true) final String email,
            @RequestParam(value = "mobile", required = true) final String mobile,
            @RequestParam(value = "coverageName", required = true) final String coverageName,
            @RequestParam(value = "coveragePlan", required = true) final String coveragePlan,
            @RequestParam(value = "affiliateNumber", required = true) final String affiliateNumber) {
        
        try {
            final Patient patient = patientService.createOrUpdatePatient(
                idNumber, firstName, lastName, email, mobile,
                coverageName, coveragePlan, affiliateNumber
            );
            
            return new ModelAndView("redirect:/patients/" + patient.getId());
            
        } catch (Exception e) {
            final ModelAndView mav = new ModelAndView("patient-form");
            mav.addObject("error", "Error creating patient: " + e.getMessage());
            mav.addObject("idNumber", idNumber);
            mav.addObject("firstName", firstName);
            mav.addObject("lastName", lastName);
            mav.addObject("email", email);
            mav.addObject("mobile", mobile);
            mav.addObject("coverageName", coverageName);
            mav.addObject("coveragePlan", coveragePlan);
            mav.addObject("affiliateNumber", affiliateNumber);
            return mav;
        }
    }
    
    // GET /patients/new (vista para post del nuevo paciente)
    @GetMapping("/new")
    public ModelAndView newPatientForm() {
        final ModelAndView mav = new ModelAndView("patient-form");
        return mav;
    }
}
