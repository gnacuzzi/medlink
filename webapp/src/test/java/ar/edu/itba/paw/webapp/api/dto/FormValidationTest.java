package ar.edu.itba.paw.webapp.api.dto;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;

public class FormValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeClass
    public static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterClass
    public static void tearDown() {
        factory.close();
    }

    @Test
    public void examReportsRequiredPatientAndDetailsTogether() {
        final CreateExamDto dto = new CreateExamDto();

        final Set<String> fields = fields(validator.validate(dto));

        assertEquals(Set.of("patientId", "description", "type"), fields);
    }

    @Test
    public void prescriptionReportsRequiredPatientAndDetailsTogether() {
        final CreatePrescriptionDto dto = new CreatePrescriptionDto();

        final Set<String> fields = fields(validator.validate(dto));

        assertEquals(Set.of("patientId", "description", "frequency"), fields);
    }

    @Test
    public void approvalReportsDescriptionAndFrequencyInOneValidation() {
        final UpdateRequestPrescriptionDto dto = new UpdateRequestPrescriptionDto();
        dto.setStatus("APPROVED");

        final Set<String> fields = fields(validator.validate(dto));

        assertEquals(Set.of("description", "frequency"), fields);
    }

    @Test
    public void clinicalFreeTextRejectsValuesLongerThanTwoThousandCharacters() {
        final String tooLong = "x".repeat(2001);

        final CreateExamDto exam = new CreateExamDto();
        exam.setDescription(tooLong);
        final UpdateExamDto examUpdate = new UpdateExamDto();
        examUpdate.setResultComment(tooLong);
        final CreateRequestPrescriptionDto request = new CreateRequestPrescriptionDto();
        request.setPatientReason(tooLong);
        final UpdateRequestPrescriptionDto requestUpdate = new UpdateRequestPrescriptionDto();
        requestUpdate.setStatus("REJECTED");
        requestUpdate.setDoctorNotes(tooLong);

        assertEquals(Set.of("patientId", "description", "type"), fields(validator.validate(exam)));
        assertEquals(Set.of("resultComment"), fields(validator.validate(examUpdate)));
        assertEquals(Set.of("oldPrescriptionId", "patientReason"), fields(validator.validate(request)));
        assertEquals(Set.of("doctorNotes"), fields(validator.validate(requestUpdate)));
    }

    @Test
    public void passwordResetRequestRequiresAValidEmail() {
        final PasswordResetRequestDto dto = new PasswordResetRequestDto();
        dto.setEmail("not-an-email");

        assertEquals(Set.of("email"), fields(validator.validate(dto)));
    }

    @Test
    public void passwordResetConfirmationRequiresMatchingPasswordsAndToken() {
        final PasswordResetConfirmationDto dto = new PasswordResetConfirmationDto();
        dto.setPassword("one-password");
        dto.setRepeatPassword("another-password");

        assertEquals(Set.of("token", "repeatPassword"), fields(validator.validate(dto)));
    }

    private Set<String> fields(final Set<? extends ConstraintViolation<?>> violations) {
        return violations.stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }
}
