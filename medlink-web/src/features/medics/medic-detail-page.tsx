"use client";

import Link from "next/link";
import { useEffect, useState, type ReactNode } from "react";

import { useCurrentUser } from "@/src/components/auth/session-context";
import { useI18n } from "@/src/components/i18n/i18n-provider";
import { listAppointments } from "@/src/lib/api/appointments";
import { listExams } from "@/src/lib/api/exams";
import { getMedic, listPrescriptions } from "@/src/lib/api/prescriptions";
import type { Appointment } from "@/src/types/appointment";
import type { Exam } from "@/src/types/exam";
import type { Medic } from "@/src/types/medic";
import type { Prescription } from "@/src/types/prescription";

import { PageStatusCard, SectionCard, formatDate, formatDateTime } from "@/src/features/prescriptions/ui";

export function MedicDetailPage({ medicId }: { medicId: string }) {
  const currentUser = useCurrentUser();
  const { locale, t } = useI18n();
  const [medic, setMedic] = useState<Medic | null>(null);
  const [exams, setExams] = useState<Exam[]>([]);
  const [prescriptions, setPrescriptions] = useState<Prescription[]>([]);
  const [appointments, setAppointments] = useState<Appointment[]>([]);
  const [showPastAppointments, setShowPastAppointments] = useState(false);
  const [isLoading, setIsLoading] = useState(true);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  useEffect(() => {
    if (currentUser?.role !== "PATIENT") {
      setIsLoading(false);
      setErrorMessage(t("medicDetail.forbidden"));
      return;
    }

    let cancelled = false;

    async function load() {
      setIsLoading(true);

      try {
        const appointmentStatus = showPastAppointments ? "COMPLETED" : "PENDING";
        const [nextMedic, examsResult, prescriptionsResult, appointmentsResult] = await Promise.all([
          getMedic(medicId),
          listExams({ medicId, page: 1, pageSize: 5 }),
          listPrescriptions({ medicId, page: 1, pageSize: 5 }),
          listAppointments({ medicId, status: appointmentStatus, page: 1, pageSize: 5 }),
        ]);

        if (cancelled) {
          return;
        }

        setMedic(nextMedic);
        setExams(examsResult.items);
        setPrescriptions(prescriptionsResult.items);
        setAppointments(appointmentsResult.items);
        setErrorMessage(null);
      } catch {
        if (!cancelled) {
          setErrorMessage(t("medicDetail.unavailableDescription"));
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
  }, [currentUser, medicId, showPastAppointments, t]);

  if (isLoading) {
    return <PageStatusCard title={t("medicDetail.loading")}>{t("medicDetail.loadingDescription")}</PageStatusCard>;
  }

  if (errorMessage || !medic) {
    return (
      <PageStatusCard title={t("medicDetail.unavailable")}>
        <span className="text-red-600">{errorMessage ?? t("medicDetail.unavailableDescription")}</span>
      </PageStatusCard>
    );
  }

  return (
    <div className="grid gap-6">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <Link className="text-sm font-medium text-[#0d47a1] hover:text-[#1565c0]" href="/medics">
          {t("medicDetail.back")}
        </Link>
        <Link
          className="inline-flex items-center justify-center rounded-xl bg-[#0d47a1] px-4 py-2.5 text-sm font-medium text-white transition hover:bg-[#1565c0]"
          href={`/appointments/new?medicId=${medic.id}`}
        >
          {t("medicDetail.newAppointment")}
        </Link>
      </div>

      <SectionCard title={`${medic.firstName} ${medic.lastName}`}>
        <div className="grid gap-4 md:grid-cols-2">
          <InfoBlock label={t("medicDetail.specialty")} value={medic.specialty} />
          <InfoBlock label={t("medicDetail.licenseNumber")} value={medic.licenseNumber} />
          <InfoBlock label={t("medicDetail.email")} value={medic.email} />
          <InfoBlock label={t("medicDetail.mobile")} value={medic.mobile} />
        </div>
      </SectionCard>

      <SectionCard title={t("medicDetail.officeTitle")}>
        <div className="grid gap-4 md:grid-cols-2">
          <InfoBlock label={t("medicDetail.officeName")} value={medic.name || "-"} />
          <InfoBlock label={t("medicDetail.address")} value={medic.address || "-"} />
          <InfoBlock label={t("medicDetail.city")} value={medic.city || "-"} />
          <InfoBlock label={t("medicDetail.postalCode")} value={medic.postalCode || "-"} />
          <InfoBlock label={t("medicDetail.country")} value={medic.country || "-"} />
          <InfoBlock
            label={t("medicDetail.appointmentDuration")}
            value={
              medic.appointmentDurationMinutes
                ? t("medicDetail.minutes", { count: medic.appointmentDurationMinutes })
                : "-"
            }
          />
        </div>
      </SectionCard>

      <SectionCard title={t("medicDetail.examsTitle")}>
        {exams.length === 0 ? (
          <EmptyText>{t("medicDetail.emptyExams")}</EmptyText>
        ) : (
          <div className="grid gap-3">
            {exams.map((exam) => (
              <div className="rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4" key={exam.id}>
                <div className="flex flex-col gap-4 md:flex-row md:items-end md:justify-between">
                  <div>
                    <p className="text-sm font-semibold text-slate-900">{exam.type}</p>
                    <p className="mt-1 text-sm text-slate-600">{exam.description}</p>
                    <p className="mt-2 text-xs text-slate-500">{formatDate(exam.createdAt, locale)}</p>
                  </div>
                  <Link className="text-sm font-medium text-[#0d47a1] hover:text-[#1565c0]" href={`/exams/${exam.id}`}>
                    {t("medicDetail.viewDetails")}
                  </Link>
                </div>
              </div>
            ))}
          </div>
        )}
      </SectionCard>

      <SectionCard title={t("medicDetail.prescriptionsTitle")}>
        {prescriptions.length === 0 ? (
          <EmptyText>{t("medicDetail.emptyPrescriptions")}</EmptyText>
        ) : (
          <div className="grid gap-3">
            {prescriptions.map((prescription) => (
              <div className="rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4" key={prescription.id}>
                <div className="flex flex-col gap-4 md:flex-row md:items-end md:justify-between">
                  <div>
                    <p className="text-sm font-semibold text-slate-900">{prescription.frequency}</p>
                    <p className="mt-1 text-sm text-slate-600">{prescription.description}</p>
                    <p className="mt-2 text-xs text-slate-500">{formatDate(prescription.createdAt, locale)}</p>
                  </div>
                  <Link className="text-sm font-medium text-[#0d47a1] hover:text-[#1565c0]" href={`/prescriptions/${prescription.id}`}>
                    {t("medicDetail.viewDetails")}
                  </Link>
                </div>
              </div>
            ))}
          </div>
        )}
      </SectionCard>

      <SectionCard title={t("medicDetail.appointmentsTitle")}>
        <div className="mb-4 flex items-center gap-2">
          <button
            className={`rounded-full px-4 py-2 text-sm font-medium transition ${
              !showPastAppointments ? "bg-[#0d47a1] text-white" : "bg-slate-100 text-slate-600 hover:bg-slate-200"
            }`}
            onClick={() => setShowPastAppointments(false)}
            type="button"
          >
            {t("medicDetail.pendingAppointments")}
          </button>
          <button
            className={`rounded-full px-4 py-2 text-sm font-medium transition ${
              showPastAppointments ? "bg-[#0d47a1] text-white" : "bg-slate-100 text-slate-600 hover:bg-slate-200"
            }`}
            onClick={() => setShowPastAppointments(true)}
            type="button"
          >
            {t("medicDetail.pastAppointments")}
          </button>
        </div>

        {appointments.length === 0 ? (
          <EmptyText>{t("medicDetail.emptyAppointments")}</EmptyText>
        ) : (
          <div className="grid gap-3">
            {appointments.map((appointment) => (
              <div className="rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4" key={appointment.id}>
                <p className="text-sm font-semibold text-slate-900">{formatDateTime(appointment.appointmentAt, locale)}</p>
                <p className="mt-1 text-sm text-slate-600">{appointment.reason}</p>
                <p className="mt-2 text-xs text-slate-500">{appointment.status ?? "-"}</p>
              </div>
            ))}
          </div>
        )}
      </SectionCard>
    </div>
  );
}

function InfoBlock({ label, value }: { label: string; value: string }) {
  return (
    <div className="rounded-2xl border border-slate-200 bg-slate-50 px-4 py-4">
      <p className="text-xs font-semibold uppercase tracking-[0.18em] text-slate-500">{label}</p>
      <p className="mt-2 text-sm text-slate-900">{value}</p>
    </div>
  );
}

function EmptyText({ children }: { children: ReactNode }) {
  return <p className="text-sm text-slate-500">{children}</p>;
}
