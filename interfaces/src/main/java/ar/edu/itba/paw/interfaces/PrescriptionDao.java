package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.dto.PrescriptionRow;
import ar.edu.itba.paw.model.Appointment;

import java.util.List;
import java.util.UUID;

public interface PrescriptionDao {
    PrescriptionRow findById(UUID id);

    List<PrescriptionRow> findByAppointment(Appointment appointment);

    List<PrescriptionRow> findByIsBought(boolean isBought);

    List<PrescriptionRow> findAll();

    PrescriptionRow create(Appointment appointment, String frequency, String description, byte[] prescriptionFile);

    PrescriptionRow update(PrescriptionRow prescriptionRow);

    void delete(UUID id);
}
