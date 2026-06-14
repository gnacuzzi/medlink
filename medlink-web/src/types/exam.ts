export interface ExamLinks {
  self: string;
  appointment?: string;
  patient?: string;
  medic?: string;
  orderFiles?: string[];
  resultFiles?: string[];
}

export interface Exam {
  id: string;
  appointmentId: string | null;
  patientId: string | null;
  medicId: string | null;
  description: string;
  type: string;
  resultResponse: string | null;
  status: string | null;
  orderFolderId: string | null;
  resultFolderId: string | null;
  createdAt: string | null;
  updatedAt: string | null;
  links: ExamLinks;
}
