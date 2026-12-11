"use client";

import { useSearchParams } from "next/navigation";

import { PatientDetailPage } from "@/src/features/patients/patient-detail-page";

// Detalle por query param (?id=...) para que el sitio sea 100% exportable a estático
// y deep-linkeable sin fallback del servidor.
export default function PatientDetailRoute() {
  const searchParams = useSearchParams();
  const id = searchParams.get("id") ?? "";
  return <PatientDetailPage patientId={id} />;
}
