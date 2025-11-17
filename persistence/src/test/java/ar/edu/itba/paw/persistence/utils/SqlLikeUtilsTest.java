package ar.edu.itba.paw.persistence.utils;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for SqlLikeUtils to ensure proper escaping of SQL LIKE special characters.
 */
public class SqlLikeUtilsTest {

    @Test
    public void testEscapeLikePattern_NormalString() {
        String result = SqlLikeUtils.escapeLikePattern("test");
        assertEquals("%test%", result);
    }

    @Test
    public void testEscapeLikePattern_WithPercent() {
        String result = SqlLikeUtils.escapeLikePattern("test%");
        assertEquals("%test\\%%", result);
    }

    @Test
    public void testEscapeLikePattern_WithUnderscore() {
        String result = SqlLikeUtils.escapeLikePattern("test_value");
        assertEquals("%test\\_value%", result);
    }

    @Test
    public void testEscapeLikePattern_WithBackslash() {
        String result = SqlLikeUtils.escapeLikePattern("test\\value");
        assertEquals("%test\\\\value%", result);
    }

    @Test
    public void testEscapeLikePattern_WithAllSpecialChars() {
        String result = SqlLikeUtils.escapeLikePattern("test%_\\value");
        assertEquals("%test\\%\\_\\\\value%", result);
    }

    @Test
    public void testEscapeLikePattern_MultiplePercents() {
        String result = SqlLikeUtils.escapeLikePattern("%%test%%");
        assertEquals("%\\%\\%test\\%\\%%", result);
    }

    @Test
    public void testEscapeLikePattern_MultipleUnderscores() {
        String result = SqlLikeUtils.escapeLikePattern("__test__");
        assertEquals("%\\_\\_test\\_\\_%", result);
    }

    @Test
    public void testEscapeLikePattern_WithWhitespace() {
        String result = SqlLikeUtils.escapeLikePattern("  test  ");
        assertEquals("%test%", result);
    }

    @Test
    public void testEscapeLikePattern_WithUppercase() {
        String result = SqlLikeUtils.escapeLikePattern("TEST");
        assertEquals("%test%", result);
    }

    @Test
    public void testEscapeLikePattern_NullInput() {
        String result = SqlLikeUtils.escapeLikePattern(null);
        assertNull(result);
    }

    @Test
    public void testEscapeLikePattern_EmptyString() {
        String result = SqlLikeUtils.escapeLikePattern("");
        assertEquals("%%", result);
    }

    @Test
    public void testEscapeLikePattern_OnlyWhitespace() {
        String result = SqlLikeUtils.escapeLikePattern("   ");
        assertEquals("%%", result);
    }

    @Test
    public void testEscapeLikePattern_RealWorldExample_Email() {
        // Simulating a user searching for "user%@example.com"
        String result = SqlLikeUtils.escapeLikePattern("user%@example.com");
        assertEquals("%user\\%@example.com%", result);
    }

    @Test
    public void testEscapeLikePattern_RealWorldExample_Specialty() {
        // Simulating a specialty with special chars
        String result = SqlLikeUtils.escapeLikePattern("Cardio_vascular");
        assertEquals("%cardio\\_vascular%", result);
    }

    @Test
    public void testEscapeLikePattern_SQLInjectionAttempt() {
        // Simulating a malicious input trying to match everything
        String result = SqlLikeUtils.escapeLikePattern("%' OR '1'='1");
        assertEquals("%\\%' or '1'='1%", result);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testConstructor_ThrowsException() {
        // Use reflection to test private constructor
        try {
            java.lang.reflect.Constructor<SqlLikeUtils> constructor = 
                SqlLikeUtils.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            constructor.newInstance();
        } catch (java.lang.reflect.InvocationTargetException e) {
            throw (RuntimeException) e.getCause();
        } catch (Exception e) {
            fail("Unexpected exception: " + e.getMessage());
        }
    }
}
