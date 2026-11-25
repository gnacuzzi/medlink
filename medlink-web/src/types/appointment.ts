export interface AppointmentLinks {
  self: string;
  medic?: string;
  patient?: string;
  exams?: string;
  prescriptions?: string;
}

export interface Appointment {
  id: string;
  etag?: string | null;
  appointmentAt: string | null;
  reason: string;
  durationMinutes: number | null;
  status: string | null;
  createdAt: string | null;
  updatedAt: string | null;
  medicId: string | null;
  medicName: string | null;
  patientId: string | null;
  patientName: string | null;
  links: AppointmentLinks;
}
