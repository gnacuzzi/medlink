"use client";

import { useSearchParams } from "next/navigation";

import { PrescriptionRequestDetailPage } from "@/src/features/prescription-requests/prescription-request-detail-page";

// Detalle por query param (?id=...) para que el sitio sea 100% exportable a estático
// y deep-linkeable sin fallback del servidor.
export default function PrescriptionRequestDetailRoute() {
  const searchParams = useSearchParams();
  const id = searchParams.get("id") ?? "";
  return <PrescriptionRequestDetailPage requestId={id} />;
}
