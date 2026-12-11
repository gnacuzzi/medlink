package ar.edu.itba.paw.webapp.api.dto;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.Assert.assertFalse;

public class PersonalDataExposureTest {

    @Test
    public void patientCollectionRepresentationOmitsPrivateFields() {
        final Set<String> fields = fieldsOf(PatientSummaryDto.class);

        assertFalse(fields.contains("email"));
        assertFalse(fields.contains("mobile"));
        assertFalse(fields.contains("idNumber"));
        assertFalse(fields.contains("dateOfBirth"));
        assertFalse(fields.contains("coverageName"));
        assertFalse(fields.contains("coveragePlan"));
        assertFalse(fields.contains("affiliateNumber"));
    }

    @Test
    public void medicCollectionRepresentationOmitsPrivateContactAndAddress() {
        final Set<String> fields = fieldsOf(MedicSummaryDto.class);

        assertFalse(fields.contains("email"));
        assertFalse(fields.contains("mobile"));
        assertFalse(fields.contains("address"));
        assertFalse(fields.contains("postalCode"));
    }

    @Test
    public void clinicalRepresentationsOmitInternalFolderIdentifiers() {
        assertFalse(fieldsOf(ExamDto.class).contains("orderFolderId"));
        assertFalse(fieldsOf(ExamDto.class).contains("resultFolderId"));
        assertFalse(fieldsOf(PrescriptionDto.class).contains("prescriptionFolderId"));
    }

    private Set<String> fieldsOf(final Class<?> type) {
        return Arrays.stream(type.getDeclaredFields())
                .map(Field::getName)
                .collect(Collectors.toSet());
    }
}
