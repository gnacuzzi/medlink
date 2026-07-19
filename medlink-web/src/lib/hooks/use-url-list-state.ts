"use client";

import { useCallback } from "react";
import { usePathname, useRouter, useSearchParams } from "next/navigation";

/**
 * Deep linking: el estado de los listados (página, tabs, filtros) vive en la query string,
 * así el refresh, la historia del browser y los links compartidos funcionan.
 */
export function useUrlListState() {
  const router = useRouter();
  const pathname = usePathname();
  const searchParams = useSearchParams();

  const setParams = useCallback(
    (updates: Record<string, string | number | null | undefined>) => {
      const params = new URLSearchParams(searchParams.toString());

      for (const [key, value] of Object.entries(updates)) {
        const isDefaultPage = key === "page" && (value === 1 || value === "1");
        if (value === null || value === undefined || value === "" || isDefaultPage) {
          params.delete(key);
        } else {
          params.set(key, String(value));
        }
      }

      const query = params.toString();
      router.push(query ? `${pathname}?${query}` : pathname, { scroll: false });
    },
    [router, pathname, searchParams],
  );

  return { searchParams, setParams };
}

export function pageFromSearchParams(searchParams: URLSearchParams): number {
  const raw = Number.parseInt(searchParams.get("page") ?? "1", 10);
  return Number.isNaN(raw) || raw < 1 ? 1 : raw;
}

export function enumFromSearchParams<T extends string>(
  searchParams: URLSearchParams,
  key: string,
  allowed: readonly T[],
  fallback: T,
): T {
  const raw = (searchParams.get(key) ?? "").toUpperCase() as T;
  return allowed.includes(raw) ? raw : fallback;
}
