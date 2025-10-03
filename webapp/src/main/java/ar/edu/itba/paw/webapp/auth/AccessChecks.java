package ar.edu.itba.paw.webapp.auth;

import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ar.edu.itba.paw.interfaces.ExamService;

@Component("accessChecks")
public class AccessChecks {
    private static final Logger LOGGER = LoggerFactory.getLogger(AccessChecks.class);

    private final ExamService examService;

    public AccessChecks(ExamService examService) {
        this.examService = examService;
    }

    public boolean canSeeExam(Authentication auth, UUID examId) {
        try {
            if (auth == null || !auth.isAuthenticated()) return false;

            boolean isMedic = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_MEDIC"));
            if (isMedic) return true;

            boolean isPatient = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_PATIENT"));
            if (!isPatient) return false;

            String username = auth.getName(); // tu User extiende de User, OK
            return examService.isOwnedByPatientUsername(examId, username);
        } catch (Exception e) {
            LOGGER.warn("Error while evaluating canSeeExam for examId {}: {}", examId, e.getMessage());
            return false;
        }
    }

    // New safe wrapper: accept id as String, parse to UUID and delegate; return false on invalid format
    public boolean canSeeExamByIdString(Authentication auth, String examIdStr) {
        if (examIdStr == null) return false;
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

}
