package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.Prescription;
import ar.edu.itba.paw.model.Appointment;

import java.util.List;
import java.util.UUID;

public interface PrescriptionService {
    Prescription findById(UUID id);

    List<Prescription> findByAppointment(Appointment appointment);

    List<Prescription> findByIsBought(boolean isBought);

    List<Prescription> findAll();

    Prescription create(Appointment appointment, String frequency, String description, byte[] prescriptionFile);

    Prescription update(Prescription prescription);

    void delete(UUID id);
}
