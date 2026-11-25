export interface MedicLinks {
  self: string;
  appointments?: string;
  exams?: string;
  prescriptions?: string;
  schedules?: string;
}

export interface Medic {
  id: string;
  etag?: string | null;
  firstName: string;
  lastName: string;
  email: string;
  mobile: string;
  licenseNumber: string;
  specialty: string;
  name: string | null;
  address: string;
  city: string;
  postalCode: string;
  country: string;
  appointmentDurationMinutes: number | null;
  appointmentPrice: string | number | null;
  acceptedCoverageNames?: string[];
  links: MedicLinks;
}

export interface MedicSummary {
  id: string;
  firstName: string;
  lastName: string;
  licenseNumber: string;
  specialty: string;
  name: string | null;
  city: string;
  country: string;
  appointmentDurationMinutes: number | null;
  appointmentPrice: string | number | null;
  links: Pick<MedicLinks, "self" | "schedules">;
}
