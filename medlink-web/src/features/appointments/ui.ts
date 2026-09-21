import { translateApiFieldErrors } from "@/src/lib/api/validation";

type TranslationFn = (key: string, params?: Record<string, string | number>) => string;

const APPOINTMENT_STATUS_KEYS: Record<string, string> = {
  CANCELED: "appointmentStatus.cancelled",
  CANCELLED: "appointmentStatus.cancelled",
  COMPLETED: "appointmentStatus.completed",
  SCHEDULED: "appointmentStatus.scheduled",
};

const APPOINTMENT_FIELD_ERROR_KEYS: Record<string, Record<string, string>> = {
  appointmentAt: {
    "must not be null": "appointmentForm.pickSlotError",
  },
  medicId: {
    "must not be null": "appointmentForm.partyMissing",
  },
  patientId: {
    "must not be null": "appointmentForm.partyMissing",
  },
  reason: {
    "must not be blank": "appointmentForm.reasonRequired",
  },
};

export function getAppointmentStatusLabel(status: string | null | undefined, t: TranslationFn) {
  if (!status) {
    return "-";
  }

  const key = APPOINTMENT_STATUS_KEYS[status.toUpperCase()];
  return key ? t(key) : status;
}

export function translateAppointmentFieldErrors(
  fieldErrors: Record<string, string>,
  t: TranslationFn,
) {
  return Object.fromEntries(
    Object.entries(fieldErrors).map(([field, message]) => [
      field,
      getAppointmentFieldErrorMessage(field, message, t),
    ]),
  );
}

function getAppointmentFieldErrorMessage(field: string, message: string, t: TranslationFn) {
  const key = APPOINTMENT_FIELD_ERROR_KEYS[field]?.[message.trim().toLowerCase()];
  return key ? t(key) : translateApiFieldErrors({ [field]: message }, t)[field];
}
