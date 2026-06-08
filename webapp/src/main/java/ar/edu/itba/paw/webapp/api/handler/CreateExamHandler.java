package ar.edu.itba.paw.webapp.api.handler;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.exceptions.ConflictException;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;
import ar.edu.itba.paw.webapp.api.dto.CreateExamDto;
import ar.edu.itba.paw.webapp.auth.PawUserDetails;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public class CreateExamHandler {

    private final ExamService examService;
    private final FileService fileService;
    private final MedicService medicService;
    private final PatientService patientService;
    private final AppointmentService appointmentService;

    public CreateExamHandler(final ExamService examService,
                             final FileService fileService,
                             final MedicService medicService,
                             final PatientService patientService,
                             final AppointmentService appointmentService) {
        this.examService = examService;
        this.fileService = fileService;
        this.medicService = medicService;
        this.patientService = patientService;
        this.appointmentService = appointmentService;
    }

    public Exam handle(final CreateExamDto requestDto, final PawUserDetails principal) {
        if (principal == null || !principal.isMedic()) {
            throw new ForbiddenOperationException();
        }

        final Medic currentMedic = medicService.findByEmail(principal.getUsername())
                .orElseThrow(() -> new InvalidParameterException("Medic not found"));
        final UUID appointmentId = parseUuidOrNull(requestDto.getAppointmentId());
        final UUID patientId = parseUuidOrNull(requestDto.getPatientId());
        final UUID medicId = parseUuidOrNull(requestDto.getMedicId());

        validateRequestIds(requestDto, appointmentId, patientId, medicId);

        if (medicId != null && !currentMedic.getId().equals(medicId)) {
            throw new ForbiddenOperationException();
        }

        final UUID effectiveMedicId = currentMedic.getId();
        final UUID effectivePatientId = resolvePatientId(appointmentId, patientId, effectiveMedicId, principal.getUsername());

        final List<File> orderFiles = resolveFiles(requestDto.getOrderFileIds());
        final Exam created = examService.create(
                effectivePatientId,
                effectiveMedicId,
                requestDto.getDescription().trim(),
                requestDto.getType().trim(),
                orderFiles,
                appointmentId
        );

        return examService.findById(created.getId())
                .orElseThrow(() -> new InvalidParameterException("Exam not found"));
    }

    private void validateRequestIds(final CreateExamDto requestDto,
                                    final UUID appointmentId,
                                    final UUID patientId,
                                    final UUID medicId) {
        if (requestDto.getAppointmentId() != null && appointmentId == null) {
            throw new InvalidParameterException("Invalid appointment id");
        }
        if (requestDto.getPatientId() != null && patientId == null) {
            throw new InvalidParameterException("Invalid patient id");
        }
        if (requestDto.getMedicId() != null && medicId == null) {
            throw new InvalidParameterException("Invalid medic id");
        }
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

        return patientService.findById(patientId)
                .orElseThrow(() -> new InvalidParameterException("Patient not found"))
                .getId();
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

    public static class ForbiddenOperationException extends RuntimeException {
    }
}
