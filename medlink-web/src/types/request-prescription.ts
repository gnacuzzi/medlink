export interface RequestPrescriptionLinks {
  self: string;
  oldPrescription?: string;
  newPrescription?: string;
  patient?: string;
  medic?: string;
}

export interface RequestPrescription {
  id: string;
  etag?: string | null;
  oldPrescriptionId: string | null;
  newPrescriptionId: string | null;
  medicId: string | null;
  patientId: string | null;
  patientReason: string;
  doctorNotes: string | null;
  status: "PENDING" | "APPROVED" | "REJECTED" | string;
  createdAt: string | null;
  updatedAt: string | null;
  links: RequestPrescriptionLinks;
}
