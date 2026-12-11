import { apiFetch, apiFetchResponse, apiFetchVersioned, ifMatchHeaders } from "@/src/lib/api/http";
import { getCurrentMedic, getCurrentPatient, toApiPath, withCollectionQuery } from "@/src/lib/api/resources";
import type { Exam } from "@/src/types/exam";
import type { StoredFile } from "@/src/types/file";

export type ExamListFilters = {
  patientId?: string;
  medicId?: string;
  appointmentId?: string;
  type?: string;
  status?: string;
  page?: number;
  pageSize?: number;
};

export type CreateExamPayload = {
  patientId?: string;
  medicId?: string;
  appointmentId?: string;
  description: string;
  type: string;
  orderFileIds?: string[];
};

export type UpdateExamPayload = {
  status?: string;
  resultFileIds?: string[];
  resultComment?: string;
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

export async function listExams(filters: ExamListFilters = {}, href?: string): Promise<PaginatedCollection<Exam>> {
  const page = filters.page ?? 1;
  const pageSize = filters.pageSize ?? 10;
  const query = buildQuery({
    appointmentId: filters.appointmentId,
    patientId: filters.patientId,
    medicId: filters.medicId,
    type: filters.type,
    status: filters.status,
    page,
    pageSize,
  });

  const response = await apiFetchResponse<Exam[]>(withCollectionQuery("/exams", query, href));
  return toPaginatedCollection(response.data, response.headers, page, pageSize);
}

export function getExam(idOrHref: string): Promise<Exam> {
  const path = idOrHref.includes("/") ? toApiPath(idOrHref) : `/exams/${idOrHref}`;
  return apiFetchVersioned<Exam>(path);
}

export function createExam(payload: CreateExamPayload): Promise<Exam> {
  return apiFetch<Exam>("/exams", {
    method: "POST",
    bodyJson: payload,
  });
}

export async function updateExam(idOrHref: string, payload: UpdateExamPayload, etag: Exam["etag"]): Promise<Exam> {
  const path = idOrHref.includes("/") ? toApiPath(idOrHref) : `/exams/${idOrHref}`;
  return apiFetchVersioned<Exam>(path, {
    method: "PATCH",
    headers: ifMatchHeaders(etag),
    bodyJson: payload,
  });
}

export async function listExamFiles(examId: string, role: "order" | "result", href?: string): Promise<StoredFile[]> {
  const query = buildQuery({
    examId,
    role: role.toUpperCase(),
  });
  const response = await apiFetchResponse<StoredFile[]>(withCollectionQuery("/files", query, href));
  return response.data;
}

export async function resolveCurrentExamContext(resourceHref: string, role: string) {
  if (role === "PATIENT") {
    const patient = await getCurrentPatient(resourceHref);
    return { patient, medic: null };
  }

  const medic = await getCurrentMedic(resourceHref);
  return { patient: null, medic };
}
