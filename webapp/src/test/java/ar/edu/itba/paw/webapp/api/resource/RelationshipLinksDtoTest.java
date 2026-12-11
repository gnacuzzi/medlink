package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.model.Appointment;
import ar.edu.itba.paw.model.Exam;
import ar.edu.itba.paw.model.Medic;
import ar.edu.itba.paw.model.Patient;
import ar.edu.itba.paw.model.Prescription;
import ar.edu.itba.paw.model.RequestPrescription;
import ar.edu.itba.paw.model.Schedule;
import ar.edu.itba.paw.webapp.api.dto.AppointmentDto;
import ar.edu.itba.paw.webapp.api.dto.ExamDto;
import ar.edu.itba.paw.webapp.api.dto.PrescriptionDto;
import ar.edu.itba.paw.webapp.api.dto.RequestPrescriptionDto;
import ar.edu.itba.paw.webapp.api.dto.ScheduleDto;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Map;
import java.util.UUID;

import static ar.edu.itba.paw.webapp.api.resource.ResourceResponses.json;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class RelationshipLinksDtoTest {

    private static final String API = "http://localhost/paw2025b-09/api/";
    private final Medic medic = new Medic(UUID.randomUUID());
    private final Patient patient = new Patient(UUID.randomUUID());
    private UriInfo uriInfo;

    @Before
    public void setUp() {
        uriInfo = mock(UriInfo.class);
        when(uriInfo.getBaseUriBuilder()).thenAnswer(invocation -> UriBuilder.fromUri(API));
    }

    @Test
    public void appointmentPublishesParticipantLinks() {
        Appointment appointment = appointment();

        AppointmentDto dto = AppointmentDto.fromAppointment(appointment, uriInfo);

        assertLinks(dto, "appointments", appointment.getId(), participantLinks());
    }

    @Test
    public void examPublishesAppointmentAndParticipantLinks() {
        Appointment appointment = appointment();
        Exam exam = new Exam();
        exam.setId(UUID.randomUUID());
        exam.setAppointment(appointment);
        exam.setMedic(medic);
        exam.setPatient(patient);

        ExamDto dto = ExamDto.fromExam(exam, uriInfo);

        assertLinks(dto, "exams", exam.getId(), appointmentAndParticipantLinks(appointment));
    }

    @Test
    public void prescriptionPublishesAppointmentAndParticipantLinks() {
        Appointment appointment = appointment();
        Prescription prescription = prescription();
        prescription.setAppointment(appointment);
        prescription.setMedic(medic);
        prescription.setPatient(patient);

        PrescriptionDto dto = PrescriptionDto.fromPrescription(prescription, uriInfo);

        assertLinks(dto, "prescriptions", prescription.getId(), appointmentAndParticipantLinks(appointment));
    }

    @Test
    public void prescriptionRequestPublishesPrescriptionAndParticipantLinks() {
        Prescription oldPrescription = prescription();
        Prescription newPrescription = prescription();
        RequestPrescription request = new RequestPrescription();
        request.setId(UUID.randomUUID());
        request.setOldPrescription(oldPrescription);
        request.setNewPrescription(newPrescription);
        request.setMedic(medic);
        request.setPatient(patient);

        RequestPrescriptionDto dto = RequestPrescriptionDto.fromRequest(request, uriInfo);

        assertLinks(dto, "prescription-requests", request.getId(), Map.of(
                "oldPrescription", "prescriptions/" + oldPrescription.getId(),
                "newPrescription", "prescriptions/" + newPrescription.getId(),
                "medic", "medics/" + medic.getId(), "patient", "patients/" + patient.getId()));
    }

    @Test
    public void schedulePublishesItsMedicLink() {
        Schedule schedule = new Schedule(medic.getId(), DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(12, 0));
        schedule.setId(UUID.randomUUID());

        ScheduleDto dto = ScheduleDto.fromSchedule(schedule, uriInfo);

        assertLinks(dto, "schedules", schedule.getId(), Map.of("medic", "medics/" + medic.getId()));
    }

    private Appointment appointment() {
        Appointment appointment = new Appointment(medic, patient, LocalDateTime.now().plusDays(1), "Checkup");
        appointment.setId(UUID.randomUUID());
        return appointment;
    }

    private Prescription prescription() {
        Prescription prescription = new Prescription();
        prescription.setId(UUID.randomUUID());
        return prescription;
    }

    private Map<String, String> participantLinks() {
        return Map.of("medic", "medics/" + medic.getId(), "patient", "patients/" + patient.getId());
    }

    private Map<String, String> appointmentAndParticipantLinks(Appointment appointment) {
        return Map.of("appointment", "appointments/" + appointment.getId(),
                "medic", "medics/" + medic.getId(), "patient", "patients/" + patient.getId());
    }

    private void assertLinks(Object dto, String collection, UUID id, Map<String, String> expectedLinks) {
        final String body = json(dto);
        assertTrue(body.contains("\"id\":\"" + id + "\""));
        assertTrue(body.contains("\"self\":\"" + API + collection + "/" + id + "\""));
        assertTrue(body, expectedLinks.entrySet().stream().allMatch(link ->
                body.contains("\"" + link.getKey() + "\":\"" + API + link.getValue() + "\"")));
        assertTrue(body, expectedLinks.keySet().stream().noneMatch(relation ->
                body.contains("\"" + relation + "Id\":")));
    }
}
