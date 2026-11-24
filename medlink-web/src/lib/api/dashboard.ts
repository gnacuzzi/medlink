import { apiFetch } from "@/src/lib/api/http";
import { toApiPath } from "@/src/lib/api/resources";
import type { MedicStats, PatientStats } from "@/src/types/dashboard";

export function getMedicStats(resourceHrefOrId: string): Promise<MedicStats> {
  const path = resourceHrefOrId.includes("/")
    ? `${toApiPath(resourceHrefOrId)}/stats`
    : `/medics/${resourceHrefOrId}/stats`;
  return apiFetch<MedicStats>(path);
}

export function getPatientStats(resourceHrefOrId: string): Promise<PatientStats> {
  const path = resourceHrefOrId.includes("/")
    ? `${toApiPath(resourceHrefOrId)}/stats`
    : `/patients/${resourceHrefOrId}/stats`;
  return apiFetch<PatientStats>(path);
}
