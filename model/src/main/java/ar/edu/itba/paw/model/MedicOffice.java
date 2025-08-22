package ar.edu.itba.paw.model;

import java.util.UUID;

/**
 * Model representing the relationship between medics and their office locations
 */
public class MedicOffice {
    private UUID id;
    private User medic;
    private MedicOfficeLocation officeLocation;

    // Default constructor
    public MedicOffice() {
    }

    // Constructor with required fields
    public MedicOffice(User medic, MedicOfficeLocation officeLocation) {
        this.medic = medic;
        this.officeLocation = officeLocation;
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public User getMedic() {
        return medic;
    }

    public void setMedic(User medic) {
        this.medic = medic;
    }

    public MedicOfficeLocation getOfficeLocation() {
        return officeLocation;
    }

    public void setOfficeLocation(MedicOfficeLocation officeLocation) {
        this.officeLocation = officeLocation;
    }
}
