"use client";

import Link from "next/link";
import { useEffect, useState } from "react";

import { useCurrentUser } from "@/src/components/auth/session-context";
import { useI18n } from "@/src/components/i18n/i18n-provider";
import { PageSizeSelector } from "@/src/components/pagination/page-size-selector";
import { getCurrentMedic } from "@/src/lib/api/resources";
import { apiFetchResponse } from "@/src/lib/api/http";
import type { Patient } from "@/src/types/patient";

import { EmptyState, PageStatusCard, SectionCard } from "@/src/features/prescriptions/ui";
import { enumFromSearchParams, pageFromSearchParams, pageSizeFromSearchParams, useUrlListState, type PageSize } from "@/src/lib/hooks/use-url-list-state";

type PaginatedPatients = {
  items: Patient[];
  totalCount: number;
  page: number;
  totalPages: number;
  hasPrevious: boolean;
  hasNext: boolean;
};

type ViewMode = "MINE" | "ALL";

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

async function listPatients(medicId: string | undefined, page: number, pageSize: PageSize) {
  const params = new URLSearchParams();
  params.set("page", String(page));
  params.set("pageSize", String(pageSize));

  if (medicId) {
    params.set("medicId", medicId);
  }

  const response = await apiFetchResponse<Patient[]>(
    `/patients?${params.toString()}`,
  );
  const links = parseLinkHeader(response.headers.get("Link"));
  const totalCount = Number.parseInt(response.headers.get("X-Total-Count") ?? String(response.data.length), 10) || response.data.length;
  const totalPages = pageFromUrl(links.last) ?? Math.max(1, Math.ceil(totalCount / pageSize));

  return {
    items: response.data,
    totalCount,
    page,
    totalPages: totalCount === 0 ? 0 : totalPages,
    hasPrevious: Boolean(links.prev) || page > 1,
    hasNext: Boolean(links.next) || (totalPages > 0 && page < totalPages),
  } satisfies PaginatedPatients;
}

export function PatientsPage() {
  const currentUser = useCurrentUser();
  const { t } = useI18n();
  const { searchParams, setParams } = useUrlListState();
  const page = pageFromSearchParams(searchParams);
  const pageSize = pageSizeFromSearchParams(searchParams);
  const viewMode = enumFromSearchParams(searchParams, "view", ["MINE", "ALL"] as const, "MINE");
  const [patients, setPatients] = useState<PaginatedPatients | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  useEffect(() => {
    if (currentUser?.role !== "MEDIC") {
      setIsLoading(false);
      setErrorMessage(t("patientsPage.forbidden"));
      return;
    }

    if (!currentUser?.links.resource) {
      setIsLoading(false);
      setErrorMessage(t("patientsPage.unavailableDescription"));
      return;
    }

    const role = currentUser.role;
    const resourceHref = currentUser.links.resource;
    let cancelled = false;

    async function loadPage() {
      setIsLoading(true);

      try {
        let medicId: string | undefined;

        if (viewMode === "MINE") {
          const medic = await getCurrentMedic(resourceHref);
          medicId = medic.id;
        }

        const result = await listPatients(medicId, page, pageSize);
        if (cancelled) {
          return;
        }
        setPatients(result);
        setErrorMessage(null);
      } catch {
        if (!cancelled) {
          setErrorMessage(t("patientsPage.unavailableDescription"));
        }
      } finally {
        if (!cancelled) {
          setIsLoading(false);
        }
      }
    }

    void loadPage();

    return () => {
      cancelled = true;
    };
  }, [currentUser, page, pageSize, t, viewMode]);

  function changeViewMode(nextMode: ViewMode) {
    setParams({ view: nextMode, page: 1 });
  }

  if (isLoading) {
    return <PageStatusCard title={t("patientsPage.loading")}>{t("patientsPage.loadingDescription")}</PageStatusCard>;
  }

  if (errorMessage || !patients) {
    return (
      <PageStatusCard title={t("patientsPage.unavailable")}>
        <span className="text-red-600">{errorMessage ?? t("patientsPage.unavailableDescription")}</span>
      </PageStatusCard>
    );
  }

  if (patients.items.length === 0) {
    return (
      <div className="grid gap-6">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <ViewModeSelector currentMode={viewMode} onChange={changeViewMode} t={t} />
          <PageSizeSelector label={t("common.itemsPerPage")} onChange={(value) => setParams({ pageSize: value, page: 1 })} value={pageSize} />
        </div>
        <EmptyState
          actionHref={viewMode === "MINE" ? "/appointments/new" : undefined}
          actionLabel={viewMode === "MINE" ? t("patientsPage.emptyAction") : undefined}
          description={viewMode === "MINE" ? t("patientsPage.emptyMineDescription") : t("patientsPage.emptyAllDescription")}
          title={viewMode === "MINE" ? t("patientsPage.emptyMineTitle") : t("patientsPage.emptyAllTitle")}
        />
        {viewMode === "MINE" ? (
          <div className="flex justify-center">
            <button
              className="inline-flex items-center justify-center rounded-full bg-[#0d47a1] px-6 py-3 text-sm font-semibold text-white transition hover:bg-[#1565c0]"
              onClick={() => changeViewMode("ALL")}
              type="button"
            >
              {t("patientsPage.showAllAction")}
            </button>
          </div>
        ) : null}
      </div>
    );
  }

  return (
    <div className="grid gap-6">
      <ViewModeSelector currentMode={viewMode} onChange={changeViewMode} t={t} />
      <p className="text-sm text-slate-500">{t("patientsPage.results", { count: patients.totalCount })}</p>

      <div className="grid gap-4">
        {patients.items.map((patient) => (
          <SectionCard key={patient.id} title={`${patient.firstName} ${patient.lastName}`}>
            <div className="flex flex-col gap-5 lg:flex-row lg:items-end lg:justify-between">
              <div className="grid gap-3 text-sm text-slate-600 md:grid-cols-2">
                <p>{t("patientsPage.age", { age: patient.age ?? "-" })}</p>
                <p>{patient.email}</p>
                <p>{patient.coverageName}</p>
                <p>{patient.mobile}</p>
              </div>
              <Link
                className="inline-flex items-center justify-center rounded-xl border border-slate-200 bg-white px-4 py-2.5 text-sm font-medium text-slate-700 transition hover:bg-slate-50"
                href={`/patients/detail?id=${patient.id}`}
              >
                {t("patientsPage.viewDetails")}
              </Link>
            </div>
          </SectionCard>
        ))}
      </div>

      <div className="flex items-center justify-between rounded-2xl border border-slate-200 bg-white px-4 py-3 shadow-sm">
        <button
          className="rounded-xl border border-slate-200 px-3 py-2 text-sm text-slate-700 transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
          disabled={!patients.hasPrevious}
          onClick={() => setParams({ page: Math.max(1, page - 1) })}
          type="button"
        >
          {t("patientsPage.previous")}
        </button>
        <div className="flex flex-wrap items-center justify-center gap-4">
          <p className="text-sm text-slate-500">
            {t("patientsPage.pageIndicator", { page: patients.page, total: patients.totalPages || 1 })}
          </p>
          <PageSizeSelector label={t("common.itemsPerPage")} onChange={(value) => setParams({ pageSize: value, page: 1 })} value={pageSize} />
        </div>
        <button
          className="rounded-xl border border-slate-200 px-3 py-2 text-sm text-slate-700 transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
          disabled={!patients.hasNext}
          onClick={() => setParams({ page: page + 1 })}
          type="button"
        >
          {t("patientsPage.next")}
        </button>
      </div>
    </div>
  );
}

function ViewModeSelector({
  currentMode,
  onChange,
  t,
}: {
  currentMode: ViewMode;
  onChange: (mode: ViewMode) => void;
  t: (key: string, values?: Record<string, string | number>) => string;
}) {
  return (
    <div className="flex flex-wrap gap-2">
      <button
        className={`rounded-full px-4 py-2 text-sm font-medium transition ${
          currentMode === "MINE" ? "bg-[#0d47a1] text-white" : "bg-white text-slate-700 hover:bg-slate-50"
        }`}
        onClick={() => onChange("MINE")}
        type="button"
      >
        {t("patientsPage.viewMine")}
      </button>
      <button
        className={`rounded-full px-4 py-2 text-sm font-medium transition ${
          currentMode === "ALL" ? "bg-[#0d47a1] text-white" : "bg-white text-slate-700 hover:bg-slate-50"
        }`}
        onClick={() => onChange("ALL")}
        type="button"
      >
        {t("patientsPage.viewAll")}
      </button>
    </div>
  );
}
