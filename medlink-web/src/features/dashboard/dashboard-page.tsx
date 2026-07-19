"use client";

import Link from "next/link";
import { useEffect, useState } from "react";

import { useCurrentUser } from "@/src/components/auth/session-context";
import { useI18n } from "@/src/components/i18n/i18n-provider";
import { listAppointments } from "@/src/lib/api/appointments";
import { getMedicStats, getPatientStats } from "@/src/lib/api/dashboard";
import { listExams } from "@/src/lib/api/exams";
import { fetchManyByHref, getMedic, getPatient } from "@/src/lib/api/prescriptions";
import { getCurrentMedic, getCurrentPatient } from "@/src/lib/api/resources";
import { listSchedules } from "@/src/lib/api/schedules";
import type { Appointment } from "@/src/types/appointment";
import type { MedicStats, PatientStats } from "@/src/types/dashboard";
import type { Exam } from "@/src/types/exam";
import type { Medic } from "@/src/types/medic";
import type { Patient } from "@/src/types/patient";

import { EmptyState, PageStatusCard, PrimaryLink, SectionCard, formatDate, formatDateTime } from "@/src/features/prescriptions/ui";

type RelatedMap = Map<string, Medic | Patient>;

function getExamStatusCopy(status: string | null, role: string | undefined, t: (key: string) => string) {
  if (!status) {
    return t("dashboard.unknownStatus");
  }

  const normalized = status.toUpperCase();
  if (role === "PATIENT") {
    if (normalized === "PENDING_PATIENT") return t("dashboard.examPendingPatient");
    if (normalized === "PENDING_DOCTOR") return t("dashboard.examPendingDoctor");
  } else {
    if (normalized === "PENDING_PATIENT") return t("dashboard.examWaitingPatient");
    if (normalized === "PENDING_DOCTOR") return t("dashboard.examWaitingDoctor");
  }

  if (normalized === "COMPLETED") return t("dashboard.examCompleted");
  return status;
}

export function DashboardPage() {
  const currentUser = useCurrentUser();
  const { locale, t } = useI18n();
  const [medicStats, setMedicStats] = useState<MedicStats | null>(null);
  const [patientStats, setPatientStats] = useState<PatientStats | null>(null);
  const [appointments, setAppointments] = useState<Appointment[]>([]);
  const [exams, setExams] = useState<Exam[]>([]);
  const [counterparts, setCounterparts] = useState<RelatedMap>(new Map());
  const [scheduleCount, setScheduleCount] = useState<number | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  useEffect(() => {
    if (!currentUser?.links.resource) {
      setIsLoading(false);
      setErrorMessage(t("shell.sessionUnavailableDescription"));
      return;
    }

    const role = currentUser.role;
    const resourceHref = currentUser.links.resource;
    let cancelled = false;

    async function loadDashboard() {
      setIsLoading(true);

      try {
        if (role === "MEDIC") {
          const medic = await getCurrentMedic(resourceHref);
          const [stats, appointmentsResult, examsResult, schedules] = await Promise.all([
            getMedicStats(medic.id),
            listAppointments({ medicId: medic.id, page: 1, pageSize: 3, status: "SCHEDULED" }),
            listExams({ medicId: medic.id, page: 1, pageSize: 3 }),
            listSchedules(medic.id),
          ]);

          const patientHrefs = examsResult.items.map((item) => item.links.patient).filter(Boolean) as string[];
          const related = await fetchManyByHref(patientHrefs, getPatient);

          if (cancelled) return;

          setMedicStats(stats);
          setPatientStats(null);
          setAppointments(appointmentsResult.items);
          setExams(examsResult.items.filter((item) => item.status !== "COMPLETED").slice(0, 3));
          setCounterparts(related);
          setScheduleCount(schedules.length);
        } else if (role === "PATIENT") {
          const patient = await getCurrentPatient(resourceHref);
          const [stats, appointmentsResult, examsResult] = await Promise.all([
            getPatientStats(patient.id),
            listAppointments({ patientId: patient.id, page: 1, pageSize: 3, status: "SCHEDULED" }),
            listExams({ patientId: patient.id, page: 1, pageSize: 3 }),
          ]);

          const medicHrefs = examsResult.items.map((item) => item.links.medic).filter(Boolean) as string[];
          const related = await fetchManyByHref(medicHrefs, getMedic);

          if (cancelled) return;

          setPatientStats(stats);
          setMedicStats(null);
          setAppointments(appointmentsResult.items);
          setExams(examsResult.items.filter((item) => item.status !== "COMPLETED").slice(0, 3));
          setCounterparts(related);
          setScheduleCount(null);
        } else {
          throw new Error("Unsupported role");
        }

        setErrorMessage(null);
      } catch {
        if (!cancelled) {
          setErrorMessage(t("dashboard.loadError"));
        }
      } finally {
        if (!cancelled) {
          setIsLoading(false);
        }
      }
    }

    void loadDashboard();

    return () => {
      cancelled = true;
    };
  }, [currentUser, t]);

  if (isLoading) {
    return <PageStatusCard title={t("dashboard.loading")}>{t("dashboard.loadingDescription")}</PageStatusCard>;
  }

  if (errorMessage) {
    return (
      <PageStatusCard title={t("dashboard.unavailable")}>
        <span className="text-red-600">{errorMessage}</span>
      </PageStatusCard>
    );
  }

  const isMedic = currentUser?.role === "MEDIC";
  const name = currentUser?.firstName ?? t("dashboard.userFallback");

  return (
    <div className="grid gap-6">
      <section className="overflow-hidden rounded-[32px] border border-slate-200 bg-[radial-gradient(circle_at_top_left,_rgba(13,71,161,0.18),_transparent_38%),linear-gradient(135deg,_#ffffff,_#f4f8ff)] px-8 py-10 shadow-sm">
        <div className="flex flex-col gap-6 lg:flex-row lg:items-end lg:justify-between">
          <div className="max-w-2xl">
            <p className="text-sm font-semibold uppercase tracking-[0.24em] text-[#0d47a1]">{t("common.appName")}</p>
            <h2 className="mt-4 text-3xl font-semibold tracking-tight text-slate-950">{t("dashboard.welcome", { name })}</h2>
            <p className="mt-4 text-sm leading-7 text-slate-600">{t("dashboard.description")}</p>
          </div>
          <div className="flex flex-wrap gap-3">
            {isMedic ? (
              <>
                <PrimaryLink href="/patients">{t("dashboard.quickPatients")}</PrimaryLink>
                <PrimaryLink href="/schedules">{t("dashboard.quickSchedules")}</PrimaryLink>
              </>
            ) : (
              <>
                <PrimaryLink href="/medics">{t("dashboard.quickMedics")}</PrimaryLink>
                <PrimaryLink href="/appointments/new">{t("dashboard.quickAppointment")}</PrimaryLink>
              </>
            )}
          </div>
        </div>
      </section>

      <div className="grid gap-6 md:grid-cols-2 xl:grid-cols-4">
        {isMedic && medicStats ? (
          <>
            <StatCard label={t("dashboard.patientCount")} value={String(medicStats.uniquePatientsCount)} />
            <StatCard label={t("dashboard.pendingExams")} value={String(medicStats.pendingExamsCount)} />
            <StatCard label={t("dashboard.pendingAppointments")} value={String(medicStats.upcomingAppointmentsCount)} />
            <StatCard label={t("dashboard.pendingRequests")} value={String(medicStats.pendingPrescriptionRequestsCount)} />
          </>
        ) : null}
        {!isMedic && patientStats ? (
          <>
            <StatCard label={t("dashboard.medicCount")} value={String(patientStats.uniqueMedicsCount)} />
            <StatCard label={t("dashboard.pendingExams")} value={String(patientStats.pendingExamsCount)} />
            <StatCard label={t("dashboard.pendingAppointments")} value={String(patientStats.upcomingAppointmentsCount)} />
            <StatCard label={t("dashboard.activePrescriptions")} value={String(patientStats.activePrescriptionsCount)} />
          </>
        ) : null}
      </div>

      <div className="grid gap-6 xl:grid-cols-2">
        <SectionCard title={t("dashboard.upcomingAppointmentsTitle")}>
          {appointments.length === 0 ? (
            <MiniEmpty
              actionHref={isMedic ? "/patients" : "/appointments/new"}
              actionLabel={isMedic ? t("dashboard.quickPatients") : t("dashboard.quickAppointment")}
              description={t("dashboard.emptyAppointmentsDescription")}
              title={t("dashboard.emptyAppointmentsTitle")}
            />
          ) : (
            <div className="grid gap-3">
              {appointments.map((appointment) => (
                <div key={appointment.id} className="rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4">
                  <div className="flex flex-col gap-4 md:flex-row md:items-end md:justify-between">
                    <div>
                      <p className="text-sm font-semibold text-slate-900">{formatDateTime(appointment.appointmentAt, locale)}</p>
                      <p className="mt-1 text-sm text-slate-600">{appointment.reason}</p>
                      <p className="mt-2 text-xs text-slate-500">
                        {isMedic ? t("appointmentsPage.patientLabel", { name: appointment.patientName ?? "-" }) : t("appointmentsPage.medicLabel", { name: appointment.medicName ?? "-" })}
                      </p>
                    </div>
                    <Link className="text-sm font-medium text-[#0d47a1] hover:text-[#1565c0]" href={`/appointments/detail?id=${appointment.id}`}>
                      {t("dashboard.viewDetails")}
                    </Link>
                  </div>
                </div>
              ))}
            </div>
          )}
        </SectionCard>

        <SectionCard title={t("dashboard.pendingExamsTitle")}>
          {exams.length === 0 ? (
            <MiniEmpty
              actionHref={isMedic ? "/patients" : "/exams"}
              actionLabel={isMedic ? t("dashboard.quickPatients") : t("common.exams")}
              description={t("dashboard.emptyExamsDescription")}
              title={t("dashboard.emptyExamsTitle")}
            />
          ) : (
            <div className="grid gap-3">
              {exams.map((exam) => {
                const relatedHref = isMedic ? exam.links.patient : exam.links.medic;
                const related = relatedHref ? counterparts.get(relatedHref) : null;
                const relatedName = related ? `${related.firstName} ${related.lastName}` : t("dashboard.relatedFallback");

                return (
                  <div key={exam.id} className="rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4">
                    <div className="flex flex-col gap-4 md:flex-row md:items-end md:justify-between">
                      <div>
                        <p className="text-sm font-semibold text-slate-900">{exam.type}</p>
                        <p className="mt-1 text-sm text-slate-600">{exam.description}</p>
                        <div className="mt-2 flex flex-wrap gap-2 text-xs">
                          <span className="rounded-full bg-[#e8f1ff] px-3 py-1 font-semibold text-[#0d47a1]">
                            {getExamStatusCopy(exam.status, currentUser?.role, t)}
                          </span>
                          <span className="rounded-full bg-slate-200 px-3 py-1 text-slate-600">
                            {formatDate(exam.createdAt, locale)}
                          </span>
                        </div>
                        <p className="mt-2 text-xs text-slate-500">
                          {isMedic ? t("appointmentsPage.patientLabel", { name: relatedName }) : t("appointmentsPage.medicLabel", { name: relatedName })}
                        </p>
                      </div>
                      <Link className="text-sm font-medium text-[#0d47a1] hover:text-[#1565c0]" href={`/exams/detail?id=${exam.id}`}>
                        {t("dashboard.viewDetails")}
                      </Link>
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </SectionCard>
      </div>

      {isMedic && scheduleCount === 0 ? (
        <EmptyState
          actionHref="/schedules"
          actionLabel={t("dashboard.quickSchedules")}
          description={t("dashboard.emptySchedulesDescription")}
          title={t("dashboard.emptySchedulesTitle")}
        />
      ) : null}
    </div>
  );
}

function StatCard({ label, value }: { label: string; value: string }) {
  return (
    <section className="rounded-3xl border border-slate-200 bg-white p-6 shadow-sm">
      <p className="text-xs font-semibold uppercase tracking-[0.18em] text-slate-500">{label}</p>
      <p className="mt-4 text-3xl font-semibold text-slate-950">{value}</p>
    </section>
  );
}

function MiniEmpty({
  actionHref,
  actionLabel,
  description,
  title,
}: {
  actionHref: string;
  actionLabel: string;
  description: string;
  title: string;
}) {
  return (
    <div className="rounded-2xl border border-dashed border-slate-200 bg-slate-50 px-5 py-8 text-center">
      <p className="text-base font-semibold text-slate-900">{title}</p>
      <p className="mt-2 text-sm text-slate-600">{description}</p>
      <Link className="mt-4 inline-flex items-center justify-center rounded-xl bg-[#0d47a1] px-4 py-2.5 text-sm font-medium text-white transition hover:bg-[#1565c0]" href={actionHref}>
        {actionLabel}
      </Link>
    </div>
  );
}
