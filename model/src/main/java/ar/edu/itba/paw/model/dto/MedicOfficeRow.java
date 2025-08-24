package ar.edu.itba.paw.model.dto;

import java.util.UUID;

/**
 * DTO for MedicOffice persistence - contains only IDs
 */
public class MedicOfficeRow {
    private UUID id;
    private UUID medicId;
    private UUID officeLocationId;

    // Default constructor
    public MedicOfficeRow() {
    }

    // Constructor with required fields
    public MedicOfficeRow(UUID medicId, UUID officeLocationId) {
        this.medicId = medicId;
        this.officeLocationId = officeLocationId;
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getMedicId() {
        return medicId;
    }

    public void setMedicId(UUID medicId) {
        this.medicId = medicId;
    }

    public UUID getOfficeLocationId() {
        return officeLocationId;
    }

    public void setOfficeLocationId(UUID officeLocationId) {
        this.officeLocationId = officeLocationId;
    }
}
