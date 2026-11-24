export interface MedicStatsLinks {
  self: string;
  medic?: string;
  patients?: string;
  appointments?: string;
  exams?: string;
  prescriptions?: string;
  prescriptionRequests?: string;
  schedules?: string;
}

export interface MedicStats {
  uniquePatientsCount: number;
  upcomingAppointmentsCount: number;
  pendingExamsCount: number;
  pendingPrescriptionRequestsCount: number;
  links: MedicStatsLinks;
}

export interface PatientStatsLinks {
  self: string;
  patient?: string;
  medics?: string;
  appointments?: string;
  exams?: string;
  prescriptions?: string;
  prescriptionRequests?: string;
}

export interface PatientStats {
  uniqueMedicsCount: number;
  upcomingAppointmentsCount: number;
  pendingExamsCount: number;
  activePrescriptionsCount: number;
  links: PatientStatsLinks;
}
