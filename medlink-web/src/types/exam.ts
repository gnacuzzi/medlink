export interface ExamLinks {
  self: string;
  appointment?: string;
  patient?: string;
  medic?: string;
  orderFiles: string;
  resultFiles: string;
}

export interface Exam {
  id: string;
  etag?: string | null;
  appointmentId: string | null;
  patientId: string | null;
  medicId: string | null;
  description: string;
  type: string;
  resultResponse: string | null;
  status: string | null;
  createdAt: string | null;
  updatedAt: string | null;
  links: ExamLinks;
}
