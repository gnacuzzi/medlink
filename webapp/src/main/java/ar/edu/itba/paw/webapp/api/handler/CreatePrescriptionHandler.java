package ar.edu.itba.paw.webapp.api.handler;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.PrescriptionService;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.Prescription;
import ar.edu.itba.paw.model.exceptions.ConflictException;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.CreatePrescriptionDto;
import ar.edu.itba.paw.webapp.api.exception.ApiValidationException;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.springframework.stereotype.Component;

import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Component
public class CreatePrescriptionHandler {

    private final PrescriptionService prescriptionService;
    private final FileService fileService;
    private final MedicService medicService;
    private final PatientService patientService;
    private final AppointmentService appointmentService;
    private final Validator validator;

    public CreatePrescriptionHandler(final PrescriptionService prescriptionService,
                                     final FileService fileService,
                                     final MedicService medicService,
                                     final PatientService patientService,
                                     final AppointmentService appointmentService,
                                     final Validator validator) {
        this.prescriptionService = prescriptionService;
        this.fileService = fileService;
        this.medicService = medicService;
        this.patientService = patientService;
        this.appointmentService = appointmentService;
        this.validator = validator;
    }

    public Prescription handle(final CreatePrescriptionDto requestDto, final PawUserDetails principal) {
        if (principal == null || !principal.isMedic()) {
            throw new ForbiddenOperationException();
        }

        final CreatePrescriptionDto safeRequestDto = requestDto == null ? new CreatePrescriptionDto() : requestDto;
        validate(safeRequestDto);

        final Medic currentMedic = medicService.findByEmail(principal.getUsername())
                .orElseThrow(() -> new InvalidParameterException("Medic not found"));
        final UUID appointmentId = parseUuidOrNull(safeRequestDto.getAppointmentId());
        final UUID patientId = parseUuidOrNull(safeRequestDto.getPatientId());
        final UUID medicId = parseUuidOrNull(safeRequestDto.getMedicId());

        if (medicId != null && !currentMedic.getId().equals(medicId)) {
            throw new ForbiddenOperationException();
        }

        final UUID effectiveMedicId = currentMedic.getId();
        final UUID effectivePatientId = resolvePatientId(appointmentId, patientId, effectiveMedicId, principal.getUsername());

        final List<File> prescriptionFiles = resolveFiles(safeRequestDto.getFileIds());
        final Prescription created = prescriptionService.create(
                effectivePatientId,
                effectiveMedicId,
                safeRequestDto.getDescription().trim(),
                safeRequestDto.getFrequency().trim(),
                prescriptionFiles,
                appointmentId
        );

        return prescriptionService.findById(created.getId())
                .orElseThrow(() -> new InvalidParameterException("Prescription not found"));
    }

    private void validate(final CreatePrescriptionDto requestDto) {
        final Map<String, String> fieldErrors = new LinkedHashMap<>();

        final Set<ConstraintViolation<CreatePrescriptionDto>> violations = validator.validate(requestDto);
        for (ConstraintViolation<CreatePrescriptionDto> violation : violations) {
            fieldErrors.putIfAbsent(violation.getPropertyPath().toString(), violation.getMessage());
        }

        if (requestDto.getAppointmentId() == null && trimToNull(requestDto.getPatientId()) == null) {
            fieldErrors.putIfAbsent("patientId", "Patient is required");
        }

        if (requestDto.getAppointmentId() != null && parseUuidOrNull(requestDto.getAppointmentId()) == null) {
            fieldErrors.putIfAbsent("appointmentId", "Invalid appointment id");
        }

        if (requestDto.getPatientId() != null && parseUuidOrNull(requestDto.getPatientId()) == null) {
            fieldErrors.putIfAbsent("patientId", "Invalid patient id");
        }

        if (requestDto.getMedicId() != null && parseUuidOrNull(requestDto.getMedicId()) == null) {
            fieldErrors.putIfAbsent("medicId", "Invalid medic id");
        }

        if (fieldErrors.isEmpty()) {
            return;
        }

        throw new ApiValidationException("Validation failed.", fieldErrors);
    }

    private UUID resolvePatientId(final UUID appointmentId,
                                  final UUID patientId,
                                  final UUID effectiveMedicId,
                                  final String medicUsername) {
        if (appointmentId != null) {
            final Appointment appointment = appointmentService.findById(appointmentId)
                    .orElseThrow(() -> new InvalidParameterException("Appointment not found"));

            if (!appointmentService.isOwnedByMedicUsername(appointmentId, medicUsername)) {
                throw new ForbiddenOperationException();
            }

            if (patientId != null && !appointment.getPatient().getId().equals(patientId)) {
                throw new ConflictException("Patient does not match appointment");
            }

            if (!appointment.getMedic().getId().equals(effectiveMedicId)) {
                throw new ConflictException("Medic does not match appointment");
            }

            return appointment.getPatient().getId();
        }

        if (patientId == null) {
            throw new InvalidParameterException("Patient id is required");
        }

        final Patient patient = patientService.findById(patientId)
                .orElseThrow(() -> new InvalidParameterException("Patient not found"));
        return patient.getId();
    }

    private List<File> resolveFiles(final List<String> fileIds) {
        final List<File> files = new ArrayList<>();
        if (fileIds == null) {
            return files;
        }

        for (final String fileIdValue : fileIds) {
            final UUID fileId = parseUuidOrNull(fileIdValue);
            if (fileId == null) {
                throw new InvalidParameterException("Invalid file id");
            }

            final File file = fileService.findById(fileId)
                    .orElseThrow(() -> new InvalidParameterException("File not found"));
            files.add(new File(file.getFilename(), file.getFile()));
        }

        return files;
    }

    private UUID parseUuidOrNull(final String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private String trimToNull(final String value) {
        if (value == null) {
            return null;
        }

        final String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static class ForbiddenOperationException extends RuntimeException {
    }
}
