export interface CreatePatientPayload {
  idNumber: string;
  firstName: string;
  lastName: string;
  dateOfBirth: string;
  email: string;
  mobile: string;
  coverageName: string;
  coveragePlan: string;
  affiliateNumber: string;
  password: string;
  repeatPassword: string;
}

export interface CreateMedicPayload {
  idNumber: string;
  firstName: string;
  lastName: string;
  dateOfBirth: string;
  email: string;
  mobile: string;
  specialty: string;
  licenseNumber: string;
  password: string;
  repeatPassword: string;
  address: string;
  city: string;
  postalCode: string;
  country: string;
  appointmentDurationMinutes?: number;
  appointmentPrice?: number;
  acceptedCoverageNames?: string[];
}

