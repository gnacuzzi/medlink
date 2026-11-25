import { apiFetch, apiFetchResponse, apiFetchVersioned, ifMatchHeaders } from "@/src/lib/api/http";
import { toApiPath } from "@/src/lib/api/resources";
import type { RequestPrescription } from "@/src/types/request-prescription";

export type PrescriptionRequestListFilters = {
  patientId?: string;
  medicId?: string;
  oldPrescriptionId?: string;
  status?: string;
  page?: number;
  pageSize?: number;
};

export type CreatePrescriptionRequestPayload = {
  oldPrescriptionId: string;
  patientReason: string;
};

export type UpdatePrescriptionRequestPayload = {
  status: "APPROVED" | "REJECTED";
  description?: string;
  frequency?: string;
  doctorNotes?: string;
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

export async function listPrescriptionRequests(
  filters: PrescriptionRequestListFilters = {},
): Promise<PaginatedCollection<RequestPrescription>> {
  const page = filters.page ?? 1;
  const pageSize = filters.pageSize ?? 10;
  const query = buildQuery({
    patientId: filters.patientId,
    medicId: filters.medicId,
    oldPrescriptionId: filters.oldPrescriptionId,
    status: filters.status,
    page,
    pageSize,
  });

  const response = await apiFetchResponse<RequestPrescription[]>(`/prescription-requests${query}`);
  return toPaginatedCollection(response.data, response.headers, page, pageSize);
}

export function getPrescriptionRequest(id: string) {
  return apiFetchVersioned<RequestPrescription>(`/prescription-requests/${id}`);
}

export function createPrescriptionRequest(payload: CreatePrescriptionRequestPayload) {
  return apiFetch<RequestPrescription>("/prescription-requests", {
    method: "POST",
    bodyJson: payload,
  });
}

export async function updatePrescriptionRequest(
  idOrHref: string, payload: UpdatePrescriptionRequestPayload, etag: RequestPrescription["etag"],
) {
  const path = idOrHref.includes("/") ? toApiPath(idOrHref) : `/prescription-requests/${idOrHref}`;
  return apiFetchVersioned<RequestPrescription>(path, {
    method: "PATCH",
    headers: ifMatchHeaders(etag),
    bodyJson: payload,
  });
}
