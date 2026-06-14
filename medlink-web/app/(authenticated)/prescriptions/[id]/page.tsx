import { PrescriptionDetailPage } from "@/src/features/prescriptions/prescription-detail-page";

export default async function PrescriptionDetailRoute({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = await params;
  return <PrescriptionDetailPage prescriptionId={id} />;
}
