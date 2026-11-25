import { apiFetch, apiFetchBlob, apiFetchResponse } from "@/src/lib/api/http";
import { getCurrentMedic, getCurrentPatient, getResourceByHref, toApiPath, withCollectionQuery } from "@/src/lib/api/resources";
import type { Appointment } from "@/src/types/appointment";
import type { Medic } from "@/src/types/medic";
import type { Patient, PatientSummary } from "@/src/types/patient";
import type { Prescription } from "@/src/types/prescription";
import type { StoredFile } from "@/src/types/file";

export type PrescriptionListFilters = {
  patientId?: string;
  medicId?: string;
  appointmentId?: string;
  isBought?: boolean;
  page?: number;
  pageSize?: number;
};

export type CreatePrescriptionPayload = {
  patientId?: string;
  medicId?: string;
  appointmentId?: string;
  description: string;
  frequency: string;
  fileIds?: string[];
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
    const trimmed = entry.trim();
    const match = trimmed.match(/^<([^>]+)>;\s*rel="([^"]+)"$/);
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

export async function listPrescriptions(
  filters: PrescriptionListFilters = {},
  href?: string,
): Promise<PaginatedCollection<Prescription>> {
  const page = filters.page ?? 1;
  const pageSize = filters.pageSize ?? 10;
  const query = buildQuery({
    appointmentId: filters.appointmentId,
    patientId: filters.patientId,
    medicId: filters.medicId,
    isBought: filters.isBought,
    page,
    pageSize,
  });

  const response = await apiFetchResponse<Prescription[]>(withCollectionQuery("/prescriptions", query, href));
  return toPaginatedCollection(response.data, response.headers, page, pageSize);
}

export function getPrescription(idOrHref: string): Promise<Prescription> {
  const path = idOrHref.includes("/") ? toApiPath(idOrHref) : `/prescriptions/${idOrHref}`;
  return apiFetch<Prescription>(path);
}

export function getAppointment(idOrHref: string): Promise<Appointment> {
  const path = idOrHref.includes("/") ? toApiPath(idOrHref) : `/appointments/${idOrHref}`;
  return apiFetch<Appointment>(path);
}

export function getPatient(idOrHref: string): Promise<Patient> {
  const path = idOrHref.includes("/") ? toApiPath(idOrHref) : `/patients/${idOrHref}`;
  return apiFetch<Patient>(path);
}

export function getPatientOverview(idOrHref: string): Promise<Patient | PatientSummary> {
  const path = idOrHref.includes("/") ? toApiPath(idOrHref) : `/patients/${idOrHref}`;
  return apiFetch<Patient | PatientSummary>(path);
}

export function getMedic(idOrHref: string): Promise<Medic> {
  const path = idOrHref.includes("/") ? toApiPath(idOrHref) : `/medics/${idOrHref}`;
  return apiFetch<Medic>(path);
}

export async function listPrescriptionFiles(prescriptionId: string, href?: string): Promise<StoredFile[]> {
  const query = buildQuery({ prescriptionId });
  const response = await apiFetchResponse<StoredFile[]>(withCollectionQuery("/files", query, href));
  return response.data;
}

export async function uploadPrescriptionFile(file: File): Promise<StoredFile> {
  const formData = new FormData();
  formData.append("file", file);

  return apiFetch<StoredFile>("/files", {
    method: "POST",
    body: formData,
  });
}

export async function createPrescription(payload: CreatePrescriptionPayload): Promise<Prescription> {
  return apiFetch<Prescription>("/prescriptions", {
    method: "POST",
    bodyJson: payload,
  });
}

export async function listMedicPatients(medicId: string): Promise<PatientSummary[]> {
  const query = buildQuery({ medicId, page: 1, pageSize: 100 });
  const response = await apiFetchResponse<PatientSummary[]>(`/patients${query}`);
  return response.data;
}

export async function resolveCurrentPrescriptionContext(resourceHref: string, role: string) {
  if (role === "PATIENT") {
    const patient = await getCurrentPatient(resourceHref);
    return { patient, medic: null };
  }

  const medic = await getCurrentMedic(resourceHref);
  return { patient: null, medic };
}

export async function fetchBlobFromFile(fileHref: string) {
  const response = await apiFetchBlob(toApiPath(fileHref));
  return {
    blob: response.data,
    headers: response.headers,
  };
}

export async function fetchManyByHref<T>(hrefs: string[], loader: (href: string) => Promise<T>) {
  const uniqueHrefs = Array.from(new Set(hrefs.filter(Boolean)));
  const entries = await Promise.all(
    uniqueHrefs.map(async (href) => [href, await loader(href)] as const),
  );

  return new Map(entries);
}

export { getCurrentMedic, getCurrentPatient, getResourceByHref };
