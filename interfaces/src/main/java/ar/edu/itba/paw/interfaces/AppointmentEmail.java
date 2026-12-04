package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Appointment;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

public record AppointmentEmail(UUID appointmentId, LocalDateTime appointmentAt, LocalTime duration, String reason,
                               String patientFirstName, String patientLastName, String medicFirstName,
                               String medicLastName, String specialty) {

    public static AppointmentEmail from(final Appointment appointment) {
        final var patient = appointment.getPatient();
        final var medic = appointment.getMedic();
        return new AppointmentEmail(appointment.getId(), appointment.getAppointmentAt(), appointment.getDuration(),
                appointment.getReason(), patient.getFirstName(), patient.getLastName(),
                medic.getFirstName(), medic.getLastName(), medic.getSpecialty());
    }
}
