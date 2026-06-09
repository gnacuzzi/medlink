export interface MedicLinks {
  self: string;
  appointments?: string;
  exams?: string;
  prescriptions?: string;
  schedules?: string;
}

export interface Medic {
  id: string;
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
  appointmentPrice: string | null;
  links: MedicLinks;
}
