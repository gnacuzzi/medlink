package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.webapp.form.MedicalRequestForm;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping("/medical-request")
public class MedicalRequestController {

    private final MedicService medicService;
    private final PatientService patientService;
    private final ExamService examService;

    @Autowired
    public MedicalRequestController(final MedicService medicService,
            final PatientService patientService,
            final ExamService examService) {
        this.medicService = medicService;
        this.patientService = patientService;
        this.examService = examService;
    }

    // GET /medical-request (mostrar formulario)
    @RequestMapping({ "", "/" })
    public ModelAndView index(@ModelAttribute("medicalRequestForm") final MedicalRequestForm form) {
        return new ModelAndView("medical-request-form");
    }

    // POST /medical-request (procesar formulario con info de médico y paciente)
    @RequestMapping(value = "/new", method = { RequestMethod.POST })
    public ModelAndView processMedicalRequest(
            @Valid @ModelAttribute("medicalRequestForm") final MedicalRequestForm form, final BindingResult errors) {

        if (errors.hasErrors()) {
            return index(form);
        }

        // Crear o actualizar médico
        final Medic medic = medicService.createOrUpdateMedic(
                form.getMedicEmail(), form.getMedicLicenseNumber(), form.getMedicSpecialty(),
                form.getMedicIdNumber(), form.getMedicFirstName(), form.getMedicLastName(), form.getMedicMobile());

        // Crear o actualizar paciente
        final Patient patient = patientService.createOrUpdatePatient(
                form.getPatientIdNumber(), form.getPatientFirstName(), form.getPatientLastName(),
                form.getPatientEmail(),
                form.getPatientMobile(), form.getPatientCoverageName(), form.getPatientCoveragePlan(),
                form.getPatientAffiliateNumber());

        // Por ahora, redirigir de vuelta al formulario con éxito
        final ModelAndView mav = new ModelAndView("medical-request-form");
        mav.addObject("medicalRequestForm", new MedicalRequestForm()); // Nuevo form limpio
        mav.addObject("success", "Médico y paciente procesados correctamente");
        mav.addObject("medicId", medic.getId());
        mav.addObject("patientId", patient.getId());

        return mav;

    }
}
