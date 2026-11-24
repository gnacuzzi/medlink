"use client";

import { useSearchParams } from "next/navigation";

import { UploadExamResultsPage } from "@/src/features/exams/upload-exam-results-page";

// Detalle por query param (?id=...) para que el sitio sea 100% exportable a estático
// y deep-linkeable sin fallback del servidor.
export default function UploadExamResultsRoute() {
  const searchParams = useSearchParams();
  const id = searchParams.get("id") ?? "";
  return <UploadExamResultsPage examId={id} />;
}
