import { apiFetch } from "@/src/lib/api/http";
import { toApiPath, withCollectionQuery } from "@/src/lib/api/resources";
import type { Schedule } from "@/src/types/schedule";

export type CreateSchedulePayload = {
  medicId?: string;
  weekdays: string[];
  startTime: string;
  endTime: string;
};

function buildQuery(filters: Record<string, string | number | boolean | undefined>) {
  const params = new URLSearchParams();

  Object.entries(filters).forEach(([key, value]) => {
    if (value === undefined || value === null || value === "") {
      return;
    }

    params.set(key, String(value));
  });

  const query = params.toString();
  return query ? `?${query}` : "";
}

export function listSchedules(medicId: string, href?: string): Promise<Schedule[]> {
  const query = buildQuery({ medicId });
  return apiFetch<Schedule[]>(withCollectionQuery("/schedules", query, href));
}

export function createSchedules(payload: CreateSchedulePayload): Promise<Schedule[]> {
  return apiFetch<Schedule[]>("/schedules/batch", {
    method: "POST",
    bodyJson: payload,
  });
}

export function deleteSchedule(id: string, href?: string): Promise<void> {
  return apiFetch<void>(href ? toApiPath(href) : `/schedules/${id}`, {
    method: "DELETE",
  });
}

export function deleteScheduleSlot(id: string, slotStartTime: string, href?: string): Promise<void> {
  const query = buildQuery({ slotStartTime });
  return apiFetch<void>(withCollectionQuery(`/schedules/${id}`, query, href), {
    method: "DELETE",
  });
}
