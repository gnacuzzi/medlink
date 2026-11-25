export interface PatientLinks {
  self: string;
  appointments?: string;
  exams?: string;
  prescriptions?: string;
}

export interface Patient {
  id: string;
  etag?: string | null;
  firstName: string;
  lastName: string;
  email: string;
  mobile: string;
  idNumber: string;
  dateOfBirth: string;
  age: number | null;
  coverageName: string;
  coveragePlan: string;
  affiliateNumber: string;
  links: PatientLinks;
}

export type PatientSummary = Pick<Patient, "id" | "firstName" | "lastName" | "links">;
