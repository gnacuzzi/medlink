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
import static org.junit.Assert.assertTrue;

public class TokenRequestDtoValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeClass
    public static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterClass
    public static void closeValidator() {
        validatorFactory.close();
    }

    @Test
    public void missingCredentialsReportsEmailAndPasswordTogether() {
        // 1. Precondiciones
        final TokenRequestDto request = new TokenRequestDto();

        // 2. Una única invocación al objeto bajo prueba
        final Set<ConstraintViolation<TokenRequestDto>> violations = validator.validate(request);

        // 3. Postcondiciones
        assertEquals(Set.of("email", "password"), fields(violations));
    }

    @Test
    public void refreshOnlyRequestIsValid() {
        // 1. Precondiciones
        final TokenRequestDto request = new TokenRequestDto();
        request.setRefreshToken("refresh-token");

        // 2. Una única invocación al objeto bajo prueba
        final Set<ConstraintViolation<TokenRequestDto>> violations = validator.validate(request);

        // 3. Postcondiciones
        assertTrue(violations.isEmpty());
    }

    @Test
    public void mixedLoginAndRefreshRequestIsRejectedAsAmbiguous() {
        // 1. Precondiciones
        final TokenRequestDto request = new TokenRequestDto();
        request.setEmail("medic@example.com");
        request.setPassword("secret");
        request.setRefreshToken("refresh-token");

        // 2. Una única invocación al objeto bajo prueba
        final Set<ConstraintViolation<TokenRequestDto>> violations = validator.validate(request);

        // 3. Postcondiciones
        assertEquals(Set.of("form"), fields(violations));
    }

    private Set<String> fields(final Set<ConstraintViolation<TokenRequestDto>> violations) {
        return violations.stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }
}
