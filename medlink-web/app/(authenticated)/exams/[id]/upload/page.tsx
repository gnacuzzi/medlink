import { UploadExamResultsPage } from "@/src/features/exams/upload-exam-results-page";

export default async function UploadExamResultsRoute({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = await params;
  return <UploadExamResultsPage examId={id} />;
}
