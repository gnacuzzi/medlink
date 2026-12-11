import { apiFetchResponse } from "@/src/lib/api/http";
import type { MedicSummary } from "@/src/types/medic";

export type MedicListFilters = {
  patientId?: string;
  specialty?: string;
  licenseNumber?: string;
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

export async function listMedics(filters: MedicListFilters = {}): Promise<PaginatedCollection<MedicSummary>> {
  const page = filters.page ?? 1;
  const pageSize = filters.pageSize ?? 10;
  const query = buildQuery({
    patientId: filters.patientId,
    specialty: filters.specialty,
    licenseNumber: filters.licenseNumber,
    page,
    pageSize,
  });

  const response = await apiFetchResponse<MedicSummary[]>(`/medics${query}`);
  return toPaginatedCollection(response.data, response.headers, page, pageSize);
}
