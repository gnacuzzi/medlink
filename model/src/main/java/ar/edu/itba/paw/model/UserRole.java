package ar.edu.itba.paw.model;

/**
 * Enum representing the role of a user in the system
 */
public enum UserRole {
    MEDIC("medic"),
    PATIENT("patient");

    private final String value;

    UserRole(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static UserRole fromString(String text) {
        for (UserRole role : UserRole.values()) {
            if (role.value.equalsIgnoreCase(text)) {
                return role;
            }
        }
        throw new IllegalArgumentException("No constant with text " + text + " found");
    }
}
