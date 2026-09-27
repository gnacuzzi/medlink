package ar.edu.itba.paw.webapp.auth;

import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.ExamService;
import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.interfaces.PrescriptionService;
import ar.edu.itba.paw.interfaces.RequestPrescriptionService;
import ar.edu.itba.paw.interfaces.ScheduleService;

@Component("accessChecks")
public class AccessChecks {
    private static final Logger LOGGER = LoggerFactory.getLogger(AccessChecks.class);

    private final ExamService examService;
    private final AppointmentService appointmentService;
    private final PatientService patientService;
    private final MedicService medicService;
    private final PrescriptionService prescriptionService;
    private final RequestPrescriptionService requestPrescriptionService;
    private final ScheduleService scheduleService;
    private final FileService fileService;

    public AccessChecks(ExamService examService,
                        AppointmentService appointmentService,
                        PatientService patientService,
                        MedicService medicService,
                        PrescriptionService prescriptionService,
                        RequestPrescriptionService requestPrescriptionService,
                        ScheduleService scheduleService,
                        FileService fileService) {
        this.examService = examService;
        this.appointmentService = appointmentService;
        this.patientService = patientService;
        this.medicService = medicService;
        this.prescriptionService = prescriptionService;
        this.requestPrescriptionService = requestPrescriptionService;
        this.scheduleService = scheduleService;
        this.fileService = fileService;
    }

    public boolean canSeeExam(Authentication auth, UUID examId) {
        try {
            if (auth == null || !auth.isAuthenticated())
                return false;

            boolean isMedic = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_MEDIC"));
            if (isMedic) {
                return examService.isOwnedByMedicUsername(examId, auth.getName());
            }

            boolean isPatient = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_PATIENT"));
            if (!isPatient)
                return false;

            String username = auth.getName(); // tu User extiende de User, OK
            return examService.isOwnedByPatientUsername(examId, username);
        } catch (Exception e) {
            LOGGER.warn("Error while evaluating canSeeExam for examId {}: {}", examId, e.getMessage());
            return false;
        }
    }

    // New safe wrapper: accept id as String, parse to UUID and delegate; return
    // false on invalid format
    public boolean canSeeExamByIdString(Authentication auth, String examIdStr) {
        if (examIdStr == null)
            return false;
        try {
            LOGGER.debug("canSeeExamByIdString called with examIdStr={}", examIdStr);
            UUID examId = UUID.fromString(examIdStr);
            return canSeeExam(auth, examId);
        } catch (IllegalArgumentException e) {
            LOGGER.debug("Invalid UUID format for exam id '{}': {}", examIdStr, e.getMessage());
            return false;
        } catch (Exception e) {
            LOGGER.warn("Unexpected error in canSeeExamByIdString for '{}' : {}", examIdStr, e.getMessage());
            return false;
        }
    }

    public boolean canSeeAppointment(Authentication auth, UUID appointmentId) {
        try {
            if (auth == null || !auth.isAuthenticated())
                return false;

            String username = auth.getName();

            boolean isMedic = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_MEDIC"));
            if (isMedic) {
                return appointmentService.isOwnedByMedicUsername(appointmentId, username);
            }

            boolean isPatient = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_PATIENT"));
            if (!isPatient)
                return false;

            return appointmentService.isOwnedByPatientUsername(appointmentId, username);
        } catch (Exception e) {
            LOGGER.warn("Error while evaluating canSeeAppointment for appointmentId {}: {}", appointmentId,
                    e.getMessage());
            return false;
        }
    }

    // New safe wrapper: accept id as String, parse to UUID and delegate; return
    // false on invalid format
    public boolean canSeeAppointmentByIdString(Authentication auth, String appointmentIdStr) {
        if (appointmentIdStr == null)
            return false;
        try {
            LOGGER.debug("canSeeAppointmentByIdString called with appointmentIdStr={}", appointmentIdStr);
            UUID appointmentId = UUID.fromString(appointmentIdStr);
            return canSeeAppointment(auth, appointmentId);
        } catch (IllegalArgumentException e) {
            LOGGER.debug("Invalid UUID format for appointment id '{}': {}", appointmentIdStr, e.getMessage());
            return false;
        } catch (Exception e) {
            LOGGER.warn("Unexpected error in canSeeAppointmentByIdString for '{}' : {}", appointmentIdStr,
                    e.getMessage());
            return false;
        }
    }

    public boolean canCancelAppointment(Authentication auth, UUID appointmentId) {
        try {
            if (auth == null || !auth.isAuthenticated())
                return false;

            String username = auth.getName();

            boolean isMedic = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_MEDIC"));
            if (isMedic) {
                return appointmentService.canCancelByMedicUsername(appointmentId, username);
            }

            boolean isPatient = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_PATIENT"));
            if (!isPatient)
                return false;

            return appointmentService.canCancelByPatientUsername(appointmentId, username);
        } catch (Exception e) {
            LOGGER.warn("Error while evaluating canCancelAppointment for appointmentId {}: {}", appointmentId,
                    e.getMessage());
            return false;
        }
    }

    public boolean canCancelAppointmentByIdString(Authentication auth, String appointmentIdStr) {
        if (appointmentIdStr == null)
            return false;
        try {
            LOGGER.debug("canCancelAppointmentByIdString called with appointmentIdStr={}", appointmentIdStr);
            UUID appointmentId = UUID.fromString(appointmentIdStr);
            return canCancelAppointment(auth, appointmentId);
        } catch (IllegalArgumentException e) {
            LOGGER.debug("Invalid UUID format for appointment id '{}': {}", appointmentIdStr, e.getMessage());
            return false;
        } catch (Exception e) {
            LOGGER.warn("Unexpected error in canCancelAppointmentByIdString for '{}' : {}", appointmentIdStr,
                    e.getMessage());
            return false;
        }
    }

    public boolean canAccessFile(Authentication auth, UUID fileId) {
        try {
            if (auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof PawUserDetails))
                return false;

            final PawUserDetails principal = (PawUserDetails) auth.getPrincipal();
            final AuthenticatedActor.Role role;
            if (principal.isMedic()) {
                role = AuthenticatedActor.Role.MEDIC;
            } else if (principal.isPatient()) {
                role = AuthenticatedActor.Role.PATIENT;
            } else {
                return false;
            }
            return fileService.canAccess(fileId, new AuthenticatedActor(principal.getRoleId(), role));
        } catch (Exception e) {
            LOGGER.warn("Error while evaluating canAccessFile for fileId {}: {}", fileId, e.getMessage());
            return false;
        }
    }

    public boolean canAccessFileByIdString(Authentication auth, String fileIdStr) {
        if (fileIdStr == null)
            return false;
        try {
            LOGGER.debug("canAccessFileByIdString called with fileIdStr={}", fileIdStr);
            UUID fileId = UUID.fromString(fileIdStr);
            return canAccessFile(auth, fileId);
        } catch (IllegalArgumentException e) {
            LOGGER.debug("Invalid UUID format for file id '{}': {}", fileIdStr, e.getMessage());
            return false;
        } catch (Exception e) {
            LOGGER.warn("Unexpected error in canAccessFileByIdString for '{}' : {}", fileIdStr, e.getMessage());
            return false;
        }
    }

    public boolean canAccessPatientDetailsByIdString(Authentication auth, String patientIdStr) {
        if (patientIdStr == null)
            return false;
        try {
            UUID patientId = UUID.fromString(patientIdStr);
            if (auth == null || !auth.isAuthenticated())
                return false;

            boolean isMedic = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_MEDIC"));
            if (!isMedic) {
                LOGGER.debug("User {} tried to access patient {} without MEDIC role", auth.getName(), patientId);
                return false;
            }

            String username = auth.getName();
            boolean allowedByAppointment = appointmentService.hasAppointmentWithMedic(patientId, username);
            boolean allowedByExam = examService.hasExamWithMedic(patientId, username);
            boolean allowed = allowedByAppointment || allowedByExam;
            if (!allowed) {
                LOGGER.debug("Medic {} has no appointment history with patient {}", username, patientId);
            }
            return allowed;
        } catch (IllegalArgumentException e) {
            LOGGER.debug("Invalid UUID format for patient id '{}': {}", patientIdStr, e.getMessage());
            return false;
        } catch (Exception e) {
            LOGGER.warn("Unexpected error in canAccessPatientDetailsByIdString for '{}' : {}", patientIdStr,
                    e.getMessage());
            return false;
        }
    }

    public boolean canAccessApiPatientResourceByPath(Authentication auth, String requestUri) {
        final UUID patientId = extractResourceId(requestUri, "stats");
        return patientId != null && canAccessApiPatientResource(auth, patientId);
    }

    public boolean canAccessApiPatientStatsByPath(Authentication auth, String requestUri) {
        final UUID patientId = extractResourceId(requestUri, "stats");
        return patientId != null && canAccessSensitivePatientData(auth, patientId);
    }

    public boolean canAccessApiMedicResourceByPath(Authentication auth, String requestUri) {
        final UUID medicId = extractResourceId(requestUri, "stats");
        return medicId != null && canAccessApiMedicResource(auth, medicId);
    }

    public boolean canAccessApiMedicStatsByPath(Authentication auth, String requestUri) {
        final UUID medicId = extractResourceId(requestUri, "stats");
        return medicId != null && canAccessApiMedicStats(auth, medicId);
    }

    public boolean canEditOwnMedicByIdString(Authentication auth, String medicIdStr) {
        if (medicIdStr == null) {
            return false;
        }

        try {
            final UUID medicId = UUID.fromString(medicIdStr);
            if (auth == null || !auth.isAuthenticated() || !hasRole(auth, "ROLE_MEDIC")) {
                return false;
            }

            return medicService.findByEmail(auth.getName())
                    .map(medic -> medic.getId().equals(medicId))
                    .orElse(false);
        } catch (IllegalArgumentException e) {
            LOGGER.debug("Invalid UUID format for medic id '{}': {}", medicIdStr, e.getMessage());
            return false;
        } catch (Exception e) {
            LOGGER.warn("Error while evaluating own medic edit access for medicId {}: {}", medicIdStr, e.getMessage());
            return false;
        }
    }

    public boolean canEditOwnPatientByIdString(Authentication auth, String patientIdStr) {
        if (patientIdStr == null) {
            return false;
        }

        try {
            final UUID patientId = UUID.fromString(patientIdStr);
            if (auth == null || !auth.isAuthenticated() || !hasRole(auth, "ROLE_PATIENT")) {
                return false;
            }

            return patientService.findByEmail(auth.getName())
                    .map(patient -> patient.getId().equals(patientId))
                    .orElse(false);
        } catch (IllegalArgumentException e) {
            LOGGER.debug("Invalid UUID format for patient id '{}': {}", patientIdStr, e.getMessage());
            return false;
        } catch (Exception e) {
            LOGGER.warn("Error while evaluating own patient edit access for patientId {}: {}", patientIdStr, e.getMessage());
            return false;
        }
    }

    public boolean canMedicCommentExam(Authentication auth, UUID examId) {
        try {
            if (auth == null || !auth.isAuthenticated())
                return false;

            boolean isMedic = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_MEDIC"));
            if (!isMedic) {
                return false;
            }

            String username = auth.getName();
            return examService.isOwnedByMedicUsername(examId, username);
        } catch (Exception e) {
            LOGGER.warn("Error while evaluating canMedicCommentExam for examId {}: {}", examId, e.getMessage());
            return false;
        }
    }

    public boolean canMedicCommentExamByIdString(Authentication auth, String examIdStr) {
        if (examIdStr == null)
            return false;
        try {
            LOGGER.debug("canMedicCommentExamByIdString called with examIdStr={}", examIdStr);
            UUID examId = UUID.fromString(examIdStr);
            return canMedicCommentExam(auth, examId);
        } catch (IllegalArgumentException e) {
            LOGGER.debug("Invalid UUID format for exam id '{}': {}", examIdStr, e.getMessage());
            return false;
        } catch (Exception e) {
            LOGGER.warn("Unexpected error in canMedicCommentExamByIdString for '{}' : {}", examIdStr, e.getMessage());
            return false;
        }
    }

    public boolean canUploadResultByIdString(Authentication auth, String examIdStr) {
        if (examIdStr == null)
            return false;
        try {
            LOGGER.debug("canUploadResultByIdString called with examIdStr={}", examIdStr);
            UUID examId = UUID.fromString(examIdStr);
            return canUploadResult(auth, examId);
        } catch (IllegalArgumentException e) {
            LOGGER.debug("Invalid UUID format for exam id '{}': {}", examIdStr, e.getMessage());
            return false;
        } catch (Exception e) {
            LOGGER.warn("Unexpected error in canUploadResultByIdString for '{}' : {}", examIdStr, e.getMessage());
            return false;
        }
    }

    public boolean canUploadResult(Authentication auth, UUID examId) {
        try {
            if (auth == null || !auth.isAuthenticated())
                return false;

            boolean isPatient = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_PATIENT"));
            if (!isPatient) {
                return false;
            }

            String username = auth.getName();
            return examService.isOwnedByPatientUsername(examId, username);
        } catch (Exception e) {
            LOGGER.warn("Error while evaluating canUploadResult for examId {}: {}", examId, e.getMessage());
            return false;
        }
    }

    public boolean canAccessPrescriptionByIdString(Authentication auth, String prescriptionIdStr) {
        if(prescriptionIdStr == null)
            return false;
        try {
            UUID prescriptionId = UUID.fromString(prescriptionIdStr);
            return canAccessPrescription(auth, prescriptionId);
        } catch (IllegalArgumentException e) {
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean canAccessPrescription(Authentication auth, UUID prescriptionId) {
        try {
            if (auth == null || !auth.isAuthenticated())
                return false;

            boolean isMedic = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_MEDIC"));
            if (isMedic) {
                return prescriptionService.isOwnedByMedicUsername(prescriptionId, auth.getName());
            }

            boolean isPatient = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_PATIENT"));
            if (!isPatient)
                return false;

            String username = auth.getName();
            return prescriptionService.isOwnedByPatientUsername(prescriptionId, username);
        } catch (Exception e) {
            LOGGER.warn("Error while evaluating canAccessPrescription for prescriptionId {}: {}", prescriptionId, e.getMessage());
            return false;
        }
    }

    public boolean canAccessRequestPrescription(Authentication auth, UUID requestId) {
        try {
            if (auth == null || !auth.isAuthenticated())
                return false;

            String username = auth.getName();

            boolean isMedic = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_MEDIC"));
            if (isMedic) {
                return requestPrescriptionService.canMedicAccessByUsername(requestId, username);
            }

            boolean isPatient = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_PATIENT"));
            if (!isPatient)
                return false;

            return requestPrescriptionService.canPatientAccessByUsername(requestId, username);
        } catch (Exception e) {
            LOGGER.warn("Error while evaluating canAccessRequestPrescription for requestId {}: {}", requestId, e.getMessage());
            return false;
        }
    }

    public boolean canAccessRequestPrescriptionByIdString(Authentication auth, String requestIdStr) {
        if (requestIdStr == null)
            return false;
        try {
            LOGGER.debug("canAccessRequestPrescriptionByIdString called with requestIdStr={}", requestIdStr);
            UUID requestId = UUID.fromString(requestIdStr);
            return canAccessRequestPrescription(auth, requestId);
        } catch (IllegalArgumentException e) {
            LOGGER.debug("Invalid UUID format for request id '{}': {}", requestIdStr, e.getMessage());
            return false;
        } catch (Exception e) {
            LOGGER.warn("Unexpected error in canAccessRequestPrescriptionByIdString for '{}' : {}", requestIdStr,
                    e.getMessage());
            return false;
        }
    }

    public boolean canAccessSchedule(Authentication auth, UUID scheduleId) {
        try {
            LOGGER.debug("canAccessSchedule called with scheduleId={}", scheduleId);
            
            if (auth == null || !auth.isAuthenticated()) {
                LOGGER.debug("Authentication is null or not authenticated - denying access");
                return false;
            }
            
            boolean isMedic = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_MEDIC"));
            if (!isMedic) {
                LOGGER.debug("User is not a medic - denying access to schedule");
                return false;
            }
            
            String username = auth.getName();
            boolean canAccess = scheduleService.canMedicAccessByUsername(username, scheduleId);
            LOGGER.debug("Schedule access check result for user '{}' and schedule {}: {}", username, scheduleId, canAccess);
            
            return canAccess;
        } catch (Exception e) {
            LOGGER.warn("Error while evaluating canAccessSchedule for scheduleId {}: {}", scheduleId, e.getMessage());
            return false;
        }
    }

    public boolean canAccessScheduleByIdString(Authentication auth, String scheduleIdStr) {
        if (scheduleIdStr == null)
            return false;
        try {
            LOGGER.debug("canAccessScheduleByIdString called with scheduleIdStr={}", scheduleIdStr);
            UUID scheduleId = UUID.fromString(scheduleIdStr);
            return canAccessSchedule(auth, scheduleId);
        } catch (IllegalArgumentException e) {
            LOGGER.debug("Invalid UUID format for schedule id '{}': {}", scheduleIdStr, e.getMessage());
            return false;
        } catch (Exception e) {
            LOGGER.warn("Unexpected error in canAccessScheduleByIdString for '{}' : {}", scheduleIdStr, e.getMessage());
            return false;
        }
    }

    private boolean canAccessApiPatientResource(Authentication auth, UUID patientId) {
        try {
            if (auth == null || !auth.isAuthenticated()) {
                return false;
            }

            final String username = auth.getName();
            if (hasRole(auth, "ROLE_PATIENT")) {
                return patientService.findByEmail(username)
                        .map(patient -> patient.getId().equals(patientId))
                        .orElse(false);
            }

            if (hasRole(auth, "ROLE_MEDIC")) {
                return true;
            }

            return false;
        } catch (Exception e) {
            LOGGER.warn("Error while evaluating API patient access for patientId {}: {}", patientId, e.getMessage());
            return false;
        }
    }

    private boolean canAccessSensitivePatientData(Authentication auth, UUID patientId) {
        try {
            if (auth == null || !auth.isAuthenticated()) {
                return false;
            }

            if (hasRole(auth, "ROLE_PATIENT")) {
                return patientService.findByEmail(auth.getName())
                        .map(patient -> patient.getId().equals(patientId))
                        .orElse(false);
            }

            return hasRole(auth, "ROLE_MEDIC")
                    && (appointmentService.hasAppointmentWithMedic(patientId, auth.getName())
                    || examService.hasExamWithMedic(patientId, auth.getName()));
        } catch (Exception e) {
            LOGGER.warn("Error while evaluating sensitive patient access for patientId {}: {}", patientId, e.getMessage());
            return false;
        }
    }

    private boolean canAccessApiMedicResource(Authentication auth, UUID medicId) {
        try {
            if (auth == null || !auth.isAuthenticated()) {
                return false;
            }

            if (hasRole(auth, "ROLE_PATIENT")) {
                return true;
            }

            if (hasRole(auth, "ROLE_MEDIC")) {
                return medicService.findByEmail(auth.getName())
                        .map(medic -> medic.getId().equals(medicId))
                        .orElse(false);
            }

            return false;
        } catch (Exception e) {
            LOGGER.warn("Error while evaluating API medic access for medicId {}: {}", medicId, e.getMessage());
            return false;
        }
    }

    private boolean canAccessApiMedicStats(Authentication auth, UUID medicId) {
        try {
            if (auth == null || !auth.isAuthenticated() || !hasRole(auth, "ROLE_MEDIC")) {
                return false;
            }

            return medicService.findByEmail(auth.getName())
                    .map(medic -> medic.getId().equals(medicId))
                    .orElse(false);
        } catch (Exception e) {
            LOGGER.warn("Error while evaluating API medic stats access for medicId {}: {}", medicId, e.getMessage());
            return false;
        }
    }

    private boolean hasRole(Authentication auth, String role) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(role));
    }

    private UUID extractResourceId(String requestUri, String trailingSegmentToIgnore) {
        if (requestUri == null || requestUri.isBlank()) {
            return null;
        }

        String normalized = requestUri;
        if (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }

        final int lastSlash = normalized.lastIndexOf('/');
        if (lastSlash < 0) {
            return null;
        }

        String candidate = normalized.substring(lastSlash + 1);
        if (candidate.equals(trailingSegmentToIgnore)) {
            final int previousSlash = normalized.lastIndexOf('/', lastSlash - 1);
            if (previousSlash < 0) {
                return null;
            }
            candidate = normalized.substring(previousSlash + 1, lastSlash);
        }

        try {
            return UUID.fromString(candidate);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

}
