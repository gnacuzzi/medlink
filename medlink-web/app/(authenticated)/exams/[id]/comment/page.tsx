import { ExamCommentPage } from "@/src/features/exams/exam-comment-page";

export default async function ExamCommentRoute({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = await params;
  return <ExamCommentPage examId={id} />;
}
