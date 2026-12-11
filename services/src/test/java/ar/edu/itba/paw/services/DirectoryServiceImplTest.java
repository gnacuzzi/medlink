package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.AppointmentService;
import ar.edu.itba.paw.interfaces.MedicService;
import ar.edu.itba.paw.interfaces.PatientService;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.MedicFilter;
import ar.edu.itba.paw.model.PaginatedResult;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.PatientFilter;
import org.junit.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class DirectoryServiceImplTest {
    private final MedicService medicService = mock(MedicService.class);
    private final PatientService patientService = mock(PatientService.class);
    private final AppointmentService appointmentService = mock(AppointmentService.class);
    private final DirectoryServiceImpl directory = new DirectoryServiceImpl(medicService, patientService, appointmentService);

    @Test
    public void medicsUseTheAppointmentQueryOnlyWhenFilteredByPatient() {
        final UUID patientId = UUID.randomUUID();
        final MedicFilter general = new MedicFilter(null, "Cardiology", "lic-1", 2, 25);
        final MedicFilter related = new MedicFilter(patientId, "Cardiology", "lic-1", 2, 25);
        final PaginatedResult<Medic> generalResult = new PaginatedResult<>(List.of(), 2, 25, 0, 0);
        final PaginatedResult<Medic> relatedResult = new PaginatedResult<>(List.of(), 2, 25, 0, 0);
        when(medicService.findAll(general)).thenReturn(generalResult);
        when(appointmentService.findMedicsByPatient(patientId, "Cardiology", "lic-1", 2, 25))
                .thenReturn(relatedResult);

        assertSame(generalResult, directory.findMedics(general));
        assertSame(relatedResult, directory.findMedics(related));
    }

    @Test
    public void patientsUseTheAppointmentQueryOnlyWhenFilteredByMedic() {
        final UUID medicId = UUID.randomUUID();
        final PatientFilter general = new PatientFilter(null, "Pat", "A1", "D1", "OSDE", 3, 10);
        final PatientFilter related = new PatientFilter(medicId, "Pat", "A1", "D1", "OSDE", 3, 10);
        final PaginatedResult<Patient> generalResult = new PaginatedResult<>(List.of(), 3, 10, 0, 0);
        final PaginatedResult<Patient> relatedResult = new PaginatedResult<>(List.of(), 3, 10, 0, 0);
        when(patientService.findAll(general)).thenReturn(generalResult);
        when(appointmentService.findPatientsByMedic(medicId, "Pat", "A1", "D1", "OSDE", null, 3, 10))
                .thenReturn(relatedResult);

        assertSame(generalResult, directory.findPatients(general));
        assertSame(relatedResult, directory.findPatients(related));
    }
}
