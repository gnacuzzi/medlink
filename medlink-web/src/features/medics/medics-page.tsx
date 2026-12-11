"use client";

import Link from "next/link";
import { useEffect, useState, type FormEvent } from "react";

import { useCurrentUser } from "@/src/components/auth/session-context";
import { useI18n } from "@/src/components/i18n/i18n-provider";
import { PageSizeSelector } from "@/src/components/pagination/page-size-selector";
import { getCurrentPatient } from "@/src/lib/api/resources";
import { listMedics } from "@/src/lib/api/medics";
import type { MedicSummary } from "@/src/types/medic";

import { PageStatusCard, SectionCard } from "@/src/features/prescriptions/ui";
import { enumFromSearchParams, pageFromSearchParams, pageSizeFromSearchParams, useUrlListState } from "@/src/lib/hooks/use-url-list-state";

type SearchDraft = {
  specialty: string;
};

type ViewMode = "MINE" | "ALL";

export function MedicsPage() {
  const currentUser = useCurrentUser();
  const { t } = useI18n();
  const { searchParams, setParams } = useUrlListState();
  const page = pageFromSearchParams(searchParams);
  const pageSize = pageSizeFromSearchParams(searchParams);
  const viewMode = enumFromSearchParams(searchParams, "view", ["MINE", "ALL"] as const, "MINE");
  const specialty = searchParams.get("specialty") ?? "";
  const [searchDraft, setSearchDraft] = useState<SearchDraft>({ specialty });
  const [medics, setMedics] = useState<Awaited<ReturnType<typeof listMedics>> | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  useEffect(() => {
    if (currentUser?.role !== "PATIENT") {
      setIsLoading(false);
      setErrorMessage(t("medicsPage.forbidden"));
      return;
    }

    let cancelled = false;

    async function loadPage() {
      setIsLoading(true);

      try {
        let patientId: string | undefined;
        if (viewMode === "MINE") {
          if (!currentUser?.links.resource) {
            throw new Error("Current patient resource unavailable");
          }

          const patient = await getCurrentPatient(currentUser.links.resource);
          patientId = patient.id;
        }

        const result = await listMedics({
          patientId,
          specialty,
          page,
          pageSize,
        });

        if (cancelled) {
          return;
        }

        setMedics(result);
        setErrorMessage(null);
      } catch {
        if (!cancelled) {
          setErrorMessage(t("medicsPage.unavailableDescription"));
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
  }, [currentUser, page, pageSize, specialty, t, viewMode]);

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setParams({ specialty: searchDraft.specialty.trim(), page: 1 });
  }

  function clearFilters() {
    setSearchDraft({ specialty: "" });
    setParams({ specialty: null, page: 1 });
  }

  function changeViewMode(nextMode: ViewMode) {
    setParams({ view: nextMode, page: 1 });
  }

  if (isLoading) {
    return <PageStatusCard title={t("medicsPage.loading")}>{t("medicsPage.loadingDescription")}</PageStatusCard>;
  }

  if (errorMessage || !medics) {
    return (
      <PageStatusCard title={t("medicsPage.unavailable")}>
        <span className="text-red-600">{errorMessage ?? t("medicsPage.unavailableDescription")}</span>
      </PageStatusCard>
    );
  }

  if (medics.items.length === 0) {
    return (
      <div className="grid gap-6">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <ViewModeSelector currentMode={viewMode} onChange={changeViewMode} t={t} />
          <PageSizeSelector label={t("common.itemsPerPage")} onChange={(value) => setParams({ pageSize: value, page: 1 })} value={pageSize} />
        </div>
        <SearchForm
          specialty={searchDraft.specialty}
          onChange={(value) => setSearchDraft({ specialty: value })}
          onClear={clearFilters}
          onSubmit={handleSubmit}
          t={t}
        />
        <section className="rounded-3xl border border-slate-200 bg-white px-6 py-12 text-center shadow-sm">
          <div className="mx-auto flex h-20 w-20 items-center justify-center rounded-full bg-slate-100">
            <svg
              aria-hidden="true"
              className="h-10 w-10 text-slate-400"
              fill="none"
              viewBox="0 0 24 24"
            >
              <path
                d="M9 12h6m-6 4h6m2 5H7a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5.586a1 1 0 0 1 .707.293l5.414 5.414a1 1 0 0 1 .293.707V19a2 2 0 0 1-2 2Z"
                stroke="currentColor"
                strokeLinecap="round"
                strokeLinejoin="round"
                strokeWidth="1.5"
              />
            </svg>
          </div>
          <h2 className="mt-6 text-xl font-semibold text-slate-950">
            {specialty
              ? t("medicsPage.emptyFilteredTitle")
              : viewMode === "MINE"
                ? t("medicsPage.emptyMineTitle")
                : t("medicsPage.emptyAllTitle")}
          </h2>
          <p className="mx-auto mt-3 max-w-md text-sm leading-7 text-slate-600">
            {specialty
              ? t("medicsPage.emptyFilteredDescription")
              : viewMode === "MINE"
                ? t("medicsPage.emptyMineDescription")
                : t("medicsPage.emptyAllDescription")}
          </p>
          {specialty || viewMode === "MINE" ? (
            <button
              className="mt-6 inline-flex items-center justify-center rounded-full bg-[#0d47a1] px-6 py-3 text-sm font-semibold text-white transition hover:bg-[#1565c0]"
              onClick={specialty ? clearFilters : () => changeViewMode("ALL")}
              type="button"
            >
              {specialty ? t("medicsPage.emptyAction") : t("medicsPage.showAllAction")}
            </button>
          ) : null}
        </section>
      </div>
    );
  }

  return (
    <div className="grid gap-6">
      <ViewModeSelector currentMode={viewMode} onChange={changeViewMode} t={t} />
      <SearchForm
        specialty={searchDraft.specialty}
        onChange={(value) => setSearchDraft({ specialty: value })}
        onClear={clearFilters}
        onSubmit={handleSubmit}
        t={t}
      />

      <p className="text-sm text-slate-500">
        {medics.totalCount === 1
          ? t("medicsPage.resultSingular")
          : t("medicsPage.results", { count: medics.totalCount })}
      </p>

      <div className="grid gap-4">
        {medics.items.map((medic) => (
          <MedicCard key={medic.id} medic={medic} viewLabel={t("medicsPage.viewDetails")} />
        ))}
      </div>

      <div className="flex items-center justify-between rounded-2xl border border-slate-200 bg-white px-4 py-3 shadow-sm">
        <button
          className="rounded-xl border border-slate-200 px-3 py-2 text-sm text-slate-700 transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
          disabled={!medics.hasPrevious}
          onClick={() => setParams({ page: Math.max(1, page - 1) })}
          type="button"
        >
          {t("medicsPage.previous")}
        </button>
        <div className="flex flex-wrap items-center justify-center gap-4">
          <p className="text-sm text-slate-500">
            {t("medicsPage.pageIndicator", { page: medics.page, total: medics.totalPages || 1 })}
          </p>
          <PageSizeSelector label={t("common.itemsPerPage")} onChange={(value) => setParams({ pageSize: value, page: 1 })} value={pageSize} />
        </div>
        <button
          className="rounded-xl border border-slate-200 px-3 py-2 text-sm text-slate-700 transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
          disabled={!medics.hasNext}
          onClick={() => setParams({ page: page + 1 })}
          type="button"
        >
          {t("medicsPage.next")}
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
        {t("medicsPage.viewMine")}
      </button>
      <button
        className={`rounded-full px-4 py-2 text-sm font-medium transition ${
          currentMode === "ALL" ? "bg-[#0d47a1] text-white" : "bg-white text-slate-700 hover:bg-slate-50"
        }`}
        onClick={() => onChange("ALL")}
        type="button"
      >
        {t("medicsPage.viewAll")}
      </button>
    </div>
  );
}

function SearchForm({
  specialty,
  onChange,
  onClear,
  onSubmit,
  t,
}: {
  specialty: string;
  onChange: (value: string) => void;
  onClear: () => void;
  onSubmit: (event: FormEvent<HTMLFormElement>) => void;
  t: (key: string, values?: Record<string, string | number>) => string;
}) {
  return (
    <form className="rounded-3xl border border-slate-200 bg-white p-5 shadow-sm" onSubmit={onSubmit}>
      <div className="grid gap-4 md:grid-cols-[minmax(0,1fr)_auto_auto] md:items-end">
        <label className="grid gap-2">
          <span className="text-sm font-medium text-slate-700">{t("medicsPage.specialtyLabel")}</span>
          <input
            className="h-11 rounded-xl border border-slate-200 bg-slate-50 px-3 text-sm text-slate-900 outline-none transition focus:border-[#0d47a1] focus:bg-white"
            onChange={(event) => onChange(event.target.value)}
            placeholder={t("medicsPage.specialtyPlaceholder")}
            type="search"
            value={specialty}
          />
        </label>
        <button
          className="inline-flex h-11 items-center justify-center rounded-xl bg-[#0d47a1] px-4 text-sm font-medium text-white transition hover:bg-[#1565c0]"
          type="submit"
        >
          {t("medicsPage.search")}
        </button>
        <button
          className="inline-flex h-11 items-center justify-center rounded-xl border border-slate-200 bg-white px-4 text-sm font-medium text-slate-700 transition hover:bg-slate-50"
          onClick={onClear}
          type="button"
        >
          {t("medicsPage.clear")}
        </button>
      </div>
    </form>
  );
}

function MedicCard({
  medic,
  viewLabel,
}: {
  medic: MedicSummary;
  viewLabel: string;
}) {
  return (
    <SectionCard title={`${medic.firstName} ${medic.lastName}`}>
      <div className="flex flex-col gap-5 lg:flex-row lg:items-end lg:justify-between">
        <div className="grid gap-3 text-sm text-slate-600 md:grid-cols-2">
          <p>{medic.specialty}</p>
          <p>{medic.licenseNumber}</p>
          <p>{medic.city}</p>
          <p>{medic.name}</p>
        </div>
        <Link
          className="inline-flex items-center justify-center rounded-xl border border-slate-200 bg-white px-4 py-2.5 text-sm font-medium text-slate-700 transition hover:bg-slate-50"
          href={`/medics/detail?id=${medic.id}`}
        >
          {viewLabel}
        </Link>
      </div>
    </SectionCard>
  );
}
