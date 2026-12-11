"use client";

import Link from "next/link";
import { useEffect, useState, type FormEvent } from "react";

import { useCurrentUser } from "@/src/components/auth/session-context";
import { useI18n } from "@/src/components/i18n/i18n-provider";
import { PageSizeSelector } from "@/src/components/pagination/page-size-selector";
import { getCurrentMedic } from "@/src/lib/api/resources";
import { apiFetchResponse } from "@/src/lib/api/http";
import type { PatientSummary } from "@/src/types/patient";

import { EmptyState, PageStatusCard, SectionCard } from "@/src/features/prescriptions/ui";
import { enumFromSearchParams, pageFromSearchParams, pageSizeFromSearchParams, useUrlListState, type PageSize } from "@/src/lib/hooks/use-url-list-state";

type PaginatedPatients = {
  items: PatientSummary[];
  totalCount: number;
  page: number;
  totalPages: number;
  hasPrevious: boolean;
  hasNext: boolean;
};

type ViewMode = "MINE" | "ALL";

type PatientFilters = {
  name: string;
  idNumber: string;
  affiliateNumber: string;
  coverageName: string;
};

const FILTER_KEYS = ["name", "idNumber", "affiliateNumber", "coverageName"] as const;

function filtersFromSearchParams(searchParams: URLSearchParams): PatientFilters {
  return {
    name: searchParams.get("name") ?? "",
    idNumber: searchParams.get("idNumber") ?? "",
    affiliateNumber: searchParams.get("affiliateNumber") ?? "",
    coverageName: searchParams.get("coverageName") ?? "",
  };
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

async function listPatients(medicId: string | undefined, filters: PatientFilters, page: number, pageSize: PageSize) {
  const params = new URLSearchParams();
  params.set("page", String(page));
  params.set("pageSize", String(pageSize));

  if (medicId) {
    params.set("medicId", medicId);
  }

  FILTER_KEYS.forEach((key) => {
    const value = filters[key].trim();
    if (value) {
      params.set(key, value);
    }
  });

  const response = await apiFetchResponse<PatientSummary[]>(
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
  const filters = filtersFromSearchParams(searchParams);
  const { name, idNumber, affiliateNumber, coverageName } = filters;
  const activeFilterCount = FILTER_KEYS.filter((key) => filters[key].trim() !== "").length;
  const hasFilters = activeFilterCount > 0;
  const [filtersOpen, setFiltersOpen] = useState(hasFilters);
  const [filterDraft, setFilterDraft] = useState<PatientFilters>(filters);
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

        const result = await listPatients(medicId, { name, idNumber, affiliateNumber, coverageName }, page, pageSize);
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
  }, [affiliateNumber, coverageName, currentUser, idNumber, name, page, pageSize, t, viewMode]);

  function changeViewMode(nextMode: ViewMode) {
    setParams({ view: nextMode, page: 1 });
  }

  function handleSearch(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setParams({
      name: filterDraft.name.trim(),
      idNumber: filterDraft.idNumber.trim(),
      affiliateNumber: filterDraft.affiliateNumber.trim(),
      coverageName: filterDraft.coverageName.trim(),
      page: 1,
    });
  }

  function clearFilters() {
    setFilterDraft({ name: "", idNumber: "", affiliateNumber: "", coverageName: "" });
    setParams({ name: null, idNumber: null, affiliateNumber: null, coverageName: null, page: 1 });
  }

  const filtersToggle = (
    <FiltersToggle
      activeCount={activeFilterCount}
      isOpen={filtersOpen}
      onToggle={() => setFiltersOpen((open) => !open)}
      t={t}
    />
  );

  const filterForm = filtersOpen ? (
    <FilterForm
      filters={filterDraft}
      onChange={(key, value) => setFilterDraft((current) => ({ ...current, [key]: value }))}
      onClear={clearFilters}
      onSubmit={handleSearch}
      t={t}
    />
  ) : null;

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
          <div className="flex flex-wrap items-center gap-3">
            {filtersToggle}
            <PageSizeSelector label={t("common.itemsPerPage")} onChange={(value) => setParams({ pageSize: value, page: 1 })} value={pageSize} />
          </div>
        </div>
        {filterForm}
        {hasFilters ? (
          <>
            <EmptyState
              description={t("patientsPage.emptyFilteredDescription")}
              title={t("patientsPage.emptyFilteredTitle")}
            />
            <div className="flex justify-center">
              <button
                className="inline-flex items-center justify-center rounded-full bg-[#0d47a1] px-6 py-3 text-sm font-semibold text-white transition hover:bg-[#1565c0]"
                onClick={clearFilters}
                type="button"
              >
                {t("patientsPage.clearFiltersAction")}
              </button>
            </div>
          </>
        ) : (
          <>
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
          </>
        )}
      </div>
    );
  }

  return (
    <div className="grid gap-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <ViewModeSelector currentMode={viewMode} onChange={changeViewMode} t={t} />
        {filtersToggle}
      </div>
      {filterForm}
      <p className="text-sm text-slate-500">
        {patients.totalCount === 1
          ? t("patientsPage.resultSingular")
          : t("patientsPage.results", { count: patients.totalCount })}
      </p>

      <div className="grid gap-4">
        {patients.items.map((patient) => (
          <SectionCard key={patient.id} title={`${patient.firstName} ${patient.lastName}`}>
            <div className="flex flex-col gap-5 lg:flex-row lg:items-end lg:justify-between">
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

function FilterForm({
  filters,
  onChange,
  onClear,
  onSubmit,
  t,
}: {
  filters: PatientFilters;
  onChange: (key: keyof PatientFilters, value: string) => void;
  onClear: () => void;
  onSubmit: (event: FormEvent<HTMLFormElement>) => void;
  t: (key: string, values?: Record<string, string | number>) => string;
}) {
  const fields: Array<{ key: keyof PatientFilters; label: string; placeholder: string }> = [
    { key: "name", label: t("patientsPage.nameLabel"), placeholder: t("patientsPage.namePlaceholder") },
    { key: "idNumber", label: t("patientsPage.idNumberLabel"), placeholder: t("patientsPage.idNumberPlaceholder") },
    { key: "affiliateNumber", label: t("patientsPage.affiliateNumberLabel"), placeholder: t("patientsPage.affiliateNumberPlaceholder") },
    { key: "coverageName", label: t("patientsPage.coverageNameLabel"), placeholder: t("patientsPage.coverageNamePlaceholder") },
  ];

  return (
    <form className="rounded-3xl border border-slate-200 bg-white p-5 shadow-sm" id="patient-filters" onSubmit={onSubmit}>
      <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-4">
        {fields.map((field) => (
          <label className="grid gap-2" key={field.key}>
            <span className="text-sm font-medium text-slate-700">{field.label}</span>
            <input
              className="h-11 rounded-xl border border-slate-200 bg-slate-50 px-3 text-sm text-slate-900 outline-none transition focus:border-[#0d47a1] focus:bg-white"
              onChange={(event) => onChange(field.key, event.target.value)}
              placeholder={field.placeholder}
              type="search"
              value={filters[field.key]}
            />
          </label>
        ))}
      </div>
      <div className="mt-4 flex flex-wrap justify-end gap-3">
        <button
          className="inline-flex h-11 items-center justify-center rounded-xl border border-slate-200 bg-white px-4 text-sm font-medium text-slate-700 transition hover:bg-slate-50"
          onClick={onClear}
          type="button"
        >
          {t("patientsPage.clear")}
        </button>
        <button
          className="inline-flex h-11 items-center justify-center rounded-xl bg-[#0d47a1] px-4 text-sm font-medium text-white transition hover:bg-[#1565c0]"
          type="submit"
        >
          {t("patientsPage.search")}
        </button>
      </div>
    </form>
  );
}

function FiltersToggle({
  activeCount,
  isOpen,
  onToggle,
  t,
}: {
  activeCount: number;
  isOpen: boolean;
  onToggle: () => void;
  t: (key: string, values?: Record<string, string | number>) => string;
}) {
  const label = isOpen
    ? t("patientsPage.hideFilters")
    : activeCount > 0
      ? t("patientsPage.showFiltersWithCount", { count: activeCount })
      : t("patientsPage.showFilters");

  return (
    <button
      aria-controls="patient-filters"
      aria-expanded={isOpen}
      className={`inline-flex h-10 items-center justify-center rounded-full border px-4 text-sm font-medium transition ${
        activeCount > 0
          ? "border-[#0d47a1]/40 bg-[#0d47a1]/10 text-[#0d47a1] hover:bg-[#0d47a1]/15"
          : "border-slate-200 bg-white text-slate-700 hover:bg-slate-50"
      }`}
      onClick={onToggle}
      type="button"
    >
      {label}
    </button>
  );
}
