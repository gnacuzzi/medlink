package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;


public class MedicalRequestForm {

    // Medic fields
    @NotBlank(message = "El email del médico es obligatorio")
    @Email(message = "Formato de email inválido")
    @Size(max = 100, message = "El email no puede exceder 100 caracteres")
    private String medicEmail;

    @NotBlank(message = "El número de licencia es obligatorio")
    @Pattern(regexp = "^[A-Z0-9]{6,15}$", message = "Número de licencia inválido (6-15 caracteres alfanuméricos)")
    private String medicLicenseNumber;

    @NotBlank(message = "La especialidad es obligatoria")
    @Size(min = 2, max = 50, message = "La especialidad debe tener entre 2 y 50 caracteres")
    private String medicSpecialty;

    @NotBlank(message = "El DNI del médico es obligatorio")
    @Pattern(regexp = "^[0-9]{7,8}$", message = "DNI inválido (7-8 dígitos)")
    private String medicIdNumber;

    @NotBlank(message = "El nombre del médico es obligatorio")
    @Size(min = 2, max = 50, message = "El nombre debe tener entre 2 y 50 caracteres")
    @Pattern(regexp = "^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$", message = "El nombre solo puede contener letras")
    private String medicFirstName;

    @NotBlank(message = "El apellido del médico es obligatorio")
    @Size(min = 2, max = 50, message = "El apellido debe tener entre 2 y 50 caracteres")
    @Pattern(regexp = "^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$", message = "El apellido solo puede contener letras")
    private String medicLastName;

    @NotBlank(message = "El celular del médico es obligatorio")
    @Pattern(regexp = "^[0-9]{10}$", message = "Celular inválido (10 dígitos)")
    private String medicMobile;

    // Patient fields
    @NotBlank(message = "El DNI del paciente es obligatorio")
    @Pattern(regexp = "^[0-9]{7,8}$", message = "DNI inválido (7-8 dígitos)")
    private String patientIdNumber;

    @NotBlank(message = "El nombre del paciente es obligatorio")
    @Size(min = 2, max = 50, message = "El nombre debe tener entre 2 y 50 caracteres")
    @Pattern(regexp = "^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$", message = "El nombre solo puede contener letras")
    private String patientFirstName;

    @NotBlank(message = "El apellido del paciente es obligatorio")
    @Size(min = 2, max = 50, message = "El apellido debe tener entre 2 y 50 caracteres")
    @Pattern(regexp = "^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$", message = "El apellido solo puede contener letras")
    private String patientLastName;

    @NotBlank(message = "El email del paciente es obligatorio")
    @Email(message = "Formato de email inválido")
    @Size(max = 100, message = "El email no puede exceder 100 caracteres")
    private String patientEmail;

    @NotBlank(message = "El celular del paciente es obligatorio")
    @Pattern(regexp = "^[0-9]{10}$", message = "Celular inválido (10 dígitos)")
    private String patientMobile;

    @NotBlank(message = "El nombre de la cobertura es obligatorio")
    @Size(min = 2, max = 50, message = "El nombre de cobertura debe tener entre 2 y 50 caracteres")
    private String patientCoverageName;

    @NotBlank(message = "El plan de cobertura es obligatorio")
    @Size(min = 2, max = 50, message = "El plan debe tener entre 2 y 50 caracteres")
    private String patientCoveragePlan;

    @NotBlank(message = "El número de afiliado es obligatorio")
    @Pattern(regexp = "^[A-Z0-9]{8,15}$", message = "Número de afiliado inválido (8-15 caracteres alfanuméricos)")
    private String patientAffiliateNumber;

    // Getters and Setters
    public String getMedicEmail() {
        return medicEmail;
    }

    public void setMedicEmail(String medicEmail) {
        this.medicEmail = medicEmail;
    }

    public String getMedicLicenseNumber() {
        return medicLicenseNumber;
    }

    public void setMedicLicenseNumber(String medicLicenseNumber) {
        this.medicLicenseNumber = medicLicenseNumber;
    }

    public String getMedicSpecialty() {
        return medicSpecialty;
    }

    public void setMedicSpecialty(String medicSpecialty) {
        this.medicSpecialty = medicSpecialty;
    }

    public String getMedicIdNumber() {
        return medicIdNumber;
    }

    public void setMedicIdNumber(String medicIdNumber) {
        this.medicIdNumber = medicIdNumber;
    }

    public String getMedicFirstName() {
        return medicFirstName;
    }

    public void setMedicFirstName(String medicFirstName) {
        this.medicFirstName = medicFirstName;
    }

    public String getMedicLastName() {
        return medicLastName;
    }

    public void setMedicLastName(String medicLastName) {
        this.medicLastName = medicLastName;
    }

    public String getMedicMobile() {
        return medicMobile;
    }

    public void setMedicMobile(String medicMobile) {
        this.medicMobile = medicMobile;
    }

    public String getPatientIdNumber() {
        return patientIdNumber;
    }

    public void setPatientIdNumber(String patientIdNumber) {
        this.patientIdNumber = patientIdNumber;
    }

    public String getPatientFirstName() {
        return patientFirstName;
    }

    public void setPatientFirstName(String patientFirstName) {
        this.patientFirstName = patientFirstName;
    }

    public String getPatientLastName() {
        return patientLastName;
    }

    public void setPatientLastName(String patientLastName) {
        this.patientLastName = patientLastName;
    }

    public String getPatientEmail() {
        return patientEmail;
    }

    public void setPatientEmail(String patientEmail) {
        this.patientEmail = patientEmail;
    }

    public String getPatientMobile() {
        return patientMobile;
    }

    public void setPatientMobile(String patientMobile) {
        this.patientMobile = patientMobile;
    }

    public String getPatientCoverageName() {
        return patientCoverageName;
    }

    public void setPatientCoverageName(String patientCoverageName) {
        this.patientCoverageName = patientCoverageName;
    }

    public String getPatientCoveragePlan() {
        return patientCoveragePlan;
    }

    public void setPatientCoveragePlan(String patientCoveragePlan) {
        this.patientCoveragePlan = patientCoveragePlan;
    }

    public String getPatientAffiliateNumber() {
        return patientAffiliateNumber;
    }

    public void setPatientAffiliateNumber(String patientAffiliateNumber) {
        this.patientAffiliateNumber = patientAffiliateNumber;
    }
}
