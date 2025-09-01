package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.dto.MedicDto;
import ar.edu.itba.paw.model.dto.PatientDto;
import ar.edu.itba.paw.model.dto.CreateFullMedicRequestDto;
import ar.edu.itba.paw.model.dto.CreateFullPatientRequestDto;
import ar.edu.itba.paw.webapp.form.MedicalRequestForm;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping("/medical-request")
public class MedicalRequestController {

    private final MedicService medicService;
    private final PatientService patientService;

    @Autowirede
    public MedicalRequestController(final MedicService medicService,
            final PatientService patientService) {
        this.medicService = medicService;
        this.patientService = patientService;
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
        final CreateFullMedicRequestDto medicRequest = new CreateFullMedicRequestDto(
                form.getMedicIdNumber(),
                form.getMedicFirstName(),
                form.getMedicLastName(),
                null, // dateOfBirth - can be null for now
                form.getMedicEmail(),
                form.getMedicMobile(),
                form.getMedicLicenseNumber(),
                form.getMedicSpecialty()
        );
        final MedicDto medicDto = medicService.createOrUpdateMedic(medicRequest);

        final CreateFullPatientRequestDto patientRequest = new CreateFullPatientRequestDto(
                form.getPatientIdNumber(),
                form.getPatientFirstName(), 
                form.getPatientLastName(),
                null, // dateOfBirth - can be null for now
                form.getPatientEmail(),
                form.getPatientMobile(),
                form.getPatientCoverageName(),
                form.getPatientCoveragePlan(),
                form.getPatientAffiliateNumber()
        );
        final PatientDto patientDto = patientService.createOrUpdatePatient(patientRequest);

        // TODO: Cuando ya este lo de los estudios, aca meto lo del mail
        
        // Por ahora, redirigir de vuelta al formulario con éxito
        final ModelAndView mav = new ModelAndView("medical-request-form");
        mav.addObject("medicalRequestForm", new MedicalRequestForm()); // Nuevo form limpio
        mav.addObject("success", "Médico y paciente procesados correctamente");
        mav.addObject("medicId", medicDto.getId());
        mav.addObject("patientId", patientDto.getId());

        return mav;

    }
}
