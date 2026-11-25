export interface PrescriptionLinks {
  self: string;
  appointment?: string;
  patient?: string;
  medic?: string;
  files: string;
  requests?: string;
}

export interface Prescription {
  id: string;
  frequency: string;
  description: string;
  bought: boolean;
  createdAt: string | null;
  updatedAt: string | null;
  links: PrescriptionLinks;
}
