package ar.edu.itba.paw.webapp.api;

/**
 * Media types versionados del dominio (criterio del profesor: versionar representaciones
 * por negociación de contenido con Accept/Content-Type, nunca por path /v1/...).
 * Cada recurso produce su vendor type v1 y mantiene application/json como fallback.
 */
public final class VndMediaType {

    public static final String API_V1 = "application/vnd.medlink.api.v1+json";
    public static final String PATIENT_V1 = "application/vnd.medlink.patient.v1+json";
    public static final String MEDIC_V1 = "application/vnd.medlink.medic.v1+json";
    public static final String APPOINTMENT_V1 = "application/vnd.medlink.appointment.v1+json";
    public static final String EXAM_V1 = "application/vnd.medlink.exam.v1+json";
    public static final String PRESCRIPTION_V1 = "application/vnd.medlink.prescription.v1+json";
    public static final String PRESCRIPTION_REQUEST_V1 = "application/vnd.medlink.prescription-request.v1+json";
    public static final String SCHEDULE_V1 = "application/vnd.medlink.schedule.v1+json";
    public static final String FILE_V1 = "application/vnd.medlink.file.v1+json";
    public static final String PASSWORD_RESET_REQUEST_V1 = "application/vnd.medlink.password-reset-request.v1+json";
    public static final String PASSWORD_RESET_CONFIRMATION_V1 = "application/vnd.medlink.password-reset-confirmation.v1+json";
    public static final String REFRESH_TOKEN_REQUEST_V1 = "application/vnd.medlink.refresh-token-request.v1+json";

    private VndMediaType() {
    }
}
