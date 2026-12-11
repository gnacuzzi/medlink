import { apiFetch, apiFetchResponse, apiFetchVersioned, ifMatchHeaders } from "@/src/lib/api/http";
import { toApiPath, withCollectionQuery } from "@/src/lib/api/resources";
import type { AppointmentAvailabilityDay } from "@/src/types/appointment-availability";
import type { Appointment } from "@/src/types/appointment";
import type { Medic } from "@/src/types/medic";
import type { Patient, PatientSummary } from "@/src/types/patient";

export type AppointmentListFilters = {
  medicId?: string;
  patientId?: string;
  from?: string;
  to?: string;
  status?: string;
  descending?: boolean;
  page?: number;
  pageSize?: number;
};

export type AppointmentAvailabilityFilters = {
  medicId: string;
  patientId: string;
  from?: string;
  days?: number;
};

export type CreateAppointmentPayload = {
  medicId?: string;
  patientId?: string;
  appointmentAt?: string;
  reason: string;
};

export type PatientListFilters = {
  medicId?: string;
  affiliateNumber?: string;
  idNumber?: string;
  coverageName?: string;
  page?: number;
  pageSize?: number;
};

export type PaginatedCollection<T> = {
  items: T[];
  totalCount: number;
  page: number;
  pageSize: number;
  totalPages: number;
  hasPrevious: boolean;
  hasNext: boolean;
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

function parseLinkHeader(header: string | null): Record<string, string> {
  if (!header) {
    return {};
  }

  return header.split(",").reduce<Record<string, string>>((acc, entry) => {
    const match = entry.trim().match(/^<([^>]+)>;\s*rel="([^"]+)"$/);
    if (match) {
      acc[match[2]] = match[1];
    }
    return acc;
  }, {});
}

function pageFromUrl(url: string | undefined): number | null {
  if (!url) {
    return null;
  }

  try {
    return Number.parseInt(new URL(url).searchParams.get("page") ?? "", 10) || null;
  } catch {
    return null;
  }
}

function toPaginatedCollection<T>(
  items: T[],
  headers: Headers,
  page: number,
  pageSize: number,
): PaginatedCollection<T> {
  const totalCount = Number.parseInt(headers.get("X-Total-Count") ?? String(items.length), 10) || items.length;
  const links = parseLinkHeader(headers.get("Link"));
  const lastPage = pageFromUrl(links.last) ?? Math.max(1, Math.ceil(totalCount / pageSize));

  return {
    items,
    totalCount,
    page,
    pageSize,
    totalPages: totalCount === 0 ? 0 : lastPage,
    hasPrevious: Boolean(links.prev) || page > 1,
    hasNext: Boolean(links.next) || (lastPage > 0 && page < lastPage),
  };
}

export async function listAppointments(
  filters: AppointmentListFilters = {},
  href?: string,
): Promise<PaginatedCollection<Appointment>> {
  const page = filters.page ?? 1;
  const pageSize = filters.pageSize ?? 10;
  const query = buildQuery({
    medicId: filters.medicId,
    patientId: filters.patientId,
    from: filters.from,
    to: filters.to,
    status: filters.status,
    descending: filters.descending,
    page,
    pageSize,
  });

  const response = await apiFetchResponse<Appointment[]>(withCollectionQuery("/appointments", query, href));
  return toPaginatedCollection(response.data, response.headers, page, pageSize);
}

export function getAppointment(idOrHref: string): Promise<Appointment> {
  const path = idOrHref.includes("/") ? toApiPath(idOrHref) : `/appointments/${idOrHref}`;
  return apiFetchVersioned<Appointment>(path);
}

export async function cancelAppointment(idOrHref: string, etag: Appointment["etag"]): Promise<void> {
  const path = idOrHref.includes("/") ? toApiPath(idOrHref) : `/appointments/${idOrHref}`;
  await apiFetch<unknown>(path, {
    method: "PATCH",
    headers: ifMatchHeaders(etag),
    bodyJson: { status: "CANCELLED" },
  });
}

export function createAppointment(payload: CreateAppointmentPayload): Promise<Appointment> {
  return apiFetch<Appointment>("/appointments", {
    method: "POST",
    bodyJson: payload,
  });
}

export function listAppointmentAvailability(
  filters: AppointmentAvailabilityFilters,
): Promise<AppointmentAvailabilityDay[]> {
  const query = buildQuery({
    medicId: filters.medicId,
    patientId: filters.patientId,
    from: filters.from,
    days: filters.days,
  });

  return apiFetch<AppointmentAvailabilityDay[]>(`/appointments/availability${query}`);
}

export async function listPatients(
  filters: PatientListFilters = {},
): Promise<PaginatedCollection<PatientSummary>> {
  const page = filters.page ?? 1;
  const pageSize = filters.pageSize ?? 10;
  const query = buildQuery({
    medicId: filters.medicId,
    affiliateNumber: filters.affiliateNumber,
    idNumber: filters.idNumber,
    coverageName: filters.coverageName,
    page,
    pageSize,
  });

  const response = await apiFetchResponse<PatientSummary[]>(`/patients${query}`);
  return toPaginatedCollection(response.data, response.headers, page, pageSize);
}

export function getMedic(idOrHref: string): Promise<Medic> {
  const path = idOrHref.includes("/") ? toApiPath(idOrHref) : `/medics/${idOrHref}`;
  return apiFetch<Medic>(path);
}

export function getPatient(idOrHref: string): Promise<Patient | PatientSummary> {
  const path = idOrHref.includes("/") ? toApiPath(idOrHref) : `/patients/${idOrHref}`;
  return apiFetch<Patient | PatientSummary>(path);
}
