"use client";

import { useSearchParams } from "next/navigation";

import { MedicDetailPage } from "@/src/features/medics/medic-detail-page";

// Detalle por query param (?id=...) para que el sitio sea 100% exportable a estático
// y deep-linkeable sin fallback del servidor.
export default function MedicDetailRoute() {
  const searchParams = useSearchParams();
  const id = searchParams.get("id") ?? "";
  return <MedicDetailPage medicId={id} />;
}
