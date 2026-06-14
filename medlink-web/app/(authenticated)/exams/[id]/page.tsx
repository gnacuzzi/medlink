import { ExamDetailPage } from "@/src/features/exams/exam-detail-page";

export default async function ExamDetailRoute({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = await params;
  return <ExamDetailPage examId={id} />;
}
