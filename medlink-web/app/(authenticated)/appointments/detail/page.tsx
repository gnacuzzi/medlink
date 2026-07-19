"use client";

import { useSearchParams } from "next/navigation";

import { AppointmentDetailPage } from "@/src/features/appointments/appointment-detail-page";

// Detalle por query param (?id=...) para que el sitio sea 100% exportable a estático
// y deep-linkeable sin fallback del servidor.
export default function AppointmentDetailRoute() {
  const searchParams = useSearchParams();
  const id = searchParams.get("id") ?? "";
  return <AppointmentDetailPage appointmentId={id} />;
}
