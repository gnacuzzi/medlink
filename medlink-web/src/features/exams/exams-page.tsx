"use client";

import Link from "next/link";
import { useEffect, useState } from "react";

import { useCurrentUser } from "@/src/components/auth/session-context";
import { useI18n } from "@/src/components/i18n/i18n-provider";
import { PageSizeSelector } from "@/src/components/pagination/page-size-selector";
import { listExams, resolveCurrentExamContext, type PaginatedCollection } from "@/src/lib/api/exams";
import { fetchManyByHref, getMedic, getPatient } from "@/src/lib/api/prescriptions";
import type { Exam } from "@/src/types/exam";
import type { Medic } from "@/src/types/medic";
import type { Patient } from "@/src/types/patient";

import { EmptyState, PageStatusCard, PrimaryLink, SectionCard } from "@/src/features/prescriptions/ui";
import { pageFromSearchParams, pageSizeFromSearchParams, useUrlListState } from "@/src/lib/hooks/use-url-list-state";

type RelatedMap = Map<string, Medic | Patient>;

function getStatusCopy(status: string | null, role: string | undefined, t: (key: string) => string) {
  if (!status) {
    return t("examsPage.statusUnknown");
  }

  const normalized = status.toUpperCase();
  if (role === "PATIENT") {
    if (normalized === "PENDING_PATIENT") {
      return t("examsPage.statusPatientPendingPatient");
    }
    if (normalized === "PENDING_DOCTOR") {
      return t("examsPage.statusPatientPendingDoctor");
    }
  } else {
    if (normalized === "PENDING_PATIENT") {
      return t("examsPage.statusMedicPendingPatient");
    }
    if (normalized === "PENDING_DOCTOR") {
      return t("examsPage.statusMedicPendingDoctor");
    }
  }

  if (normalized === "COMPLETED") {
    return t("examsPage.statusCompleted");
  }

  return status;
}

export function ExamsPage() {
  const currentUser = useCurrentUser();
  const { t } = useI18n();
  const { searchParams, setParams } = useUrlListState();
  const page = pageFromSearchParams(searchParams);
  const pageSize = pageSizeFromSearchParams(searchParams);
  const [exams, setExams] = useState<PaginatedCollection<Exam> | null>(null);
  const [counterparts, setCounterparts] = useState<RelatedMap>(new Map());
  const [isLoading, setIsLoading] = useState(true);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  useEffect(() => {
    if (!currentUser?.links.resource) {
      setIsLoading(false);
      setErrorMessage(t("examsPage.unavailableDescription"));
      return;
    }

    const role = currentUser.role;
    const resourceHref = currentUser.links.resource;
    let cancelled = false;

    async function loadPage() {
      setIsLoading(true);

      try {
        const context = await resolveCurrentExamContext(resourceHref, role);
        const result = await listExams({
          page,
          pageSize,
          patientId: context.patient?.id,
          medicId: context.medic?.id,
        }, context.patient?.links.exams ?? context.medic?.links.exams);

        const hrefs =
          role === "PATIENT"
            ? result.items.map((item) => item.links.medic).filter(Boolean) as string[]
            : result.items.map((item) => item.links.patient).filter(Boolean) as string[];

        const related = await fetchManyByHref<Medic | Patient>(
          hrefs,
          (role === "PATIENT" ? getMedic : getPatient) as (href: string) => Promise<Medic | Patient>,
        );

        if (cancelled) {
          return;
        }

        setExams(result);
        setCounterparts(related);
        setErrorMessage(null);
      } catch {
        if (!cancelled) {
          setErrorMessage(t("examsPage.unavailableDescription"));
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
  }, [currentUser, page, pageSize, t]);

  if (isLoading) {
    return (
      <PageStatusCard title={t("examsPage.loading")}>
        {t("examsPage.loadingDescription")}
      </PageStatusCard>
    );
  }

  if (errorMessage || !exams) {
    return (
      <PageStatusCard title={t("examsPage.unavailable")}>
        <span className="text-red-600">{errorMessage ?? t("examsPage.unavailableDescription")}</span>
      </PageStatusCard>
    );
  }

  if (exams.items.length === 0) {
    if (currentUser?.role === "PATIENT") {
      return (
        <div className="grid gap-6">
          <div className="flex justify-end">
            <PageSizeSelector label={t("common.itemsPerPage")} onChange={(value) => setParams({ pageSize: value, page: 1 })} value={pageSize} />
          </div>
          <EmptyState
            actionHref={"/appointments/new"}
            actionLabel={t("examsPage.emptyPatientAction")}
            description={t("examsPage.emptyPatientDescription")}
            title={t("examsPage.emptyPatientTitle")}
          />
        </div>
      );
    }

    return (
      <div className="grid gap-6">
        <div className="flex justify-end">
          <PageSizeSelector label={t("common.itemsPerPage")} onChange={(value) => setParams({ pageSize: value, page: 1 })} value={pageSize} />
        </div>
        <EmptyState
          description={t("examsPage.emptyMedicDescription")}
          title={t("examsPage.emptyMedicTitle")}
        />
      </div>
    );
  }

  return (
    <div className="grid gap-6">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <p className="text-sm text-slate-500">{(exams.totalCount === 1
          ? t("examsPage.resultSingular")
          : t("examsPage.results", { count: exams.totalCount }))}</p>
        <div className="flex flex-wrap items-center gap-3">
          {currentUser?.role === "MEDIC" ? (
            <PrimaryLink href="/exams/new">{t("examsPage.new")}</PrimaryLink>
          ) : null}
        </div>
      </div>

      <div className="grid gap-4">
        {exams.items.map((exam) => {
          const relatedHref = currentUser?.role === "PATIENT" ? exam.links.medic : exam.links.patient;
          const related = relatedHref ? counterparts.get(relatedHref) : null;
          const relatedName = related
            ? `${related.firstName} ${related.lastName}`
            : t("examsPage.relatedFallback");

          return (
            <SectionCard key={exam.id} title={exam.type}>
              <div className="flex flex-col gap-5 lg:flex-row lg:items-end lg:justify-between">
                <div className="space-y-3">
                  <div className="flex flex-wrap gap-2">
                    <span className="rounded-full bg-[#e8f1ff] px-3 py-1 text-xs font-semibold text-[#0d47a1]">
                      {getStatusCopy(exam.status, currentUser?.role, t)}
                    </span>
                  </div>
                  <p className="text-sm leading-7 text-slate-600">{exam.description}</p>
                  <p className="text-sm text-slate-500">
                    {currentUser?.role === "PATIENT"
                      ? t("examsPage.medicLabel", { name: relatedName })
                      : t("examsPage.patientLabel", { name: relatedName })}
                  </p>
                </div>

                <Link
                  className="inline-flex items-center justify-center rounded-xl border border-slate-200 bg-white px-4 py-2.5 text-sm font-medium text-slate-700 transition hover:bg-slate-50"
                  href={`/exams/detail?id=${exam.id}`}
                >
                  {t("examsPage.viewDetails")}
                </Link>
              </div>
            </SectionCard>
          );
        })}
      </div>

      <div className="flex items-center justify-between rounded-2xl border border-slate-200 bg-white px-4 py-3 shadow-sm">
        <button
          className="rounded-xl border border-slate-200 px-3 py-2 text-sm text-slate-700 transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
          disabled={!exams.hasPrevious}
          onClick={() => setParams({ page: Math.max(1, page - 1) })}
          type="button"
        >
          {t("examsPage.previous")}
        </button>
        <div className="flex flex-wrap items-center justify-center gap-4">
          <p className="text-sm text-slate-500">
            {t("examsPage.pageIndicator", {
              page: exams.page,
              total: exams.totalPages || 1,
            })}
          </p>
          <PageSizeSelector label={t("common.itemsPerPage")} onChange={(value) => setParams({ pageSize: value, page: 1 })} value={pageSize} />
        </div>
        <button
          className="rounded-xl border border-slate-200 px-3 py-2 text-sm text-slate-700 transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
          disabled={!exams.hasNext}
          onClick={() => setParams({ page: page + 1 })}
          type="button"
        >
          {t("examsPage.next")}
        </button>
      </div>
    </div>
  );
}
