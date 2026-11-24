"use client";

import { useSearchParams } from "next/navigation";

import { ExamDetailPage } from "@/src/features/exams/exam-detail-page";

// Detalle por query param (?id=...) para que el sitio sea 100% exportable a estático
// y deep-linkeable sin fallback del servidor.
export default function ExamDetailRoute() {
  const searchParams = useSearchParams();
  const id = searchParams.get("id") ?? "";
  return <ExamDetailPage examId={id} />;
}
