"use client";

import Link from "next/link";
import { useEffect, useState } from "react";

import { useCurrentUser } from "@/src/components/auth/session-context";
import { useI18n } from "@/src/components/i18n/i18n-provider";
import { PageSizeSelector } from "@/src/components/pagination/page-size-selector";
import { listAppointments } from "@/src/lib/api/appointments";
import { getCurrentMedic, getCurrentPatient } from "@/src/lib/api/resources";

import { getAppointmentStatusLabel } from "@/src/features/appointments/ui";
import { EmptyState, PageStatusCard, SectionCard, formatDateTime } from "@/src/features/prescriptions/ui";
import { enumFromSearchParams, pageFromSearchParams, pageSizeFromSearchParams, useUrlListState } from "@/src/lib/hooks/use-url-list-state";

type ViewMode = "UPCOMING" | "PAST";

export function AppointmentsPage() {
  const currentUser = useCurrentUser();
  const { locale, t } = useI18n();
  const { searchParams, setParams } = useUrlListState();
  const page = pageFromSearchParams(searchParams);
  const pageSize = pageSizeFromSearchParams(searchParams);
  const viewMode = enumFromSearchParams(searchParams, "view", ["UPCOMING", "PAST"] as const, "UPCOMING");
  const [appointments, setAppointments] = useState<Awaited<ReturnType<typeof listAppointments>> | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  useEffect(() => {
    if (!currentUser?.links.resource) {
      setIsLoading(false);
      setErrorMessage(t("appointmentsPage.unavailableDescription"));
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
        let appointmentsHref: string | undefined;

        if (role === "PATIENT") {
          const patient = await getCurrentPatient(resourceHref);
          patientId = patient.id;
          appointmentsHref = patient.links.appointments;
        } else if (role === "MEDIC") {
          const medic = await getCurrentMedic(resourceHref);
          medicId = medic.id;
          appointmentsHref = medic.links.appointments;
        } else {
          throw new Error("Unsupported role");
        }

        const result = await listAppointments({
          descending: viewMode === "PAST",
          medicId,
          page,
          pageSize,
          patientId,
          status: viewMode === "PAST" ? "COMPLETED" : "SCHEDULED",
        }, appointmentsHref);

        if (cancelled) {
          return;
        }

        setAppointments(result);
        setErrorMessage(null);
      } catch {
        if (!cancelled) {
          setErrorMessage(t("appointmentsPage.unavailableDescription"));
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
    return <PageStatusCard title={t("appointmentsPage.loading")}>{t("appointmentsPage.loadingDescription")}</PageStatusCard>;
  }

  if (errorMessage || !appointments) {
    return (
      <PageStatusCard title={t("appointmentsPage.unavailable")}>
        <span className="text-red-600">{errorMessage ?? t("appointmentsPage.unavailableDescription")}</span>
      </PageStatusCard>
    );
  }

  const isPatient = currentUser?.role === "PATIENT";

  if (appointments.items.length === 0) {
    return (
      <div className="grid gap-6">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <ViewModeSelector currentMode={viewMode} onChange={changeViewMode} t={t} />
          <PageSizeSelector label={t("common.itemsPerPage")} onChange={(value) => setParams({ pageSize: value, page: 1 })} value={pageSize} />
        </div>
        <EmptyState
          actionHref="/appointments/new"
          actionLabel={t("appointmentsPage.emptyAction")}
          description={viewMode === "PAST" ? t("appointmentsPage.emptyPastDescription") : t("appointmentsPage.emptyUpcomingDescription")}
          title={viewMode === "PAST" ? t("appointmentsPage.emptyPastTitle") : t("appointmentsPage.emptyUpcomingTitle")}
        />
      </div>
    );
  }

  return (
    <div className="grid gap-6">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <ViewModeSelector currentMode={viewMode} onChange={changeViewMode} t={t} />
        <Link
          className="inline-flex items-center justify-center rounded-xl bg-[#0d47a1] px-4 py-2.5 text-sm font-medium text-white transition hover:bg-[#1565c0]"
          href="/appointments/new"
        >
          {t("appointmentsPage.emptyAction")}
        </Link>
      </div>

      <p className="text-sm text-slate-500">{(appointments.totalCount === 1
          ? t("appointmentsPage.resultSingular")
          : t("appointmentsPage.results", { count: appointments.totalCount }))}</p>

      <div className="grid gap-4">
        {appointments.items.map((appointment) => (
          <SectionCard key={appointment.id} title={formatDateTime(appointment.appointmentAt, locale)}>
            <div className="flex flex-col gap-5 lg:flex-row lg:items-end lg:justify-between">
              <div className="grid gap-3 text-sm text-slate-600 md:grid-cols-2">
                <p>{appointment.reason}</p>
                <p>{getAppointmentStatusLabel(appointment.status, t)}</p>
                <p>{isPatient ? t("appointmentsPage.medicLabel", { name: appointment.medicName ?? "-" }) : t("appointmentsPage.patientLabel", { name: appointment.patientName ?? "-" })}</p>
                <p>{t("appointmentsPage.duration", { count: appointment.durationMinutes ?? "-" })}</p>
              </div>
              <Link
                className="inline-flex items-center justify-center rounded-xl border border-slate-200 bg-white px-4 py-2.5 text-sm font-medium text-slate-700 transition hover:bg-slate-50"
                href={`/appointments/detail?id=${appointment.id}`}
              >
                {t("appointmentsPage.viewDetails")}
              </Link>
            </div>
          </SectionCard>
        ))}
      </div>

      <div className="flex items-center justify-between rounded-2xl border border-slate-200 bg-white px-4 py-3 shadow-sm">
        <button
          className="rounded-xl border border-slate-200 px-3 py-2 text-sm text-slate-700 transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
          disabled={!appointments.hasPrevious}
          onClick={() => setParams({ page: Math.max(1, page - 1) })}
          type="button"
        >
          {t("appointmentsPage.previous")}
        </button>
        <div className="flex flex-wrap items-center justify-center gap-4">
          <p className="text-sm text-slate-500">
            {t("appointmentsPage.pageIndicator", { page: appointments.page, total: appointments.totalPages || 1 })}
          </p>
          <PageSizeSelector label={t("common.itemsPerPage")} onChange={(value) => setParams({ pageSize: value, page: 1 })} value={pageSize} />
        </div>
        <button
          className="rounded-xl border border-slate-200 px-3 py-2 text-sm text-slate-700 transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
          disabled={!appointments.hasNext}
          onClick={() => setParams({ page: page + 1 })}
          type="button"
        >
          {t("appointmentsPage.next")}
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
          currentMode === "UPCOMING" ? "bg-[#0d47a1] text-white" : "bg-white text-slate-700 hover:bg-slate-50"
        }`}
        onClick={() => onChange("UPCOMING")}
        type="button"
      >
        {t("appointmentsPage.upcoming")}
      </button>
      <button
        className={`rounded-full px-4 py-2 text-sm font-medium transition ${
          currentMode === "PAST" ? "bg-[#0d47a1] text-white" : "bg-white text-slate-700 hover:bg-slate-50"
        }`}
        onClick={() => onChange("PAST")}
        type="button"
      >
        {t("appointmentsPage.past")}
      </button>
    </div>
  );
}
