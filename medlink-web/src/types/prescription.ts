export interface PrescriptionLinks {
  self: string;
  appointment?: string;
  patient?: string;
  medic?: string;
  files?: string[];
  requests?: string;
}

export interface Prescription {
  id: string;
  appointmentId: string | null;
  patientId: string | null;
  medicId: string | null;
  frequency: string;
  description: string;
  bought: boolean;
  prescriptionFolderId: string | null;
  createdAt: string | null;
  updatedAt: string | null;
  links: PrescriptionLinks;
}
