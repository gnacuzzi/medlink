import type { Exam } from "@/src/types/exam";

export function canCommentOnExam(status: Exam["status"]) {
  const normalized = status?.toUpperCase();
  return normalized === "PENDING_DOCTOR" || normalized === "COMPLETED";
}
