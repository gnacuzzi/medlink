import { MedicDetailPage } from "@/src/features/medics/medic-detail-page";

export default async function MedicDetailRoute({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = await params;
  return <MedicDetailPage medicId={id} />;
}
