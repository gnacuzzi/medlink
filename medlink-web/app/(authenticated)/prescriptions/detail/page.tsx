"use client";

import { useSearchParams } from "next/navigation";

import { PrescriptionDetailPage } from "@/src/features/prescriptions/prescription-detail-page";

// Detalle por query param (?id=...) para que el sitio sea 100% exportable a estático
// y deep-linkeable sin fallback del servidor.
export default function PrescriptionDetailRoute() {
  const searchParams = useSearchParams();
  const id = searchParams.get("id") ?? "";
  return <PrescriptionDetailPage prescriptionId={id} />;
}
