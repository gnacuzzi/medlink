import { PatientDetailPage } from "@/src/features/patients/patient-detail-page";

export default async function PatientDetailRoute({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = await params;
  return <PatientDetailPage patientId={id} />;
}
