"use client";

import Link from "next/link";
import { useEffect, useState } from "react";

import { useCurrentUser } from "@/src/components/auth/session-context";
import { useI18n } from "@/src/components/i18n/i18n-provider";
import { PageSizeSelector } from "@/src/components/pagination/page-size-selector";
import {
  fetchManyByHref,
  getMedic,
  getPatient,
  listPrescriptions,
  resolveCurrentPrescriptionContext,
  type PaginatedCollection,
} from "@/src/lib/api/prescriptions";
import type { Medic } from "@/src/types/medic";
import type { Patient } from "@/src/types/patient";
import type { Prescription } from "@/src/types/prescription";

import { EmptyState, PageStatusCard, PrimaryLink, SectionCard } from "@/src/features/prescriptions/ui";
import { pageFromSearchParams, pageSizeFromSearchParams, useUrlListState } from "@/src/lib/hooks/use-url-list-state";

type RelatedMap = Map<string, Medic | Patient>;

export function PrescriptionsPage() {
  const currentUser = useCurrentUser();
  const { t } = useI18n();
  const { searchParams, setParams } = useUrlListState();
  const page = pageFromSearchParams(searchParams);
  const pageSize = pageSizeFromSearchParams(searchParams);
  const [prescriptions, setPrescriptions] = useState<PaginatedCollection<Prescription> | null>(null);
  const [counterparts, setCounterparts] = useState<RelatedMap>(new Map());
  const [isLoading, setIsLoading] = useState(true);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  useEffect(() => {
    if (!currentUser?.links.resource) {
      setIsLoading(false);
      setErrorMessage(t("prescriptionsPage.unavailableDescription"));
      return;
    }

    const role = currentUser.role;
    const resourceHref = currentUser.links.resource;
    let cancelled = false;

    async function loadPage() {
      setIsLoading(true);

      try {
        const context = await resolveCurrentPrescriptionContext(resourceHref, role);
        const result = await listPrescriptions({
          page,
          pageSize,
          patientId: context.patient?.id,
          medicId: context.medic?.id,
        }, context.patient?.links.prescriptions ?? context.medic?.links.prescriptions);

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

        setPrescriptions(result);
        setCounterparts(related);
        setErrorMessage(null);
      } catch {
        if (!cancelled) {
          setErrorMessage(t("prescriptionsPage.unavailableDescription"));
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
      <PageStatusCard title={t("prescriptionsPage.loading")}>
        {t("prescriptionsPage.loadingDescription")}
      </PageStatusCard>
    );
  }

  if (errorMessage || !prescriptions) {
    return (
      <PageStatusCard title={t("prescriptionsPage.unavailable")}>
        <span className="text-red-600">{errorMessage ?? t("prescriptionsPage.unavailableDescription")}</span>
      </PageStatusCard>
    );
  }

  if (prescriptions.items.length === 0) {
    if (currentUser?.role === "PATIENT") {
      return (
        <div className="grid gap-6">
          <div className="flex justify-end">
            <PageSizeSelector label={t("common.itemsPerPage")} onChange={(value) => setParams({ pageSize: value, page: 1 })} value={pageSize} />
          </div>
          <EmptyState
            actionHref={"/appointments/new"}
            actionLabel={t("prescriptionsPage.emptyPatientAction")}
            description={t("prescriptionsPage.emptyPatientDescription")}
            title={t("prescriptionsPage.emptyPatientTitle")}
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
          description={t("prescriptionsPage.emptyMedicDescription")}
          title={t("prescriptionsPage.emptyMedicTitle")}
        />
      </div>
    );
  }

  return (
    <div className="grid gap-6">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <p className="text-sm text-slate-500">
            {(prescriptions.totalCount === 1
          ? t("prescriptionsPage.resultSingular")
          : t("prescriptionsPage.results", { count: prescriptions.totalCount }))}
          </p>
        </div>
        <div className="flex flex-wrap items-center gap-3">
          {currentUser?.role === "MEDIC" ? (
            <PrimaryLink href="/prescriptions/new">{t("prescriptionsPage.new")}</PrimaryLink>
          ) : null}
        </div>
      </div>

      <div className="grid gap-4">
        {prescriptions.items.map((prescription) => {
          const relatedHref =
            currentUser?.role === "PATIENT" ? prescription.links.medic : prescription.links.patient;
          const related = relatedHref ? counterparts.get(relatedHref) : null;
          const relatedName = related
            ? `${related.firstName} ${related.lastName}`
            : t("prescriptionsPage.relatedFallback");

          return (
            <SectionCard key={prescription.id} title={prescription.description}>
              <div className="flex flex-col gap-5 lg:flex-row lg:items-end lg:justify-between">
                <div className="space-y-3">
                  <div className="flex flex-wrap gap-2">
                    <span className="rounded-full bg-[#e8f1ff] px-3 py-1 text-xs font-semibold text-[#0d47a1]">
                      {prescription.frequency}
                    </span>
                  </div>
                  <p className="text-sm leading-7 text-slate-600">{prescription.description}</p>
                  <p className="text-sm text-slate-500">
                    {currentUser?.role === "PATIENT"
                      ? t("prescriptionsPage.medicLabel", { name: relatedName })
                      : t("prescriptionsPage.patientLabel", { name: relatedName })}
                  </p>
                </div>

                <Link
                  className="inline-flex items-center justify-center rounded-xl border border-slate-200 bg-white px-4 py-2.5 text-sm font-medium text-slate-700 transition hover:bg-slate-50"
                  href={`/prescriptions/detail?id=${prescription.id}`}
                >
                  {t("prescriptionsPage.viewDetails")}
                </Link>
              </div>
            </SectionCard>
          );
        })}
      </div>

      <div className="flex items-center justify-between rounded-2xl border border-slate-200 bg-white px-4 py-3 shadow-sm">
        <button
          className="rounded-xl border border-slate-200 px-3 py-2 text-sm text-slate-700 transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
          disabled={!prescriptions.hasPrevious}
          onClick={() => setParams({ page: Math.max(1, page - 1) })}
          type="button"
        >
          {t("prescriptionsPage.previous")}
        </button>
        <div className="flex flex-wrap items-center justify-center gap-4">
          <p className="text-sm text-slate-500">
            {t("prescriptionsPage.pageIndicator", {
              page: prescriptions.page,
              total: prescriptions.totalPages || 1,
            })}
          </p>
          <PageSizeSelector label={t("common.itemsPerPage")} onChange={(value) => setParams({ pageSize: value, page: 1 })} value={pageSize} />
        </div>
        <button
          className="rounded-xl border border-slate-200 px-3 py-2 text-sm text-slate-700 transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
          disabled={!prescriptions.hasNext}
          onClick={() => setParams({ page: page + 1 })}
          type="button"
        >
          {t("prescriptionsPage.next")}
        </button>
      </div>
    </div>
  );
}
