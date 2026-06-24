import { PrescriptionRequestDetailPage } from "@/src/features/prescription-requests/prescription-request-detail-page";

export default async function PrescriptionRequestDetailRoute({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = await params;
  return <PrescriptionRequestDetailPage requestId={id} />;
}
