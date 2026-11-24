"use client";

import { useSearchParams } from "next/navigation";

import { ExamCommentPage } from "@/src/features/exams/exam-comment-page";

// Detalle por query param (?id=...) para que el sitio sea 100% exportable a estático
// y deep-linkeable sin fallback del servidor.
export default function ExamCommentRoute() {
  const searchParams = useSearchParams();
  const id = searchParams.get("id") ?? "";
  return <ExamCommentPage examId={id} />;
}
