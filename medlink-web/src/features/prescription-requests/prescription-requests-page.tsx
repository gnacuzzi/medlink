"use client";

import Link from "next/link";
import { useEffect, useState } from "react";

import { useCurrentUser } from "@/src/components/auth/session-context";
import { useI18n } from "@/src/components/i18n/i18n-provider";
import { PageSizeSelector } from "@/src/components/pagination/page-size-selector";
import { getCurrentMedic, getCurrentPatient } from "@/src/lib/api/resources";
import { listPrescriptionRequests } from "@/src/lib/api/prescription-requests";
import { getMedic, getPatient } from "@/src/lib/api/prescriptions";
import type { Medic } from "@/src/types/medic";
import type { Patient } from "@/src/types/patient";
import type { RequestPrescription } from "@/src/types/request-prescription";

import { EmptyState, PageStatusCard, SectionCard, formatDateTime } from "@/src/features/prescriptions/ui";
import { enumFromSearchParams, pageFromSearchParams, pageSizeFromSearchParams, useUrlListState } from "@/src/lib/hooks/use-url-list-state";

type ViewMode = "PENDING" | "COMPLETED";

export function PrescriptionRequestsPage() {
  const currentUser = useCurrentUser();
  const { locale, t } = useI18n();
  const { searchParams, setParams } = useUrlListState();
  const page = pageFromSearchParams(searchParams);
  const pageSize = pageSizeFromSearchParams(searchParams);
  const viewMode = enumFromSearchParams(searchParams, "view", ["PENDING", "COMPLETED"] as const, "PENDING");
  const [requests, setRequests] = useState<Awaited<ReturnType<typeof listPrescriptionRequests>> | null>(null);
  const [relatedPatients, setRelatedPatients] = useState<Map<string, Patient>>(new Map());
  const [relatedMedics, setRelatedMedics] = useState<Map<string, Medic>>(new Map());
  const [isLoading, setIsLoading] = useState(true);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  useEffect(() => {
    if (!currentUser?.links.resource) {
      setIsLoading(false);
      setErrorMessage(t("prescriptionRequestsPage.unavailableDescription"));
      return;
    }

    const role = currentUser.role;
    const resourceHref = currentUser.links.resource;
    let cancelled = false;

    async function load() {
      setIsLoading(true);

      try {
        let patientId: string | undefined;
        let medicId: string | undefined;

        if (role === "PATIENT") {
          const patient = await getCurrentPatient(resourceHref);
          patientId = patient.id;
        } else if (role === "MEDIC") {
          const medic = await getCurrentMedic(resourceHref);
          medicId = medic.id;
        } else {
          throw new Error("Unsupported role");
        }

        const result = await listPrescriptionRequests({
          medicId,
          page,
          pageSize,
          patientId,
          status: viewMode === "PENDING" ? "PENDING" : "COMPLETED",
        });

        const patientIds = Array.from(new Set(result.items.map((item) => item.patientId).filter(Boolean))) as string[];
        const medicIds = Array.from(new Set(result.items.map((item) => item.medicId).filter(Boolean))) as string[];

        const [patients, medics] = await Promise.all([
          Promise.all(patientIds.map(async (id) => [id, await getPatient(id)] as const)),
          Promise.all(medicIds.map(async (id) => [id, await getMedic(id)] as const)),
        ]);

        if (cancelled) {
          return;
        }

        setRequests(result);
        setRelatedPatients(new Map(patients));
        setRelatedMedics(new Map(medics));
        setErrorMessage(null);
      } catch {
        if (!cancelled) {
          setErrorMessage(t("prescriptionRequestsPage.unavailableDescription"));
        }
      } finally {
        if (!cancelled) {
          setIsLoading(false);
        }
      }
    }

    void load();

    return () => {
      cancelled = true;
    };
  }, [currentUser, page, pageSize, t, viewMode]);

  function changeViewMode(nextMode: ViewMode) {
    setParams({ view: nextMode, page: 1 });
  }

  if (isLoading) {
    return <PageStatusCard title={t("prescriptionRequestsPage.loading")}>{t("prescriptionRequestsPage.loadingDescription")}</PageStatusCard>;
  }

  if (errorMessage || !requests) {
    return (
      <PageStatusCard title={t("prescriptionRequestsPage.unavailable")}>
        <span className="text-red-600">{errorMessage ?? t("prescriptionRequestsPage.unavailableDescription")}</span>
      </PageStatusCard>
    );
  }

  if (requests.items.length === 0) {
    return (
      <div className="grid gap-6">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <ViewModeSelector currentMode={viewMode} onChange={changeViewMode} t={t} />
          <PageSizeSelector label={t("common.itemsPerPage")} onChange={(value) => setParams({ pageSize: value, page: 1 })} value={pageSize} />
        </div>
        <EmptyState
          actionHref={currentUser?.role === "PATIENT" ? "/prescriptions" : undefined}
          actionLabel={currentUser?.role === "PATIENT" ? t("prescriptionRequestsPage.emptyAction") : undefined}
          description={
            currentUser?.role === "PATIENT"
              ? viewMode === "PENDING"
                ? t("prescriptionRequestsPage.emptyPatientPendingDescription")
                : t("prescriptionRequestsPage.emptyPatientCompletedDescription")
              : viewMode === "PENDING"
                ? t("prescriptionRequestsPage.emptyMedicPendingDescription")
                : t("prescriptionRequestsPage.emptyMedicCompletedDescription")
          }
          title={t("prescriptionRequestsPage.emptyTitle")}
        />
      </div>
    );
  }

  const isPatient = currentUser?.role === "PATIENT";

  return (
    <div className="grid gap-6">
      <ViewModeSelector currentMode={viewMode} onChange={changeViewMode} t={t} />

      <p className="text-sm text-slate-500">{t("prescriptionRequestsPage.results", { count: requests.totalCount })}</p>

      <div className="grid gap-4">
        {requests.items.map((request) => (
          <RequestCard
            key={request.id}
            locale={locale}
            otherPartyName={
              isPatient
                ? relatedMedics.get(request.medicId ?? "") ? `${relatedMedics.get(request.medicId ?? "")?.firstName} ${relatedMedics.get(request.medicId ?? "")?.lastName}` : "-"
                : relatedPatients.get(request.patientId ?? "") ? `${relatedPatients.get(request.patientId ?? "")?.firstName} ${relatedPatients.get(request.patientId ?? "")?.lastName}` : "-"
            }
            request={request}
            t={t}
            titleLabel={isPatient ? t("prescriptionRequestsPage.medicLabel") : t("prescriptionRequestsPage.patientLabel")}
          />
        ))}
      </div>

      <div className="flex items-center justify-between rounded-2xl border border-slate-200 bg-white px-4 py-3 shadow-sm">
        <button
          className="rounded-xl border border-slate-200 px-3 py-2 text-sm text-slate-700 transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
          disabled={!requests.hasPrevious}
          onClick={() => setParams({ page: Math.max(1, page - 1) })}
          type="button"
        >
          {t("prescriptionRequestsPage.previous")}
        </button>
        <div className="flex flex-wrap items-center justify-center gap-4">
          <p className="text-sm text-slate-500">
            {t("prescriptionRequestsPage.pageIndicator", { page: requests.page, total: requests.totalPages || 1 })}
          </p>
          <PageSizeSelector label={t("common.itemsPerPage")} onChange={(value) => setParams({ pageSize: value, page: 1 })} value={pageSize} />
        </div>
        <button
          className="rounded-xl border border-slate-200 px-3 py-2 text-sm text-slate-700 transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
          disabled={!requests.hasNext}
          onClick={() => setParams({ page: page + 1 })}
          type="button"
        >
          {t("prescriptionRequestsPage.next")}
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
          currentMode === "PENDING" ? "bg-[#0d47a1] text-white" : "bg-white text-slate-700 hover:bg-slate-50"
        }`}
        onClick={() => onChange("PENDING")}
        type="button"
      >
        {t("prescriptionRequestsPage.pending")}
      </button>
      <button
        className={`rounded-full px-4 py-2 text-sm font-medium transition ${
          currentMode === "COMPLETED" ? "bg-[#0d47a1] text-white" : "bg-white text-slate-700 hover:bg-slate-50"
        }`}
        onClick={() => onChange("COMPLETED")}
        type="button"
      >
        {t("prescriptionRequestsPage.completed")}
      </button>
    </div>
  );
}

function RequestCard({
  locale,
  otherPartyName,
  request,
  t,
  titleLabel,
}: {
  locale: string;
  otherPartyName: string;
  request: RequestPrescription;
  t: (key: string, values?: Record<string, string | number>) => string;
  titleLabel: string;
}) {
  return (
    <SectionCard title={formatDateTime(request.createdAt, locale)}>
      <div className="flex flex-col gap-5 lg:flex-row lg:items-end lg:justify-between">
        <div className="grid gap-3 text-sm text-slate-600 md:grid-cols-2">
          <p>{t("prescriptionRequestsPage.statusLabel", { status: request.status })}</p>
          <p>{titleLabel}: {otherPartyName}</p>
          <p className="md:col-span-2">{request.patientReason}</p>
        </div>
        <Link
          className="inline-flex items-center justify-center rounded-xl border border-slate-200 bg-white px-4 py-2.5 text-sm font-medium text-slate-700 transition hover:bg-slate-50"
          href={`/prescription-requests/detail?id=${request.id}`}
        >
          {t("prescriptionRequestsPage.viewDetails")}
        </Link>
      </div>
    </SectionCard>
  );
}
